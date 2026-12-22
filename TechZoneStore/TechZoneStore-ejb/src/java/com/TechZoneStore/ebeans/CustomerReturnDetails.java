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
import java.math.BigDecimal;

/**
 *
 * @author ASUS
 */
@Entity
@Table(name = "Customer_Return_Details")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "CustomerReturnDetails.findAll", query = "SELECT c FROM CustomerReturnDetails c"),
    @NamedQuery(name = "CustomerReturnDetails.findByReturnDetailId", query = "SELECT c FROM CustomerReturnDetails c WHERE c.returnDetailId = :returnDetailId"),
    @NamedQuery(name = "CustomerReturnDetails.findByQuantityReturned", query = "SELECT c FROM CustomerReturnDetails c WHERE c.quantityReturned = :quantityReturned"),
    @NamedQuery(name = "CustomerReturnDetails.findByConditionStatus", query = "SELECT c FROM CustomerReturnDetails c WHERE c.conditionStatus = :conditionStatus"),
    @NamedQuery(name = "CustomerReturnDetails.findByRefundAmount", query = "SELECT c FROM CustomerReturnDetails c WHERE c.refundAmount = :refundAmount")})
public class CustomerReturnDetails implements Serializable {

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
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 50)
    @Column(name = "condition_status")
    private String conditionStatus;
    // @Max(value=?)  @Min(value=?)//if you know range of your decimal fields consider using these annotations to enforce field validation
    @Basic(optional = false)
    @NotNull
    @Column(name = "refund_amount")
    private BigDecimal refundAmount;
    @JoinColumn(name = "return_id", referencedColumnName = "return_id")
    @ManyToOne(optional = false)
    private CustomerReturns returnId;
    @JoinColumn(name = "order_detail_id", referencedColumnName = "order_detail_id")
    @ManyToOne(optional = false)
    private OrderDetails orderDetailId;

    public CustomerReturnDetails() {
    }

    public CustomerReturnDetails(String returnDetailId) {
        this.returnDetailId = returnDetailId;
    }

    public CustomerReturnDetails(String returnDetailId, int quantityReturned, String conditionStatus, BigDecimal refundAmount) {
        this.returnDetailId = returnDetailId;
        this.quantityReturned = quantityReturned;
        this.conditionStatus = conditionStatus;
        this.refundAmount = refundAmount;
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

    public String getConditionStatus() {
        return conditionStatus;
    }

    public void setConditionStatus(String conditionStatus) {
        this.conditionStatus = conditionStatus;
    }

    public BigDecimal getRefundAmount() {
        return refundAmount;
    }

    public void setRefundAmount(BigDecimal refundAmount) {
        this.refundAmount = refundAmount;
    }

    public CustomerReturns getReturnId() {
        return returnId;
    }

    public void setReturnId(CustomerReturns returnId) {
        this.returnId = returnId;
    }

    public OrderDetails getOrderDetailId() {
        return orderDetailId;
    }

    public void setOrderDetailId(OrderDetails orderDetailId) {
        this.orderDetailId = orderDetailId;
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
        if (!(object instanceof CustomerReturnDetails)) {
            return false;
        }
        CustomerReturnDetails other = (CustomerReturnDetails) object;
        if ((this.returnDetailId == null && other.returnDetailId != null) || (this.returnDetailId != null && !this.returnDetailId.equals(other.returnDetailId))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "com.TechZoneStore.ebeans.CustomerReturnDetails[ returnDetailId=" + returnDetailId + " ]";
    }
    
}
