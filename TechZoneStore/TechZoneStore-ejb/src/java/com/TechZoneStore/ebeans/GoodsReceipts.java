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
@Table(name = "Goods_Receipts")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "GoodsReceipts.findAll", query = "SELECT g FROM GoodsReceipts g"),
    @NamedQuery(name = "GoodsReceipts.findByReceiptId", query = "SELECT g FROM GoodsReceipts g WHERE g.receiptId = :receiptId"),
    @NamedQuery(name = "GoodsReceipts.findBySupplierDeliveryNote", query = "SELECT g FROM GoodsReceipts g WHERE g.supplierDeliveryNote = :supplierDeliveryNote"),
    @NamedQuery(name = "GoodsReceipts.findByReceiptDate", query = "SELECT g FROM GoodsReceipts g WHERE g.receiptDate = :receiptDate"),
    @NamedQuery(name = "GoodsReceipts.findByReceiptStatus", query = "SELECT g FROM GoodsReceipts g WHERE g.receiptStatus = :receiptStatus"),
    @NamedQuery(name = "GoodsReceipts.findByNote", query = "SELECT g FROM GoodsReceipts g WHERE g.note = :note"),
    @NamedQuery(name = "GoodsReceipts.findByConfirmedAt", query = "SELECT g FROM GoodsReceipts g WHERE g.confirmedAt = :confirmedAt")})
public class GoodsReceipts implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 15)
    @Column(name = "receipt_id")
    private String receiptId;
    @Size(max = 50)
    @Column(name = "supplier_delivery_note")
    private String supplierDeliveryNote;
    @Basic(optional = false)
    @NotNull
    @Column(name = "receipt_date")
    @Temporal(TemporalType.TIMESTAMP)
    private Date receiptDate;
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 30)
    @Column(name = "receipt_status")
    private String receiptStatus;
    @Size(max = 255)
    @Column(name = "note")
    private String note;
    @Column(name = "confirmed_at")
    @Temporal(TemporalType.TIMESTAMP)
    private Date confirmedAt;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "receiptId")
    private Collection<SupplierReturns> supplierReturnsCollection;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "receiptId")
    private Collection<GoodsReceiptDetails> goodsReceiptDetailsCollection;
    @JoinColumn(name = "employee_id", referencedColumnName = "employee_id")
    @ManyToOne(optional = false)
    private Employees employeeId;
    @JoinColumn(name = "supplier_id", referencedColumnName = "supplier_id")
    @ManyToOne(optional = false)
    private Suppliers supplierId;

    public GoodsReceipts() {
    }

    public GoodsReceipts(String receiptId) {
        this.receiptId = receiptId;
    }

    public GoodsReceipts(String receiptId, Date receiptDate, String receiptStatus) {
        this.receiptId = receiptId;
        this.receiptDate = receiptDate;
        this.receiptStatus = receiptStatus;
    }

    public String getReceiptId() {
        return receiptId;
    }

    public void setReceiptId(String receiptId) {
        this.receiptId = receiptId;
    }

    public String getSupplierDeliveryNote() {
        return supplierDeliveryNote;
    }

    public void setSupplierDeliveryNote(String supplierDeliveryNote) {
        this.supplierDeliveryNote = supplierDeliveryNote;
    }

    public Date getReceiptDate() {
        return receiptDate;
    }

    public void setReceiptDate(Date receiptDate) {
        this.receiptDate = receiptDate;
    }

    public String getReceiptStatus() {
        return receiptStatus;
    }

    public void setReceiptStatus(String receiptStatus) {
        this.receiptStatus = receiptStatus;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public Date getConfirmedAt() {
        return confirmedAt;
    }

    public void setConfirmedAt(Date confirmedAt) {
        this.confirmedAt = confirmedAt;
    }

    @XmlTransient
    public Collection<SupplierReturns> getSupplierReturnsCollection() {
        return supplierReturnsCollection;
    }

    public void setSupplierReturnsCollection(Collection<SupplierReturns> supplierReturnsCollection) {
        this.supplierReturnsCollection = supplierReturnsCollection;
    }

    @XmlTransient
    public Collection<GoodsReceiptDetails> getGoodsReceiptDetailsCollection() {
        return goodsReceiptDetailsCollection;
    }

    public void setGoodsReceiptDetailsCollection(Collection<GoodsReceiptDetails> goodsReceiptDetailsCollection) {
        this.goodsReceiptDetailsCollection = goodsReceiptDetailsCollection;
    }

    public Employees getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Employees employeeId) {
        this.employeeId = employeeId;
    }

    public Suppliers getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(Suppliers supplierId) {
        this.supplierId = supplierId;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (receiptId != null ? receiptId.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof GoodsReceipts)) {
            return false;
        }
        GoodsReceipts other = (GoodsReceipts) object;
        if ((this.receiptId == null && other.receiptId != null) || (this.receiptId != null && !this.receiptId.equals(other.receiptId))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "com.TechZoneStore.ebeans.GoodsReceipts[ receiptId=" + receiptId + " ]";
    }
    
}
