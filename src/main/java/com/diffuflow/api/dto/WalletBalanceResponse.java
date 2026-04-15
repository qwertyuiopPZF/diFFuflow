package com.diffuflow.api.dto;

public class WalletBalanceResponse {

    private String userId;
    private long availableCents;
    private long frozenCents;

    public WalletBalanceResponse() {}

    public WalletBalanceResponse(String userId, long availableCents, long frozenCents) {
        this.userId = userId;
        this.availableCents = availableCents;
        this.frozenCents = frozenCents;
    }

    public String getUserId() {
        return userId;
    }

    public long getAvailableCents() {
        return availableCents;
    }

    public long getFrozenCents() {
        return frozenCents;
    }
}
