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
@Table(name = "Warranty_Ticket")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "WarrantyTicket.findAll", query = "SELECT w FROM WarrantyTicket w"),
    @NamedQuery(name = "WarrantyTicket.findByTicketId", query = "SELECT w FROM WarrantyTicket w WHERE w.ticketId = :ticketId"),
    @NamedQuery(name = "WarrantyTicket.findByWarrantyDescription", query = "SELECT w FROM WarrantyTicket w WHERE w.warrantyDescription = :warrantyDescription"),
    @NamedQuery(name = "WarrantyTicket.findByWarrantyStatus", query = "SELECT w FROM WarrantyTicket w WHERE w.warrantyStatus = :warrantyStatus"),
    @NamedQuery(name = "WarrantyTicket.findByWarrantyFee", query = "SELECT w FROM WarrantyTicket w WHERE w.warrantyFee = :warrantyFee"),
    @NamedQuery(name = "WarrantyTicket.findByReceivedDate", query = "SELECT w FROM WarrantyTicket w WHERE w.receivedDate = :receivedDate"),
    @NamedQuery(name = "WarrantyTicket.findByCompletedDate", query = "SELECT w FROM WarrantyTicket w WHERE w.completedDate = :completedDate"),
    @NamedQuery(name = "WarrantyTicket.findByResolution", query = "SELECT w FROM WarrantyTicket w WHERE w.resolution = :resolution")})
public class WarrantyTicket implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 30)
    @Column(name = "ticket_id")
    private String ticketId;
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 255)
    @Column(name = "warranty_description")
    private String warrantyDescription;
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 40)
    @Column(name = "warranty_status")
    private String warrantyStatus;
    // @Max(value=?)  @Min(value=?)//if you know range of your decimal fields consider using these annotations to enforce field validation
    @Basic(optional = false)
    @NotNull
    @Column(name = "warranty_fee")
    private BigDecimal warrantyFee;
    @Basic(optional = false)
    @NotNull
    @Column(name = "received_date")
    @Temporal(TemporalType.TIMESTAMP)
    private Date receivedDate;
    @Column(name = "completed_date")
    @Temporal(TemporalType.TIMESTAMP)
    private Date completedDate;
    @Size(max = 255)
    @Column(name = "resolution")
    private String resolution;
    @JoinColumn(name = "employee_id", referencedColumnName = "employee_id")
    @ManyToOne
    private Employees employeeId;
    @JoinColumn(name = "imei_id", referencedColumnName = "imei_id")
    @ManyToOne(optional = false)
    private ProductIMEI imeiId;

    public WarrantyTicket() {
    }

    public WarrantyTicket(String ticketId) {
        this.ticketId = ticketId;
    }

    public WarrantyTicket(String ticketId, String warrantyDescription, String warrantyStatus, BigDecimal warrantyFee, Date receivedDate) {
        this.ticketId = ticketId;
        this.warrantyDescription = warrantyDescription;
        this.warrantyStatus = warrantyStatus;
        this.warrantyFee = warrantyFee;
        this.receivedDate = receivedDate;
    }

    public String getTicketId() {
        return ticketId;
    }

    public void setTicketId(String ticketId) {
        this.ticketId = ticketId;
    }

    public String getWarrantyDescription() {
        return warrantyDescription;
    }

    public void setWarrantyDescription(String warrantyDescription) {
        this.warrantyDescription = warrantyDescription;
    }

    public String getWarrantyStatus() {
        return warrantyStatus;
    }

    public void setWarrantyStatus(String warrantyStatus) {
        this.warrantyStatus = warrantyStatus;
    }

    public BigDecimal getWarrantyFee() {
        return warrantyFee;
    }

    public void setWarrantyFee(BigDecimal warrantyFee) {
        this.warrantyFee = warrantyFee;
    }

    public Date getReceivedDate() {
        return receivedDate;
    }

    public void setReceivedDate(Date receivedDate) {
        this.receivedDate = receivedDate;
    }

    public Date getCompletedDate() {
        return completedDate;
    }

    public void setCompletedDate(Date completedDate) {
        this.completedDate = completedDate;
    }

    public String getResolution() {
        return resolution;
    }

    public void setResolution(String resolution) {
        this.resolution = resolution;
    }

    public Employees getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Employees employeeId) {
        this.employeeId = employeeId;
    }

    public ProductIMEI getImeiId() {
        return imeiId;
    }

    public void setImeiId(ProductIMEI imeiId) {
        this.imeiId = imeiId;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (ticketId != null ? ticketId.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof WarrantyTicket)) {
            return false;
        }
        WarrantyTicket other = (WarrantyTicket) object;
        if ((this.ticketId == null && other.ticketId != null) || (this.ticketId != null && !this.ticketId.equals(other.ticketId))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "com.TechZoneStore.ebeans.WarrantyTicket[ ticketId=" + ticketId + " ]";
    }
    
}
