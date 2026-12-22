/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.TechZoneStore.ebeans;

import jakarta.persistence.Basic;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.NamedQueries;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlTransient;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Collection;

/**
 *
 * @author ASUS
 */
@Entity
@Table(name = "Goods_Receipt_Details")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "GoodsReceiptDetails.findAll", query = "SELECT g FROM GoodsReceiptDetails g"),
    @NamedQuery(name = "GoodsReceiptDetails.findByReceiptDetailId", query = "SELECT g FROM GoodsReceiptDetails g WHERE g.receiptDetailId = :receiptDetailId"),
    @NamedQuery(name = "GoodsReceiptDetails.findByQuantityReceived", query = "SELECT g FROM GoodsReceiptDetails g WHERE g.quantityReceived = :quantityReceived"),
    @NamedQuery(name = "GoodsReceiptDetails.findByQuantityAccepted", query = "SELECT g FROM GoodsReceiptDetails g WHERE g.quantityAccepted = :quantityAccepted"),
    @NamedQuery(name = "GoodsReceiptDetails.findByQuantityRejected", query = "SELECT g FROM GoodsReceiptDetails g WHERE g.quantityRejected = :quantityRejected"),
    @NamedQuery(name = "GoodsReceiptDetails.findByUnitCost", query = "SELECT g FROM GoodsReceiptDetails g WHERE g.unitCost = :unitCost"),
    @NamedQuery(name = "GoodsReceiptDetails.findByInspectionNote", query = "SELECT g FROM GoodsReceiptDetails g WHERE g.inspectionNote = :inspectionNote")})
public class GoodsReceiptDetails implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 20)
    @Column(name = "receipt_detail_id")
    private String receiptDetailId;
    @Basic(optional = false)
    @NotNull
    @Column(name = "quantity_received")
    private int quantityReceived;
    @Basic(optional = false)
    @NotNull
    @Column(name = "quantity_accepted")
    private int quantityAccepted;
    @Basic(optional = false)
    @NotNull
    @Column(name = "quantity_rejected")
    private int quantityRejected;
    // @Max(value=?)  @Min(value=?)//if you know range of your decimal fields consider using these annotations to enforce field validation
    @Basic(optional = false)
    @NotNull
    @Column(name = "unit_cost")
    private BigDecimal unitCost;
    @Size(max = 255)
    @Column(name = "inspection_note")
    private String inspectionNote;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "receiptDetailId")
    private Collection<ProductIMEI> productIMEICollection;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "receiptDetailId")
    private Collection<SupplierReturnDetails> supplierReturnDetailsCollection;
    @JoinColumn(name = "receipt_id", referencedColumnName = "receipt_id")
    @ManyToOne(optional = false)
    private GoodsReceipts receiptId;
    @JoinColumn(name = "product_id", referencedColumnName = "product_id")
    @ManyToOne(optional = false)
    private Products productId;

    public GoodsReceiptDetails() {
    }

    public GoodsReceiptDetails(String receiptDetailId) {
        this.receiptDetailId = receiptDetailId;
    }

    public GoodsReceiptDetails(String receiptDetailId, int quantityReceived, int quantityAccepted, int quantityRejected, BigDecimal unitCost) {
        this.receiptDetailId = receiptDetailId;
        this.quantityReceived = quantityReceived;
        this.quantityAccepted = quantityAccepted;
        this.quantityRejected = quantityRejected;
        this.unitCost = unitCost;
    }

    public String getReceiptDetailId() {
        return receiptDetailId;
    }

    public void setReceiptDetailId(String receiptDetailId) {
        this.receiptDetailId = receiptDetailId;
    }

    public int getQuantityReceived() {
        return quantityReceived;
    }

    public void setQuantityReceived(int quantityReceived) {
        this.quantityReceived = quantityReceived;
    }

    public int getQuantityAccepted() {
        return quantityAccepted;
    }

    public void setQuantityAccepted(int quantityAccepted) {
        this.quantityAccepted = quantityAccepted;
    }

    public int getQuantityRejected() {
        return quantityRejected;
    }

    public void setQuantityRejected(int quantityRejected) {
        this.quantityRejected = quantityRejected;
    }

    public BigDecimal getUnitCost() {
        return unitCost;
    }

    public void setUnitCost(BigDecimal unitCost) {
        this.unitCost = unitCost;
    }

    public String getInspectionNote() {
        return inspectionNote;
    }

    public void setInspectionNote(String inspectionNote) {
        this.inspectionNote = inspectionNote;
    }

    @XmlTransient
    public Collection<ProductIMEI> getProductIMEICollection() {
        return productIMEICollection;
    }

    public void setProductIMEICollection(Collection<ProductIMEI> productIMEICollection) {
        this.productIMEICollection = productIMEICollection;
    }

    @XmlTransient
    public Collection<SupplierReturnDetails> getSupplierReturnDetailsCollection() {
        return supplierReturnDetailsCollection;
    }

    public void setSupplierReturnDetailsCollection(Collection<SupplierReturnDetails> supplierReturnDetailsCollection) {
        this.supplierReturnDetailsCollection = supplierReturnDetailsCollection;
    }

    public GoodsReceipts getReceiptId() {
        return receiptId;
    }

    public void setReceiptId(GoodsReceipts receiptId) {
        this.receiptId = receiptId;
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
        hash += (receiptDetailId != null ? receiptDetailId.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof GoodsReceiptDetails)) {
            return false;
        }
        GoodsReceiptDetails other = (GoodsReceiptDetails) object;
        if ((this.receiptDetailId == null && other.receiptDetailId != null) || (this.receiptDetailId != null && !this.receiptDetailId.equals(other.receiptDetailId))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "com.TechZoneStore.ebeans.GoodsReceiptDetails[ receiptDetailId=" + receiptDetailId + " ]";
    }
    
}
