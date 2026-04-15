package com.diffuflow.wallet;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "wallet_accounts")
public class WalletAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 64)
    private String userId;

    /** 可用余额（分） */
    @Column(nullable = false)
    private long availableCents;

    /** 预冻结（分） */
    @Column(nullable = false)
    private long frozenCents;

    @Version
    private Long version;

    public Long getId() {
        return id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public long getAvailableCents() {
        return availableCents;
    }

    public void setAvailableCents(long availableCents) {
        this.availableCents = availableCents;
    }

    public long getFrozenCents() {
        return frozenCents;
    }

    public void setFrozenCents(long frozenCents) {
        this.frozenCents = frozenCents;
    }

    public Long getVersion() {
        return version;
    }
}
