package com.TechZoneStore.ebeans;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.Date;
import java.util.UUID;

/** A simulated payment instrument. Only the synthetic last four digits are stored. */
@Entity(name = "TZMockCard")
@Table(name = "TZ_MockCards", schema = "dbo")
public class MockCard implements Serializable {
    @Id @Column(name="card_id", length=36) private String id;
    @Column(name="account_id", nullable=false, length=10) private String accountId;
    @Column(name="card_last4", nullable=false, length=4) private String last4;
    @Column(name="bank_name", nullable=false, length=50) private String bank;
    @Column(name="holder_name", nullable=false, length=100) private String holder;
    @Column(name="expiry_month", nullable=false, length=7) private String expiry;
    @Column(name="balance", nullable=false) private long balance;
    @Column(name="is_default", nullable=false) private boolean preferred;
    @Column(name="is_active", nullable=false) private boolean active;
    @Temporal(TemporalType.TIMESTAMP) @Column(name="created_at", nullable=false) private Date createdAt;

    protected MockCard() {}
    public MockCard(String accountId, String last4, String bank, String holder, String expiry, boolean preferred) {
        this.id = UUID.randomUUID().toString();
        this.accountId = accountId;
        this.last4 = last4;
        this.bank = bank;
        this.holder = holder;
        this.expiry = expiry;
        this.preferred = preferred;
        this.active = true;
        this.createdAt = new Date();
    }
    public String getId() { return id; }
    public String getAccountId() { return accountId; }
    public String getLast4() { return last4; }
    public String getBank() { return bank; }
    public String getHolder() { return holder; }
    public String getExpiry() { return expiry; }
    public long getBalance() { return balance; }
    public boolean isPreferred() { return preferred; }
    public boolean isActive() { return active; }
    public void setBalance(long amount) { balance = amount; }
    public void setPreferred(boolean preferred) { this.preferred = preferred; }
    public void setActive(boolean active) { this.active = active; }
    public void relink(String bank, String holder, String expiry, boolean preferred) {
        this.bank = bank;
        this.holder = holder;
        this.expiry = expiry;
        this.preferred = preferred;
        this.active = true;
    }
}
