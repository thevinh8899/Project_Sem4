/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.TechZoneStore.ebeans;

import jakarta.persistence.Basic;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.NamedQueries;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlTransient;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Collection;
import java.util.Date;

/**
 *
 * @author ASUS
 */
@Entity
@Table(name = "Discounts")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "Discounts.findAll", query = "SELECT d FROM Discounts d"),
    @NamedQuery(name = "Discounts.findByDiscountId", query = "SELECT d FROM Discounts d WHERE d.discountId = :discountId"),
    @NamedQuery(name = "Discounts.findByDiscountCode", query = "SELECT d FROM Discounts d WHERE d.discountCode = :discountCode"),
    @NamedQuery(name = "Discounts.findByDiscountDescription", query = "SELECT d FROM Discounts d WHERE d.discountDescription = :discountDescription"),
    @NamedQuery(name = "Discounts.findByDiscountType", query = "SELECT d FROM Discounts d WHERE d.discountType = :discountType"),
    @NamedQuery(name = "Discounts.findByDiscountPercent", query = "SELECT d FROM Discounts d WHERE d.discountPercent = :discountPercent"),
    @NamedQuery(name = "Discounts.findByDiscountAmount", query = "SELECT d FROM Discounts d WHERE d.discountAmount = :discountAmount"),
    @NamedQuery(name = "Discounts.findByMinOrderAmount", query = "SELECT d FROM Discounts d WHERE d.minOrderAmount = :minOrderAmount"),
    @NamedQuery(name = "Discounts.findByMaxDiscountAmount", query = "SELECT d FROM Discounts d WHERE d.maxDiscountAmount = :maxDiscountAmount"),
    @NamedQuery(name = "Discounts.findByStartDate", query = "SELECT d FROM Discounts d WHERE d.startDate = :startDate"),
    @NamedQuery(name = "Discounts.findByEndDate", query = "SELECT d FROM Discounts d WHERE d.endDate = :endDate"),
    @NamedQuery(name = "Discounts.findByUsageLimit", query = "SELECT d FROM Discounts d WHERE d.usageLimit = :usageLimit"),
    @NamedQuery(name = "Discounts.findByUsedCount", query = "SELECT d FROM Discounts d WHERE d.usedCount = :usedCount"),
    @NamedQuery(name = "Discounts.findByActive", query = "SELECT d FROM Discounts d WHERE d.active = :active")})
public class Discounts implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 10)
    @Column(name = "discount_id")
    private String discountId;
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 30)
    @Column(name = "discount_code")
    private String discountCode;
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 255)
    @Column(name = "discount_description")
    private String discountDescription;
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 20)
    @Column(name = "discount_type")
    private String discountType;
    // @Max(value=?)  @Min(value=?)//if you know range of your decimal fields consider using these annotations to enforce field validation
    @Column(name = "discount_percent")
    private BigDecimal discountPercent;
    @Column(name = "discount_amount")
    private BigDecimal discountAmount;
    @Basic(optional = false)
    @NotNull
    @Column(name = "min_order_amount")
    private BigDecimal minOrderAmount;
    @Column(name = "max_discount_amount")
    private BigDecimal maxDiscountAmount;
    @Basic(optional = false)
    @NotNull
    @Column(name = "start_date")
    @Temporal(TemporalType.TIMESTAMP)
    private Date startDate;
    @Basic(optional = false)
    @NotNull
    @Column(name = "end_date")
    @Temporal(TemporalType.TIMESTAMP)
    private Date endDate;
    @Basic(optional = false)
    @NotNull
    @Column(name = "usage_limit")
    private int usageLimit;
    @Basic(optional = false)
    @NotNull
    @Column(name = "used_count")
    private int usedCount;
    @Basic(optional = false)
    @NotNull
    @Column(name = "active")
    private boolean active;
    @OneToMany(mappedBy = "discountId")
    private Collection<Orders> ordersCollection;

    public Discounts() {
    }

    public Discounts(String discountId) {
        this.discountId = discountId;
    }

    public Discounts(String discountId, String discountCode, String discountDescription, String discountType, BigDecimal minOrderAmount, Date startDate, Date endDate, int usageLimit, int usedCount, boolean active) {
        this.discountId = discountId;
        this.discountCode = discountCode;
        this.discountDescription = discountDescription;
        this.discountType = discountType;
        this.minOrderAmount = minOrderAmount;
        this.startDate = startDate;
        this.endDate = endDate;
        this.usageLimit = usageLimit;
        this.usedCount = usedCount;
        this.active = active;
    }

    public String getDiscountId() {
        return discountId;
    }

    public void setDiscountId(String discountId) {
        this.discountId = discountId;
    }

    public String getDiscountCode() {
        return discountCode;
    }

    public void setDiscountCode(String discountCode) {
        this.discountCode = discountCode;
    }

    public String getDiscountDescription() {
        return discountDescription;
    }

    public void setDiscountDescription(String discountDescription) {
        this.discountDescription = discountDescription;
    }

    public String getDiscountType() {
        return discountType;
    }

    public void setDiscountType(String discountType) {
        this.discountType = discountType;
    }

    public BigDecimal getDiscountPercent() {
        return discountPercent;
    }

    public void setDiscountPercent(BigDecimal discountPercent) {
        this.discountPercent = discountPercent;
    }

    public BigDecimal getDiscountAmount() {
        return discountAmount;
    }

    public void setDiscountAmount(BigDecimal discountAmount) {
        this.discountAmount = discountAmount;
    }

    public BigDecimal getMinOrderAmount() {
        return minOrderAmount;
    }

    public void setMinOrderAmount(BigDecimal minOrderAmount) {
        this.minOrderAmount = minOrderAmount;
    }

    public BigDecimal getMaxDiscountAmount() {
        return maxDiscountAmount;
    }

    public void setMaxDiscountAmount(BigDecimal maxDiscountAmount) {
        this.maxDiscountAmount = maxDiscountAmount;
    }

    public Date getStartDate() {
        return startDate;
    }

    public void setStartDate(Date startDate) {
        this.startDate = startDate;
    }

    public Date getEndDate() {
        return endDate;
    }

    public void setEndDate(Date endDate) {
        this.endDate = endDate;
    }

    public int getUsageLimit() {
        return usageLimit;
    }

    public void setUsageLimit(int usageLimit) {
        this.usageLimit = usageLimit;
    }

    public int getUsedCount() {
        return usedCount;
    }

    public void setUsedCount(int usedCount) {
        this.usedCount = usedCount;
    }

    public boolean getActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    @XmlTransient
    public Collection<Orders> getOrdersCollection() {
        return ordersCollection;
    }

    public void setOrdersCollection(Collection<Orders> ordersCollection) {
        this.ordersCollection = ordersCollection;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (discountId != null ? discountId.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof Discounts)) {
            return false;
        }
        Discounts other = (Discounts) object;
        if ((this.discountId == null && other.discountId != null) || (this.discountId != null && !this.discountId.equals(other.discountId))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "com.TechZoneStore.ebeans.Discounts[ discountId=" + discountId + " ]";
    }
    
}
