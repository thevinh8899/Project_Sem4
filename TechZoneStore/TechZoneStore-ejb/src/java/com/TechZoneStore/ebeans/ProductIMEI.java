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
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlTransient;
import java.io.Serializable;
import java.util.Collection;
import java.util.Date;

/**
 *
 * @author ASUS
 */
@Entity
@Table(name = "Product_IMEI")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "ProductIMEI.findAll", query = "SELECT p FROM ProductIMEI p"),
    @NamedQuery(name = "ProductIMEI.findByImeiId", query = "SELECT p FROM ProductIMEI p WHERE p.imeiId = :imeiId"),
    @NamedQuery(name = "ProductIMEI.findByImeiNumber", query = "SELECT p FROM ProductIMEI p WHERE p.imeiNumber = :imeiNumber"),
    @NamedQuery(name = "ProductIMEI.findByImeiStatus", query = "SELECT p FROM ProductIMEI p WHERE p.imeiStatus = :imeiStatus"),
    @NamedQuery(name = "ProductIMEI.findByImportDate", query = "SELECT p FROM ProductIMEI p WHERE p.importDate = :importDate"),
    @NamedQuery(name = "ProductIMEI.findByWarrantyStartDate", query = "SELECT p FROM ProductIMEI p WHERE p.warrantyStartDate = :warrantyStartDate"),
    @NamedQuery(name = "ProductIMEI.findByWarrantyEndDate", query = "SELECT p FROM ProductIMEI p WHERE p.warrantyEndDate = :warrantyEndDate")})
public class ProductIMEI implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 20)
    @Column(name = "imei_id")
    private String imeiId;
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 20)
    @Column(name = "imei_number")
    private String imeiNumber;
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 30)
    @Column(name = "imei_status")
    private String imeiStatus;
    @Basic(optional = false)
    @NotNull
    @Column(name = "import_date")
    @Temporal(TemporalType.TIMESTAMP)
    private Date importDate;
    @Column(name = "warranty_start_date")
    @Temporal(TemporalType.TIMESTAMP)
    private Date warrantyStartDate;
    @Column(name = "warranty_end_date")
    @Temporal(TemporalType.TIMESTAMP)
    private Date warrantyEndDate;
    @JoinColumn(name = "receipt_detail_id", referencedColumnName = "receipt_detail_id")
    @ManyToOne(optional = false)
    private GoodsReceiptDetails receiptDetailId;
    @JoinColumn(name = "order_detail_id", referencedColumnName = "order_detail_id")
    @ManyToOne
    private OrderDetails orderDetailId;
    @JoinColumn(name = "product_id", referencedColumnName = "product_id")
    @ManyToOne(optional = false)
    private Products productId;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "imeiId")
    private Collection<WarrantyTicket> warrantyTicketCollection;

    public ProductIMEI() {
    }

    public ProductIMEI(String imeiId) {
        this.imeiId = imeiId;
    }

    public ProductIMEI(String imeiId, String imeiNumber, String imeiStatus, Date importDate) {
        this.imeiId = imeiId;
        this.imeiNumber = imeiNumber;
        this.imeiStatus = imeiStatus;
        this.importDate = importDate;
    }

    public String getImeiId() {
        return imeiId;
    }

    public void setImeiId(String imeiId) {
        this.imeiId = imeiId;
    }

    public String getImeiNumber() {
        return imeiNumber;
    }

    public void setImeiNumber(String imeiNumber) {
        this.imeiNumber = imeiNumber;
    }

    public String getImeiStatus() {
        return imeiStatus;
    }

    public void setImeiStatus(String imeiStatus) {
        this.imeiStatus = imeiStatus;
    }

    public Date getImportDate() {
        return importDate;
    }

    public void setImportDate(Date importDate) {
        this.importDate = importDate;
    }

    public Date getWarrantyStartDate() {
        return warrantyStartDate;
    }

    public void setWarrantyStartDate(Date warrantyStartDate) {
        this.warrantyStartDate = warrantyStartDate;
    }

    public Date getWarrantyEndDate() {
        return warrantyEndDate;
    }

    public void setWarrantyEndDate(Date warrantyEndDate) {
        this.warrantyEndDate = warrantyEndDate;
    }

    public GoodsReceiptDetails getReceiptDetailId() {
        return receiptDetailId;
    }

    public void setReceiptDetailId(GoodsReceiptDetails receiptDetailId) {
        this.receiptDetailId = receiptDetailId;
    }

    public OrderDetails getOrderDetailId() {
        return orderDetailId;
    }

    public void setOrderDetailId(OrderDetails orderDetailId) {
        this.orderDetailId = orderDetailId;
    }

    public Products getProductId() {
        return productId;
    }

    public void setProductId(Products productId) {
        this.productId = productId;
    }

    @XmlTransient
    public Collection<WarrantyTicket> getWarrantyTicketCollection() {
        return warrantyTicketCollection;
    }

    public void setWarrantyTicketCollection(Collection<WarrantyTicket> warrantyTicketCollection) {
        this.warrantyTicketCollection = warrantyTicketCollection;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (imeiId != null ? imeiId.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof ProductIMEI)) {
            return false;
        }
        ProductIMEI other = (ProductIMEI) object;
        if ((this.imeiId == null && other.imeiId != null) || (this.imeiId != null && !this.imeiId.equals(other.imeiId))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "com.TechZoneStore.ebeans.ProductIMEI[ imeiId=" + imeiId + " ]";
    }
    
}
