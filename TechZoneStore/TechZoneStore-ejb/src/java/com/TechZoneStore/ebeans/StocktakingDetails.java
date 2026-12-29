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
@Table(name = "Stocktaking_Details")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "StocktakingDetails.findAll", query = "SELECT s FROM StocktakingDetails s"),
    @NamedQuery(name = "StocktakingDetails.findByStocktakeDetailId", query = "SELECT s FROM StocktakingDetails s WHERE s.stocktakeDetailId = :stocktakeDetailId"),
    @NamedQuery(name = "StocktakingDetails.findByBookQuantity", query = "SELECT s FROM StocktakingDetails s WHERE s.bookQuantity = :bookQuantity"),
    @NamedQuery(name = "StocktakingDetails.findByActualQuantity", query = "SELECT s FROM StocktakingDetails s WHERE s.actualQuantity = :actualQuantity"),
    @NamedQuery(name = "StocktakingDetails.findByReason", query = "SELECT s FROM StocktakingDetails s WHERE s.reason = :reason")})
public class StocktakingDetails implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 20)
    @Column(name = "stocktake_detail_id")
    private String stocktakeDetailId;
    @Basic(optional = false)
    @NotNull
    @Column(name = "book_quantity")
    private int bookQuantity;
    @Basic(optional = false)
    @NotNull
    @Column(name = "actual_quantity")
    private int actualQuantity;
    @Size(max = 255)
    @Column(name = "reason")
    private String reason;
    @JoinColumn(name = "product_id", referencedColumnName = "product_id")
    @ManyToOne(optional = false)
    private Products productId;
    @JoinColumn(name = "stocktake_id", referencedColumnName = "stocktake_id")
    @ManyToOne(optional = false)
    private Stocktaking stocktakeId;

    public StocktakingDetails() {
    }

    public StocktakingDetails(String stocktakeDetailId) {
        this.stocktakeDetailId = stocktakeDetailId;
    }

    public StocktakingDetails(String stocktakeDetailId, int bookQuantity, int actualQuantity) {
        this.stocktakeDetailId = stocktakeDetailId;
        this.bookQuantity = bookQuantity;
        this.actualQuantity = actualQuantity;
    }

    public String getStocktakeDetailId() {
        return stocktakeDetailId;
    }

    public void setStocktakeDetailId(String stocktakeDetailId) {
        this.stocktakeDetailId = stocktakeDetailId;
    }

    public int getBookQuantity() {
        return bookQuantity;
    }

    public void setBookQuantity(int bookQuantity) {
        this.bookQuantity = bookQuantity;
    }

    public int getActualQuantity() {
        return actualQuantity;
    }

    public void setActualQuantity(int actualQuantity) {
        this.actualQuantity = actualQuantity;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public Products getProductId() {
        return productId;
    }

    public void setProductId(Products productId) {
        this.productId = productId;
    }

    public Stocktaking getStocktakeId() {
        return stocktakeId;
    }

    public void setStocktakeId(Stocktaking stocktakeId) {
        this.stocktakeId = stocktakeId;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (stocktakeDetailId != null ? stocktakeDetailId.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof StocktakingDetails)) {
            return false;
        }
        StocktakingDetails other = (StocktakingDetails) object;
        if ((this.stocktakeDetailId == null && other.stocktakeDetailId != null) || (this.stocktakeDetailId != null && !this.stocktakeDetailId.equals(other.stocktakeDetailId))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "com.TechZoneStore.ebeans.StocktakingDetails[ stocktakeDetailId=" + stocktakeDetailId + " ]";
    }
    
}
