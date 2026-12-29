package com.TechZoneStore.ebeans;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.Date;
import java.util.UUID;

/** Immutable ledger entry for simulated funds; never interacts with a bank. */
@Entity(name="TZMockTransaction")
@Table(name="TZ_MockTransactions", schema="dbo")
public class MockTransaction implements Serializable {
    @Id @Column(name="transaction_id", length=36) private String id;
    @Column(name="account_id", nullable=false, length=10) private String accountId;
    @Column(name="card_id", nullable=false, length=36) private String cardId;
    @Column(name="order_id", length=20) private String orderId;
    @Column(name="request_id", length=64) private String requestId;
    @Column(name="transaction_type", nullable=false, length=12) private String kind;
    @Column(name="amount", nullable=false) private long amount;
    @Column(name="balance_before", nullable=false) private long balanceBefore;
    @Column(name="balance_after", nullable=false) private long balanceAfter;
    @Temporal(TemporalType.TIMESTAMP) @Column(name="created_at", nullable=false) private Date createdAt;

    protected MockTransaction() {}
    public MockTransaction(MockCard card, String orderId, String requestId, String kind, long amount, long before, long after) {
        id = UUID.randomUUID().toString();
        accountId = card.getAccountId();
        cardId = card.getId();
        this.orderId = orderId;
        this.requestId = requestId;
        this.kind = kind;
        this.amount = amount;
        balanceBefore = before;
        balanceAfter = after;
        createdAt = new Date();
    }
    public String getId() { return id; }
    public String getAccountId() { return accountId; }
    public String getCardId() { return cardId; }
    public String getOrderId() { return orderId; }
    public String getRequestId() { return requestId; }
    public String getKind() { return kind; }
    public long getAmount() { return amount; }
    public long getBalanceBefore() { return balanceBefore; }
    public long getBalanceAfter() { return balanceAfter; }
    public Date getCreatedAt() { return createdAt; }
}
