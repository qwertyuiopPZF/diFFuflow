package com.diffuflow.api;

import com.diffuflow.api.dto.WalletBalanceResponse;
import com.diffuflow.config.DiffuFlowProperties;
import com.diffuflow.wallet.WalletAccount;
import com.diffuflow.wallet.WalletAccountRepository;
import com.diffuflow.wallet.WalletService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/wallet")
public class WalletController {

    private final WalletAccountRepository walletRepo;
    private final WalletService walletService;
    private final DiffuFlowProperties props;

    public WalletController(WalletAccountRepository walletRepo, WalletService walletService, DiffuFlowProperties props) {
        this.walletRepo = walletRepo;
        this.walletService = walletService;
        this.props = props;
    }

    @GetMapping("/{userId}")
    public ResponseEntity<WalletBalanceResponse> balance(@PathVariable String userId) {
        walletService.ensureAccount(userId, props.getWallet().getDefaultBalanceCents());
        WalletAccount w = walletRepo.findByUserId(userId).orElseThrow();
        return ResponseEntity.ok(new WalletBalanceResponse(userId, w.getAvailableCents(), w.getFrozenCents()));
    }
}
