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
import java.math.BigDecimal;
import java.util.Collection;
import java.util.Date;

/**
 *
 * @author ASUS
 */
@Entity
@Table(name = "Customer_Returns")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "CustomerReturns.findAll", query = "SELECT c FROM CustomerReturns c"),
    @NamedQuery(name = "CustomerReturns.findByReturnId", query = "SELECT c FROM CustomerReturns c WHERE c.returnId = :returnId"),
    @NamedQuery(name = "CustomerReturns.findByReturnDate", query = "SELECT c FROM CustomerReturns c WHERE c.returnDate = :returnDate"),
    @NamedQuery(name = "CustomerReturns.findByReturnReason", query = "SELECT c FROM CustomerReturns c WHERE c.returnReason = :returnReason"),
    @NamedQuery(name = "CustomerReturns.findByReturnStatus", query = "SELECT c FROM CustomerReturns c WHERE c.returnStatus = :returnStatus"),
    @NamedQuery(name = "CustomerReturns.findByRefundAmount", query = "SELECT c FROM CustomerReturns c WHERE c.refundAmount = :refundAmount"),
    @NamedQuery(name = "CustomerReturns.findByNote", query = "SELECT c FROM CustomerReturns c WHERE c.note = :note")})
public class CustomerReturns implements Serializable {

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
    @Size(min = 1, max = 255)
    @Column(name = "return_reason")
    private String returnReason;
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 30)
    @Column(name = "return_status")
    private String returnStatus;
    // @Max(value=?)  @Min(value=?)//if you know range of your decimal fields consider using these annotations to enforce field validation
    @Basic(optional = false)
    @NotNull
    @Column(name = "refund_amount")
    private BigDecimal refundAmount;
    @Size(max = 255)
    @Column(name = "note")
    private String note;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "returnId")
    private Collection<CustomerReturnDetails> customerReturnDetailsCollection;
    @JoinColumn(name = "employee_id", referencedColumnName = "employee_id")
    @ManyToOne
    private Employees employeeId;
    @JoinColumn(name = "order_id", referencedColumnName = "order_id")
    @ManyToOne(optional = false)
    private Orders orderId;

    public CustomerReturns() {
    }

    public CustomerReturns(String returnId) {
        this.returnId = returnId;
    }

    public CustomerReturns(String returnId, Date returnDate, String returnReason, String returnStatus, BigDecimal refundAmount) {
        this.returnId = returnId;
        this.returnDate = returnDate;
        this.returnReason = returnReason;
        this.returnStatus = returnStatus;
        this.refundAmount = refundAmount;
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

    public String getReturnReason() {
        return returnReason;
    }

    public void setReturnReason(String returnReason) {
        this.returnReason = returnReason;
    }

    public String getReturnStatus() {
        return returnStatus;
    }

    public void setReturnStatus(String returnStatus) {
        this.returnStatus = returnStatus;
    }

    public BigDecimal getRefundAmount() {
        return refundAmount;
    }

    public void setRefundAmount(BigDecimal refundAmount) {
        this.refundAmount = refundAmount;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    @XmlTransient
    public Collection<CustomerReturnDetails> getCustomerReturnDetailsCollection() {
        return customerReturnDetailsCollection;
    }

    public void setCustomerReturnDetailsCollection(Collection<CustomerReturnDetails> customerReturnDetailsCollection) {
        this.customerReturnDetailsCollection = customerReturnDetailsCollection;
    }

    public Employees getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Employees employeeId) {
        this.employeeId = employeeId;
    }

    public Orders getOrderId() {
        return orderId;
    }

    public void setOrderId(Orders orderId) {
        this.orderId = orderId;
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
        if (!(object instanceof CustomerReturns)) {
            return false;
        }
        CustomerReturns other = (CustomerReturns) object;
        if ((this.returnId == null && other.returnId != null) || (this.returnId != null && !this.returnId.equals(other.returnId))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "com.TechZoneStore.ebeans.CustomerReturns[ returnId=" + returnId + " ]";
    }
    
}
