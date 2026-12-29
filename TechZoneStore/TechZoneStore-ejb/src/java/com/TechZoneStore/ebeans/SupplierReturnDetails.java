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
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.xml.bind.annotation.XmlRootElement;
import java.io.Serializable;

/**
 *
 * @author ASUS
 */
@Entity
@Table(name = "Supplier_Return_Details")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "SupplierReturnDetails.findAll", query = "SELECT s FROM SupplierReturnDetails s"),
    @NamedQuery(name = "SupplierReturnDetails.findByReturnDetailId", query = "SELECT s FROM SupplierReturnDetails s WHERE s.returnDetailId = :returnDetailId"),
    @NamedQuery(name = "SupplierReturnDetails.findByQuantityReturned", query = "SELECT s FROM SupplierReturnDetails s WHERE s.quantityReturned = :quantityReturned"),
    @NamedQuery(name = "SupplierReturnDetails.findByReturnNote", query = "SELECT s FROM SupplierReturnDetails s WHERE s.returnNote = :returnNote")})
public class SupplierReturnDetails implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 20)
    @Column(name = "return_detail_id")
    private String returnDetailId;
    @Basic(optional = false)
    @NotNull
    @Column(name = "quantity_returned")
    private int quantityReturned;
    @Size(max = 255)
    @Column(name = "return_note")
    private String returnNote;
    @JoinColumn(name = "receipt_detail_id", referencedColumnName = "receipt_detail_id")
    @ManyToOne(optional = false)
    private GoodsReceiptDetails receiptDetailId;
    @JoinColumn(name = "product_id", referencedColumnName = "product_id")
    @ManyToOne(optional = false)
    private Products productId;
    @JoinColumn(name = "return_id", referencedColumnName = "return_id")
    @ManyToOne(optional = false)
    private SupplierReturns returnId;

    public SupplierReturnDetails() {
    }

    public SupplierReturnDetails(String returnDetailId) {
        this.returnDetailId = returnDetailId;
    }

    public SupplierReturnDetails(String returnDetailId, int quantityReturned) {
        this.returnDetailId = returnDetailId;
        this.quantityReturned = quantityReturned;
    }

    public String getReturnDetailId() {
        return returnDetailId;
    }

    public void setReturnDetailId(String returnDetailId) {
        this.returnDetailId = returnDetailId;
    }

    public int getQuantityReturned() {
        return quantityReturned;
    }

    public void setQuantityReturned(int quantityReturned) {
        this.quantityReturned = quantityReturned;
    }

    public String getReturnNote() {
        return returnNote;
    }

    public void setReturnNote(String returnNote) {
        this.returnNote = returnNote;
    }

    public GoodsReceiptDetails getReceiptDetailId() {
        return receiptDetailId;
    }

    public void setReceiptDetailId(GoodsReceiptDetails receiptDetailId) {
        this.receiptDetailId = receiptDetailId;
    }

    public Products getProductId() {
        return productId;
    }

    public void setProductId(Products productId) {
        this.productId = productId;
    }

    public SupplierReturns getReturnId() {
        return returnId;
    }

    public void setReturnId(SupplierReturns returnId) {
        this.returnId = returnId;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (returnDetailId != null ? returnDetailId.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof SupplierReturnDetails)) {
            return false;
        }
        SupplierReturnDetails other = (SupplierReturnDetails) object;
        if ((this.returnDetailId == null && other.returnDetailId != null) || (this.returnDetailId != null && !this.returnDetailId.equals(other.returnDetailId))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "com.TechZoneStore.ebeans.SupplierReturnDetails[ returnDetailId=" + returnDetailId + " ]";
    }
    
}
