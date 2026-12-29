/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.TechZoneStore.ebeans;

import jakarta.persistence.Basic;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.NamedQueries;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.xml.bind.annotation.XmlRootElement;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 *
 * @author ASUS
 */
@Entity
@Table(name = "Price_History")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "PriceHistory.findAll", query = "SELECT p FROM PriceHistory p"),
    @NamedQuery(name = "PriceHistory.findByHistoryId", query = "SELECT p FROM PriceHistory p WHERE p.historyId = :historyId"),
    @NamedQuery(name = "PriceHistory.findByOldPrice", query = "SELECT p FROM PriceHistory p WHERE p.oldPrice = :oldPrice"),
    @NamedQuery(name = "PriceHistory.findByNewPrice", query = "SELECT p FROM PriceHistory p WHERE p.newPrice = :newPrice"),
    @NamedQuery(name = "PriceHistory.findByDayApply", query = "SELECT p FROM PriceHistory p WHERE p.dayApply = :dayApply"),
    @NamedQuery(name = "PriceHistory.findByApprovalStatus", query = "SELECT p FROM PriceHistory p WHERE p.approvalStatus = :approvalStatus")})
public class PriceHistory implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 15)
    @Column(name = "history_id")
    private String historyId;
    // @Max(value=?)  @Min(value=?)//if you know range of your decimal fields consider using these annotations to enforce field validation
    @Basic(optional = false)
    @NotNull
    @Column(name = "old_price")
    private BigDecimal oldPrice;
    @Basic(optional = false)
    @NotNull
    @Column(name = "new_price")
    private BigDecimal newPrice;
    @Basic(optional = false)
    @NotNull
    @Column(name = "day_apply")
    @Temporal(TemporalType.TIMESTAMP)
    private Date dayApply;
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 40)
    @Column(name = "approval_status")
    private String approvalStatus;
    @JoinColumn(name = "product_id", referencedColumnName = "product_id")
    @ManyToOne(optional = false)
    private Products productId;

    public PriceHistory() {
    }

    public PriceHistory(String historyId) {
        this.historyId = historyId;
    }

    public PriceHistory(String historyId, BigDecimal oldPrice, BigDecimal newPrice, Date dayApply, String approvalStatus) {
        this.historyId = historyId;
        this.oldPrice = oldPrice;
        this.newPrice = newPrice;
        this.dayApply = dayApply;
        this.approvalStatus = approvalStatus;
    }

    public String getHistoryId() {
        return historyId;
    }

    public void setHistoryId(String historyId) {
        this.historyId = historyId;
    }

    public BigDecimal getOldPrice() {
        return oldPrice;
    }

    public void setOldPrice(BigDecimal oldPrice) {
        this.oldPrice = oldPrice;
    }

    public BigDecimal getNewPrice() {
        return newPrice;
    }

    public void setNewPrice(BigDecimal newPrice) {
        this.newPrice = newPrice;
    }

    public Date getDayApply() {
        return dayApply;
    }

    public void setDayApply(Date dayApply) {
        this.dayApply = dayApply;
    }

    public String getApprovalStatus() {
        return approvalStatus;
    }

    public void setApprovalStatus(String approvalStatus) {
        this.approvalStatus = approvalStatus;
    }

    public Products getProductId() {
        return productId;
    }

    public void setProductId(Products productId) {
        this.productId = productId;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (historyId != null ? historyId.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof PriceHistory)) {
            return false;
        }
        PriceHistory other = (PriceHistory) object;
        if ((this.historyId == null && other.historyId != null) || (this.historyId != null && !this.historyId.equals(other.historyId))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "com.TechZoneStore.ebeans.PriceHistory[ historyId=" + historyId + " ]";
    }
    
}
