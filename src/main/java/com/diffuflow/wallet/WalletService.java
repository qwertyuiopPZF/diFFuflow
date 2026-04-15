package com.diffuflow.wallet;

import com.diffuflow.wallet.LedgerEntry.Bucket;
import com.diffuflow.wallet.LedgerEntry.Direction;
import java.util.UUID;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 单体资金流：本地事务 + 乐观锁 + 复式分录。
 * 预冻结：可用减少、冻结增加；成功确认：冻结减少；失败回滚：冻结减少、可用增加。
 */
@Service
public class WalletService {

    private final WalletAccountRepository walletRepo;
    private final LedgerEntryRepository ledgerRepo;

    public WalletService(WalletAccountRepository walletRepo, LedgerEntryRepository ledgerRepo) {
        this.walletRepo = walletRepo;
        this.ledgerRepo = ledgerRepo;
    }

    @Transactional
    public void ensureAccount(String userId, long initialAvailableCents) {
        walletRepo.findByUserId(userId).orElseGet(() -> {
            WalletAccount w = new WalletAccount();
            w.setUserId(userId);
            w.setAvailableCents(initialAvailableCents);
            w.setFrozenCents(0);
            return walletRepo.save(w);
        });
    }

    @Retryable(
            retryFor = OptimisticLockingFailureException.class,
            maxAttempts = 5,
            backoff = @Backoff(delay = 20, multiplier = 2))
    @Transactional
    public void preFreeze(String userId, long amountCents, String businessRef) {
        WalletAccount w = walletRepo.findByUserId(userId).orElseThrow(() -> new IllegalStateException("wallet missing"));
        if (w.getAvailableCents() < amountCents) {
            throw new IllegalArgumentException("insufficient balance");
        }
        w.setAvailableCents(w.getAvailableCents() - amountCents);
        w.setFrozenCents(w.getFrozenCents() + amountCents);
        walletRepo.save(w);

        String journal = "PRE_FREEZE:" + businessRef + ":" + UUID.randomUUID();
        ledgerRepo.save(line(userId, journal, Bucket.AVAILABLE, Direction.OUT, amountCents, "pre_freeze"));
        ledgerRepo.save(line(userId, journal, Bucket.FROZEN, Direction.IN, amountCents, "pre_freeze"));
    }

    @Retryable(
            retryFor = OptimisticLockingFailureException.class,
            maxAttempts = 5,
            backoff = @Backoff(delay = 20, multiplier = 2))
    @Transactional
    public void confirmConsume(String userId, long amountCents, String businessRef) {
        WalletAccount w = walletRepo.findByUserId(userId).orElseThrow();
        if (w.getFrozenCents() < amountCents) {
            throw new IllegalStateException("frozen insufficient");
        }
        w.setFrozenCents(w.getFrozenCents() - amountCents);
        walletRepo.save(w);

        String journal = "CONFIRM:" + businessRef + ":" + UUID.randomUUID();
        ledgerRepo.save(line(userId, journal, Bucket.FROZEN, Direction.OUT, amountCents, "confirm_consume"));
    }

    @Retryable(
            retryFor = OptimisticLockingFailureException.class,
            maxAttempts = 5,
            backoff = @Backoff(delay = 20, multiplier = 2))
    @Transactional
    public void releaseFreeze(String userId, long amountCents, String businessRef) {
        WalletAccount w = walletRepo.findByUserId(userId).orElseThrow();
        if (w.getFrozenCents() < amountCents) {
            throw new IllegalStateException("frozen insufficient");
        }
        w.setFrozenCents(w.getFrozenCents() - amountCents);
        w.setAvailableCents(w.getAvailableCents() + amountCents);
        walletRepo.save(w);

        String journal = "RELEASE:" + businessRef + ":" + UUID.randomUUID();
        ledgerRepo.save(line(userId, journal, Bucket.FROZEN, Direction.OUT, amountCents, "release"));
        ledgerRepo.save(line(userId, journal, Bucket.AVAILABLE, Direction.IN, amountCents, "release"));
    }

    private static LedgerEntry line(
            String userId, String journal, Bucket bucket, Direction dir, long amount, String reason) {
        LedgerEntry e = new LedgerEntry();
        e.setUserId(userId);
        e.setJournalId(journal);
        e.setBucket(bucket);
        e.setDirection(dir);
        e.setAmountCents(amount);
        e.setReason(reason);
        return e;
    }
}
