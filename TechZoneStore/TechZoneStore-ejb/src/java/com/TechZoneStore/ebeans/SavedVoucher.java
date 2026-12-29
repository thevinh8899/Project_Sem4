package com.TechZoneStore.ebeans;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.UUID;

@Entity(name="TZSavedVoucher")
@Table(name="TZ_SavedVouchers", schema="dbo")
public class SavedVoucher implements Serializable {
    @Id @Column(name="saved_id", length=36) private String id;
    @Column(name="account_id", nullable=false, length=10) private String accountId;
    @Column(name="discount_id", nullable=false, length=10) private String discountId;
    protected SavedVoucher() {}
    public SavedVoucher(String accountId, String discountId) {
        this.id=UUID.randomUUID().toString();
        this.accountId=accountId;
        this.discountId=discountId;
    }
}
