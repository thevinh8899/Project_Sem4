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
@Table(name = "Supplier_Returns")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "SupplierReturns.findAll", query = "SELECT s FROM SupplierReturns s"),
    @NamedQuery(name = "SupplierReturns.findByReturnId", query = "SELECT s FROM SupplierReturns s WHERE s.returnId = :returnId"),
    @NamedQuery(name = "SupplierReturns.findByReturnDate", query = "SELECT s FROM SupplierReturns s WHERE s.returnDate = :returnDate"),
    @NamedQuery(name = "SupplierReturns.findByReturnStatus", query = "SELECT s FROM SupplierReturns s WHERE s.returnStatus = :returnStatus"),
    @NamedQuery(name = "SupplierReturns.findByReason", query = "SELECT s FROM SupplierReturns s WHERE s.reason = :reason")})
public class SupplierReturns implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 15)
    @Column(name = "return_id")
    private String returnId;
    @Basic(optional = false)
    @NotNull
    @Column(name = "return_date")
    @Temporal(TemporalType.TIMESTAMP)
    private Date returnDate;
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 30)
    @Column(name = "return_status")
    private String returnStatus;
    @Size(max = 255)
    @Column(name = "reason")
    private String reason;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "returnId")
    private Collection<SupplierReturnDetails> supplierReturnDetailsCollection;
    @JoinColumn(name = "employee_id", referencedColumnName = "employee_id")
    @ManyToOne(optional = false)
    private Employees employeeId;
    @JoinColumn(name = "receipt_id", referencedColumnName = "receipt_id")
    @ManyToOne(optional = false)
    private GoodsReceipts receiptId;
    @JoinColumn(name = "supplier_id", referencedColumnName = "supplier_id")
    @ManyToOne(optional = false)
    private Suppliers supplierId;

    public SupplierReturns() {
    }

    public SupplierReturns(String returnId) {
        this.returnId = returnId;
    }

    public SupplierReturns(String returnId, Date returnDate, String returnStatus) {
        this.returnId = returnId;
        this.returnDate = returnDate;
        this.returnStatus = returnStatus;
    }

    public String getReturnId() {
        return returnId;
    }

    public void setReturnId(String returnId) {
        this.returnId = returnId;
    }

    public Date getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(Date returnDate) {
        this.returnDate = returnDate;
    }

    public String getReturnStatus() {
        return returnStatus;
    }

    public void setReturnStatus(String returnStatus) {
        this.returnStatus = returnStatus;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    @XmlTransient
    public Collection<SupplierReturnDetails> getSupplierReturnDetailsCollection() {
        return supplierReturnDetailsCollection;
    }

    public void setSupplierReturnDetailsCollection(Collection<SupplierReturnDetails> supplierReturnDetailsCollection) {
        this.supplierReturnDetailsCollection = supplierReturnDetailsCollection;
    }

    public Employees getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Employees employeeId) {
        this.employeeId = employeeId;
    }

    public GoodsReceipts getReceiptId() {
        return receiptId;
    }

    public void setReceiptId(GoodsReceipts receiptId) {
        this.receiptId = receiptId;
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
        hash += (returnId != null ? returnId.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof SupplierReturns)) {
            return false;
        }
        SupplierReturns other = (SupplierReturns) object;
        if ((this.returnId == null && other.returnId != null) || (this.returnId != null && !this.returnId.equals(other.returnId))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "com.TechZoneStore.ebeans.SupplierReturns[ returnId=" + returnId + " ]";
    }
    
}
