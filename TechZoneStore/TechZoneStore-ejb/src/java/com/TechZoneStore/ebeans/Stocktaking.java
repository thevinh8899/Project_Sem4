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
@Table(name = "Stocktaking")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "Stocktaking.findAll", query = "SELECT s FROM Stocktaking s"),
    @NamedQuery(name = "Stocktaking.findByStocktakeId", query = "SELECT s FROM Stocktaking s WHERE s.stocktakeId = :stocktakeId"),
    @NamedQuery(name = "Stocktaking.findByStocktakeDate", query = "SELECT s FROM Stocktaking s WHERE s.stocktakeDate = :stocktakeDate"),
    @NamedQuery(name = "Stocktaking.findByStocktakeStatus", query = "SELECT s FROM Stocktaking s WHERE s.stocktakeStatus = :stocktakeStatus"),
    @NamedQuery(name = "Stocktaking.findByNote", query = "SELECT s FROM Stocktaking s WHERE s.note = :note"),
    @NamedQuery(name = "Stocktaking.findByClosedAt", query = "SELECT s FROM Stocktaking s WHERE s.closedAt = :closedAt")})
public class Stocktaking implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 15)
    @Column(name = "stocktake_id")
    private String stocktakeId;
    @Basic(optional = false)
    @NotNull
    @Column(name = "stocktake_date")
    @Temporal(TemporalType.TIMESTAMP)
    private Date stocktakeDate;
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 30)
    @Column(name = "stocktake_status")
    private String stocktakeStatus;
    @Size(max = 255)
    @Column(name = "note")
    private String note;
    @Column(name = "closed_at")
    @Temporal(TemporalType.TIMESTAMP)
    private Date closedAt;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "stocktakeId")
    private Collection<StocktakingDetails> stocktakingDetailsCollection;
    @JoinColumn(name = "employee_id", referencedColumnName = "employee_id")
    @ManyToOne(optional = false)
    private Employees employeeId;

    public Stocktaking() {
    }

    public Stocktaking(String stocktakeId) {
        this.stocktakeId = stocktakeId;
    }

    public Stocktaking(String stocktakeId, Date stocktakeDate, String stocktakeStatus) {
        this.stocktakeId = stocktakeId;
        this.stocktakeDate = stocktakeDate;
        this.stocktakeStatus = stocktakeStatus;
    }

    public String getStocktakeId() {
        return stocktakeId;
    }

    public void setStocktakeId(String stocktakeId) {
        this.stocktakeId = stocktakeId;
    }

    public Date getStocktakeDate() {
        return stocktakeDate;
    }

    public void setStocktakeDate(Date stocktakeDate) {
        this.stocktakeDate = stocktakeDate;
    }

    public String getStocktakeStatus() {
        return stocktakeStatus;
    }

    public void setStocktakeStatus(String stocktakeStatus) {
        this.stocktakeStatus = stocktakeStatus;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public Date getClosedAt() {
        return closedAt;
    }

    public void setClosedAt(Date closedAt) {
        this.closedAt = closedAt;
    }

    @XmlTransient
    public Collection<StocktakingDetails> getStocktakingDetailsCollection() {
        return stocktakingDetailsCollection;
    }

    public void setStocktakingDetailsCollection(Collection<StocktakingDetails> stocktakingDetailsCollection) {
        this.stocktakingDetailsCollection = stocktakingDetailsCollection;
    }

    public Employees getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Employees employeeId) {
        this.employeeId = employeeId;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (stocktakeId != null ? stocktakeId.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof Stocktaking)) {
            return false;
        }
        Stocktaking other = (Stocktaking) object;
        if ((this.stocktakeId == null && other.stocktakeId != null) || (this.stocktakeId != null && !this.stocktakeId.equals(other.stocktakeId))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "com.TechZoneStore.ebeans.Stocktaking[ stocktakeId=" + stocktakeId + " ]";
    }
    
}
