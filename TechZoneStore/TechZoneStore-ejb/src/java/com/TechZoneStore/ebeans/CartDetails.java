/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.TechZoneStore.ebeans;

import jakarta.persistence.Basic;
import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.NamedQueries;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.xml.bind.annotation.XmlRootElement;
import java.io.Serializable;

/**
 *
 * @author ASUS
 */
@Entity
@Table(name = "Cart_Details")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "CartDetails.findAll", query = "SELECT c FROM CartDetails c"),
    @NamedQuery(name = "CartDetails.findByCartId", query = "SELECT c FROM CartDetails c WHERE c.cartDetailsPK.cartId = :cartId"),
    @NamedQuery(name = "CartDetails.findByProductId", query = "SELECT c FROM CartDetails c WHERE c.cartDetailsPK.productId = :productId"),
    @NamedQuery(name = "CartDetails.findByQuantity", query = "SELECT c FROM CartDetails c WHERE c.quantity = :quantity")})
public class CartDetails implements Serializable {

    private static final long serialVersionUID = 1L;
    @EmbeddedId
    protected CartDetailsPK cartDetailsPK;
    @Basic(optional = false)
    @NotNull
    @Column(name = "quantity")
    private int quantity;
    @JoinColumn(name = "cart_id", referencedColumnName = "cart_id", insertable = false, updatable = false)
    @ManyToOne(optional = false)
    private Cart cart;
    @JoinColumn(name = "product_id", referencedColumnName = "product_id", insertable = false, updatable = false)
    @ManyToOne(optional = false)
    private Products products;

    public CartDetails() {
    }

    public CartDetails(CartDetailsPK cartDetailsPK) {
        this.cartDetailsPK = cartDetailsPK;
    }

    public CartDetails(CartDetailsPK cartDetailsPK, int quantity) {
        this.cartDetailsPK = cartDetailsPK;
        this.quantity = quantity;
    }

    public CartDetails(String cartId, String productId) {
        this.cartDetailsPK = new CartDetailsPK(cartId, productId);
    }

    public CartDetailsPK getCartDetailsPK() {
        return cartDetailsPK;
    }

    public void setCartDetailsPK(CartDetailsPK cartDetailsPK) {
        this.cartDetailsPK = cartDetailsPK;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public Cart getCart() {
        return cart;
    }

    public void setCart(Cart cart) {
        this.cart = cart;
    }

    public Products getProducts() {
        return products;
    }

    public void setProducts(Products products) {
        this.products = products;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (cartDetailsPK != null ? cartDetailsPK.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof CartDetails)) {
            return false;
        }
        CartDetails other = (CartDetails) object;
        if ((this.cartDetailsPK == null && other.cartDetailsPK != null) || (this.cartDetailsPK != null && !this.cartDetailsPK.equals(other.cartDetailsPK))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "com.TechZoneStore.ebeans.CartDetails[ cartDetailsPK=" + cartDetailsPK + " ]";
    }
    
}
