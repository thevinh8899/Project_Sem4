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
@Table(name = "Employees")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "Employees.findAll", query = "SELECT e FROM Employees e"),
    @NamedQuery(name = "Employees.findByEmployeeId", query = "SELECT e FROM Employees e WHERE e.employeeId = :employeeId"),
    @NamedQuery(name = "Employees.findByEmployeeFullName", query = "SELECT e FROM Employees e WHERE e.employeeFullName = :employeeFullName"),
    @NamedQuery(name = "Employees.findByEmployeeBirth", query = "SELECT e FROM Employees e WHERE e.employeeBirth = :employeeBirth"),
    @NamedQuery(name = "Employees.findByEmployeeAddress", query = "SELECT e FROM Employees e WHERE e.employeeAddress = :employeeAddress"),
    @NamedQuery(name = "Employees.findByEmployeePhone", query = "SELECT e FROM Employees e WHERE e.employeePhone = :employeePhone"),
    @NamedQuery(name = "Employees.findByEmployeeEmail", query = "SELECT e FROM Employees e WHERE e.employeeEmail = :employeeEmail"),
    @NamedQuery(name = "Employees.findByPosition", query = "SELECT e FROM Employees e WHERE e.position = :position")})
public class Employees implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 10)
    @Column(name = "employee_id")
    private String employeeId;
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 100)
    @Column(name = "employee_full_name")
    private String employeeFullName;
    @Basic(optional = false)
    @NotNull
    @Column(name = "employee_birth")
    @Temporal(TemporalType.DATE)
    private Date employeeBirth;
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 255)
    @Column(name = "employee_address")
    private String employeeAddress;
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 15)
    @Column(name = "employee_phone")
    private String employeePhone;
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 255)
    @Column(name = "employee_email")
    private String employeeEmail;
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 50)
    @Column(name = "position")
    private String position;
    @OneToMany(mappedBy = "employeeId")
    private Collection<Orders> ordersCollection;
    @OneToMany(mappedBy = "employeeId")
    private Collection<FeedbackResponses> feedbackResponsesCollection;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "employeeId")
    private Collection<Stocktaking> stocktakingCollection;
    @OneToMany(mappedBy = "employeeId")
    private Collection<WarrantyTicket> warrantyTicketCollection;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "employeeId")
    private Collection<SupplierReturns> supplierReturnsCollection;
    @OneToMany(mappedBy = "employeeId")
    private Collection<CustomerReturns> customerReturnsCollection;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "employeeId")
    private Collection<GoodsReceipts> goodsReceiptsCollection;
    @OneToMany(mappedBy = "employeeId")
    private Collection<Accounts> accountsCollection;

    public Employees() {
    }

    public Employees(String employeeId) {
        this.employeeId = employeeId;
    }

    public Employees(String employeeId, String employeeFullName, Date employeeBirth, String employeeAddress, String employeePhone, String employeeEmail, String position) {
        this.employeeId = employeeId;
        this.employeeFullName = employeeFullName;
        this.employeeBirth = employeeBirth;
        this.employeeAddress = employeeAddress;
        this.employeePhone = employeePhone;
        this.employeeEmail = employeeEmail;
        this.position = position;
    }

    public String getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(String employeeId) {
        this.employeeId = employeeId;
    }

    public String getEmployeeFullName() {
        return employeeFullName;
    }

    public void setEmployeeFullName(String employeeFullName) {
        this.employeeFullName = employeeFullName;
    }

    public Date getEmployeeBirth() {
        return employeeBirth;
    }

    public void setEmployeeBirth(Date employeeBirth) {
        this.employeeBirth = employeeBirth;
    }

    public String getEmployeeAddress() {
        return employeeAddress;
    }

    public void setEmployeeAddress(String employeeAddress) {
        this.employeeAddress = employeeAddress;
    }

    public String getEmployeePhone() {
        return employeePhone;
    }

    public void setEmployeePhone(String employeePhone) {
        this.employeePhone = employeePhone;
    }

    public String getEmployeeEmail() {
        return employeeEmail;
    }

    public void setEmployeeEmail(String employeeEmail) {
        this.employeeEmail = employeeEmail;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    @XmlTransient
    public Collection<Orders> getOrdersCollection() {
        return ordersCollection;
    }

    public void setOrdersCollection(Collection<Orders> ordersCollection) {
        this.ordersCollection = ordersCollection;
    }

    @XmlTransient
    public Collection<FeedbackResponses> getFeedbackResponsesCollection() {
        return feedbackResponsesCollection;
    }

    public void setFeedbackResponsesCollection(Collection<FeedbackResponses> feedbackResponsesCollection) {
        this.feedbackResponsesCollection = feedbackResponsesCollection;
    }

    @XmlTransient
    public Collection<Stocktaking> getStocktakingCollection() {
        return stocktakingCollection;
    }

    public void setStocktakingCollection(Collection<Stocktaking> stocktakingCollection) {
        this.stocktakingCollection = stocktakingCollection;
    }

    @XmlTransient
    public Collection<WarrantyTicket> getWarrantyTicketCollection() {
        return warrantyTicketCollection;
    }

    public void setWarrantyTicketCollection(Collection<WarrantyTicket> warrantyTicketCollection) {
        this.warrantyTicketCollection = warrantyTicketCollection;
    }

    @XmlTransient
    public Collection<SupplierReturns> getSupplierReturnsCollection() {
        return supplierReturnsCollection;
    }

    public void setSupplierReturnsCollection(Collection<SupplierReturns> supplierReturnsCollection) {
        this.supplierReturnsCollection = supplierReturnsCollection;
    }

    @XmlTransient
    public Collection<CustomerReturns> getCustomerReturnsCollection() {
        return customerReturnsCollection;
    }

    public void setCustomerReturnsCollection(Collection<CustomerReturns> customerReturnsCollection) {
        this.customerReturnsCollection = customerReturnsCollection;
    }

    @XmlTransient
    public Collection<GoodsReceipts> getGoodsReceiptsCollection() {
        return goodsReceiptsCollection;
    }

    public void setGoodsReceiptsCollection(Collection<GoodsReceipts> goodsReceiptsCollection) {
        this.goodsReceiptsCollection = goodsReceiptsCollection;
    }

    @XmlTransient
    public Collection<Accounts> getAccountsCollection() {
        return accountsCollection;
    }

    public void setAccountsCollection(Collection<Accounts> accountsCollection) {
        this.accountsCollection = accountsCollection;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (employeeId != null ? employeeId.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof Employees)) {
            return false;
        }
        Employees other = (Employees) object;
        if ((this.employeeId == null && other.employeeId != null) || (this.employeeId != null && !this.employeeId.equals(other.employeeId))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "com.TechZoneStore.ebeans.Employees[ employeeId=" + employeeId + " ]";
    }
    
}
