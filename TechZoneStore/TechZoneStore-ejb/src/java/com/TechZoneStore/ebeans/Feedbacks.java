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
import java.util.Collection;
import java.util.Date;

/**
 *
 * @author ASUS
 */
@Entity
@Table(name = "Feedbacks")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "Feedbacks.findAll", query = "SELECT f FROM Feedbacks f"),
    @NamedQuery(name = "Feedbacks.findByFeedbackId", query = "SELECT f FROM Feedbacks f WHERE f.feedbackId = :feedbackId"),
    @NamedQuery(name = "Feedbacks.findByFeedbackDescription", query = "SELECT f FROM Feedbacks f WHERE f.feedbackDescription = :feedbackDescription"),
    @NamedQuery(name = "Feedbacks.findByRated", query = "SELECT f FROM Feedbacks f WHERE f.rated = :rated"),
    @NamedQuery(name = "Feedbacks.findByAllowed", query = "SELECT f FROM Feedbacks f WHERE f.allowed = :allowed"),
    @NamedQuery(name = "Feedbacks.findByCreatedAt", query = "SELECT f FROM Feedbacks f WHERE f.createdAt = :createdAt")})
public class Feedbacks implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 15)
    @Column(name = "feedback_id")
    private String feedbackId;
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 500)
    @Column(name = "feedback_description")
    private String feedbackDescription;
    @Basic(optional = false)
    @NotNull
    @Column(name = "rated")
    private int rated;
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 40)
    @Column(name = "allowed")
    private String allowed;
    @Basic(optional = false)
    @NotNull
    @Column(name = "created_at")
    @Temporal(TemporalType.TIMESTAMP)
    private Date createdAt;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "feedbackId")
    private Collection<FeedbackResponses> feedbackResponsesCollection;
    @JoinColumn(name = "customer_id", referencedColumnName = "customer_id")
    @ManyToOne(optional = false)
    private Customers customerId;
    @JoinColumn(name = "order_detail_id", referencedColumnName = "order_detail_id")
    @OneToOne(optional = false)
    private OrderDetails orderDetailId;

    public Feedbacks() {
    }

    public Feedbacks(String feedbackId) {
        this.feedbackId = feedbackId;
    }

    public Feedbacks(String feedbackId, String feedbackDescription, int rated, String allowed, Date createdAt) {
        this.feedbackId = feedbackId;
        this.feedbackDescription = feedbackDescription;
        this.rated = rated;
        this.allowed = allowed;
        this.createdAt = createdAt;
    }

    public String getFeedbackId() {
        return feedbackId;
    }

    public void setFeedbackId(String feedbackId) {
        this.feedbackId = feedbackId;
    }

    public String getFeedbackDescription() {
        return feedbackDescription;
    }

    public void setFeedbackDescription(String feedbackDescription) {
        this.feedbackDescription = feedbackDescription;
    }

    public int getRated() {
        return rated;
    }

    public void setRated(int rated) {
        this.rated = rated;
    }

    public String getAllowed() {
        return allowed;
    }

    public void setAllowed(String allowed) {
        this.allowed = allowed;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    @XmlTransient
    public Collection<FeedbackResponses> getFeedbackResponsesCollection() {
        return feedbackResponsesCollection;
    }

    public void setFeedbackResponsesCollection(Collection<FeedbackResponses> feedbackResponsesCollection) {
        this.feedbackResponsesCollection = feedbackResponsesCollection;
    }

    public Customers getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Customers customerId) {
        this.customerId = customerId;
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
        hash += (feedbackId != null ? feedbackId.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof Feedbacks)) {
            return false;
        }
        Feedbacks other = (Feedbacks) object;
        if ((this.feedbackId == null && other.feedbackId != null) || (this.feedbackId != null && !this.feedbackId.equals(other.feedbackId))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "com.TechZoneStore.ebeans.Feedbacks[ feedbackId=" + feedbackId + " ]";
    }
    
}
