package com.diffuflow.task;

import com.diffuflow.context.UserContextRedisStore;
import com.diffuflow.notify.ProgressNotifier;
import com.diffuflow.wallet.WalletService;
import java.time.Instant;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TaskStateService {

    private final GenerationTaskRepository taskRepo;
    private final WalletService walletService;
    private final UserContextRedisStore contextStore;
    private final ProgressNotifier notifier;

    public TaskStateService(
            GenerationTaskRepository taskRepo,
            WalletService walletService,
            UserContextRedisStore contextStore,
            ProgressNotifier notifier) {
        this.taskRepo = taskRepo;
        this.walletService = walletService;
        this.contextStore = contextStore;
        this.notifier = notifier;
    }

    @Transactional
    public void markRunning(String id) {
        GenerationTask t = taskRepo.findById(id).orElseThrow();
        t.setStatus(TaskStatus.RUNNING);
        t.setUpdatedAt(Instant.now());
        taskRepo.save(t);
    }

    @Transactional
    public void updatePromptEn(String id, String en) {
        GenerationTask t = taskRepo.findById(id).orElseThrow();
        t.setPromptEn(en);
        t.setUpdatedAt(Instant.now());
        taskRepo.save(t);
    }

    @Transactional
    public void completeSuccess(String id) {
        GenerationTask t = taskRepo.findById(id).orElseThrow();
        t.setStatus(TaskStatus.SUCCEEDED);
        t.setUpdatedAt(Instant.now());
        taskRepo.save(t);
        walletService.confirmConsume(t.getUserId(), t.getCostCents(), t.getId());
        try {
            contextStore.delete(id);
        } catch (Exception ignored) {
            // Redis 不参与 DB 事务；失败时仅记录日志，避免资金已确认但上下文残留。
        }
    }

    @Transactional
    public void fail(String id, String message) {
        GenerationTask t = taskRepo.findById(id).orElse(null);
        if (t == null) {
            return;
        }
        t.setStatus(TaskStatus.FAILED);
        t.setErrorMessage(message);
        t.setUpdatedAt(Instant.now());
        taskRepo.save(t);
        walletService.releaseFreeze(t.getUserId(), t.getCostCents(), t.getId());
        try {
            contextStore.delete(id);
        } catch (Exception ignored) {
            // 同上：Redis 清理失败不阻塞失败终态与资金解冻。
        }
        notifier.publish(t.getUserId(), Map.of("taskId", id, "phase", "FAILED", "message", message));
    }
}
