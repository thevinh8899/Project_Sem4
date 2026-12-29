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
import jakarta.persistence.OneToOne;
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
@Table(name = "Products")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "Products.findAll", query = "SELECT p FROM Products p"),
    @NamedQuery(name = "Products.findByProductId", query = "SELECT p FROM Products p WHERE p.productId = :productId"),
    @NamedQuery(name = "Products.findByProductName", query = "SELECT p FROM Products p WHERE p.productName = :productName"),
    @NamedQuery(name = "Products.findByBrandName", query = "SELECT p FROM Products p WHERE p.brandName = :brandName"),
    @NamedQuery(name = "Products.findByProductDescription", query = "SELECT p FROM Products p WHERE p.productDescription = :productDescription"),
    @NamedQuery(name = "Products.findBySellingPrice", query = "SELECT p FROM Products p WHERE p.sellingPrice = :sellingPrice"),
    @NamedQuery(name = "Products.findByImageUrl", query = "SELECT p FROM Products p WHERE p.imageUrl = :imageUrl"),
    @NamedQuery(name = "Products.findByIsSerialized", query = "SELECT p FROM Products p WHERE p.isSerialized = :isSerialized"),
    @NamedQuery(name = "Products.findByActive", query = "SELECT p FROM Products p WHERE p.active = :active"),
    @NamedQuery(name = "Products.findByApprovalStatus", query = "SELECT p FROM Products p WHERE p.approvalStatus = :approvalStatus"),
    @NamedQuery(name = "Products.findByApprovalAt", query = "SELECT p FROM Products p WHERE p.approvalAt = :approvalAt")})
public class Products implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 15)
    @Column(name = "product_id")
    private String productId;
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 150)
    @Column(name = "product_name")
    private String productName;
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 50)
    @Column(name = "brand_name")
    private String brandName;
    @Size(max = 2147483647)
    @Column(name = "product_description")
    private String productDescription;
    // @Max(value=?)  @Min(value=?)//if you know range of your decimal fields consider using these annotations to enforce field validation
    @Basic(optional = false)
    @NotNull
    @Column(name = "selling_price")
    private BigDecimal sellingPrice;
    @Size(max = 255)
    @Column(name = "image_url")
    private String imageUrl;
    @Basic(optional = false)
    @NotNull
    @Column(name = "is_serialized")
    private boolean isSerialized;
    @Basic(optional = false)
    @NotNull
    @Column(name = "active")
    private boolean active;
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 40)
    @Column(name = "approval_status")
    private String approvalStatus;
    @Column(name = "approval_at")
    @Temporal(TemporalType.TIMESTAMP)
    private Date approvalAt;
    @JoinColumn(name = "category_id", referencedColumnName = "category_id")
    @ManyToOne(optional = false)
    private Categories categoryId;
    @JoinColumn(name = "supplier_id", referencedColumnName = "supplier_id")
    @ManyToOne(optional = false)
    private Suppliers supplierId;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "productId")
    private Collection<ProductIMEI> productIMEICollection;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "productId")
    private Collection<StocktakingDetails> stocktakingDetailsCollection;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "productId")
    private Collection<PriceHistory> priceHistoryCollection;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "products")
    private Collection<CartDetails> cartDetailsCollection;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "productId")
    private Collection<SupplierReturnDetails> supplierReturnDetailsCollection;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "productId")
    private Collection<OrderDetails> orderDetailsCollection;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "productId")
    private Collection<GoodsReceiptDetails> goodsReceiptDetailsCollection;
    @OneToOne(cascade = CascadeType.ALL, mappedBy = "productId")
    private Inventory inventory;

    public Products() {
    }

    public Products(String productId) {
        this.productId = productId;
    }

    public Products(String productId, String productName, String brandName, BigDecimal sellingPrice, boolean isSerialized, boolean active, String approvalStatus) {
        this.productId = productId;
        this.productName = productName;
        this.brandName = brandName;
        this.sellingPrice = sellingPrice;
        this.isSerialized = isSerialized;
        this.active = active;
        this.approvalStatus = approvalStatus;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getBrandName() {
        return brandName;
    }

    public void setBrandName(String brandName) {
        this.brandName = brandName;
    }

    public String getProductDescription() {
        return productDescription;
    }

    public void setProductDescription(String productDescription) {
        this.productDescription = productDescription;
    }

    public BigDecimal getSellingPrice() {
        return sellingPrice;
    }

    public void setSellingPrice(BigDecimal sellingPrice) {
        this.sellingPrice = sellingPrice;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public boolean getIsSerialized() {
        return isSerialized;
    }

    public void setIsSerialized(boolean isSerialized) {
        this.isSerialized = isSerialized;
    }

    public boolean getActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public String getApprovalStatus() {
        return approvalStatus;
    }

    public void setApprovalStatus(String approvalStatus) {
        this.approvalStatus = approvalStatus;
    }

    public Date getApprovalAt() {
        return approvalAt;
    }

    public void setApprovalAt(Date approvalAt) {
        this.approvalAt = approvalAt;
    }

    public Categories getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Categories categoryId) {
        this.categoryId = categoryId;
    }

    public Suppliers getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(Suppliers supplierId) {
        this.supplierId = supplierId;
    }

    @XmlTransient
    public Collection<ProductIMEI> getProductIMEICollection() {
        return productIMEICollection;
    }

    public void setProductIMEICollection(Collection<ProductIMEI> productIMEICollection) {
        this.productIMEICollection = productIMEICollection;
    }

    @XmlTransient
    public Collection<StocktakingDetails> getStocktakingDetailsCollection() {
        return stocktakingDetailsCollection;
    }

    public void setStocktakingDetailsCollection(Collection<StocktakingDetails> stocktakingDetailsCollection) {
        this.stocktakingDetailsCollection = stocktakingDetailsCollection;
    }

    @XmlTransient
    public Collection<PriceHistory> getPriceHistoryCollection() {
        return priceHistoryCollection;
    }

    public void setPriceHistoryCollection(Collection<PriceHistory> priceHistoryCollection) {
        this.priceHistoryCollection = priceHistoryCollection;
    }

    @XmlTransient
    public Collection<CartDetails> getCartDetailsCollection() {
        return cartDetailsCollection;
    }

    public void setCartDetailsCollection(Collection<CartDetails> cartDetailsCollection) {
        this.cartDetailsCollection = cartDetailsCollection;
    }

    @XmlTransient
    public Collection<SupplierReturnDetails> getSupplierReturnDetailsCollection() {
        return supplierReturnDetailsCollection;
    }

    public void setSupplierReturnDetailsCollection(Collection<SupplierReturnDetails> supplierReturnDetailsCollection) {
        this.supplierReturnDetailsCollection = supplierReturnDetailsCollection;
    }

    @XmlTransient
    public Collection<OrderDetails> getOrderDetailsCollection() {
        return orderDetailsCollection;
    }

    public void setOrderDetailsCollection(Collection<OrderDetails> orderDetailsCollection) {
        this.orderDetailsCollection = orderDetailsCollection;
    }

    @XmlTransient
    public Collection<GoodsReceiptDetails> getGoodsReceiptDetailsCollection() {
        return goodsReceiptDetailsCollection;
    }

    public void setGoodsReceiptDetailsCollection(Collection<GoodsReceiptDetails> goodsReceiptDetailsCollection) {
        this.goodsReceiptDetailsCollection = goodsReceiptDetailsCollection;
    }

    public Inventory getInventory() {
        return inventory;
    }

    public void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (productId != null ? productId.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof Products)) {
            return false;
        }
        Products other = (Products) object;
        if ((this.productId == null && other.productId != null) || (this.productId != null && !this.productId.equals(other.productId))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "com.TechZoneStore.ebeans.Products[ productId=" + productId + " ]";
    }
    
}
