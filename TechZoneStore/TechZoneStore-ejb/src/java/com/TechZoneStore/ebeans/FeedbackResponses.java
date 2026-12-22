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
import java.util.Date;

/**
 *
 * @author ASUS
 */
@Entity
@Table(name = "Feedback_Responses")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "FeedbackResponses.findAll", query = "SELECT f FROM FeedbackResponses f"),
    @NamedQuery(name = "FeedbackResponses.findByFeedbackResponseId", query = "SELECT f FROM FeedbackResponses f WHERE f.feedbackResponseId = :feedbackResponseId"),
    @NamedQuery(name = "FeedbackResponses.findByFeedbackResponseDescription", query = "SELECT f FROM FeedbackResponses f WHERE f.feedbackResponseDescription = :feedbackResponseDescription"),
    @NamedQuery(name = "FeedbackResponses.findByRespondedAt", query = "SELECT f FROM FeedbackResponses f WHERE f.respondedAt = :respondedAt")})
public class FeedbackResponses implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 15)
    @Column(name = "feedback_response_id")
    private String feedbackResponseId;
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 500)
    @Column(name = "feedback_response_description")
    private String feedbackResponseDescription;
    @Basic(optional = false)
    @NotNull
    @Column(name = "responded_at")
    @Temporal(TemporalType.TIMESTAMP)
    private Date respondedAt;
    @JoinColumn(name = "employee_id", referencedColumnName = "employee_id")
    @ManyToOne
    private Employees employeeId;
    @JoinColumn(name = "feedback_id", referencedColumnName = "feedback_id")
    @ManyToOne(optional = false)
    private Feedbacks feedbackId;

    public FeedbackResponses() {
    }

    public FeedbackResponses(String feedbackResponseId) {
        this.feedbackResponseId = feedbackResponseId;
    }

    public FeedbackResponses(String feedbackResponseId, String feedbackResponseDescription, Date respondedAt) {
        this.feedbackResponseId = feedbackResponseId;
        this.feedbackResponseDescription = feedbackResponseDescription;
        this.respondedAt = respondedAt;
    }

    public String getFeedbackResponseId() {
        return feedbackResponseId;
    }

    public void setFeedbackResponseId(String feedbackResponseId) {
        this.feedbackResponseId = feedbackResponseId;
    }

    public String getFeedbackResponseDescription() {
        return feedbackResponseDescription;
    }

    public void setFeedbackResponseDescription(String feedbackResponseDescription) {
        this.feedbackResponseDescription = feedbackResponseDescription;
    }

    public Date getRespondedAt() {
        return respondedAt;
    }

    public void setRespondedAt(Date respondedAt) {
        this.respondedAt = respondedAt;
    }

    public Employees getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Employees employeeId) {
        this.employeeId = employeeId;
    }

    public Feedbacks getFeedbackId() {
        return feedbackId;
    }

    public void setFeedbackId(Feedbacks feedbackId) {
        this.feedbackId = feedbackId;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (feedbackResponseId != null ? feedbackResponseId.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof FeedbackResponses)) {
            return false;
        }
        FeedbackResponses other = (FeedbackResponses) object;
        if ((this.feedbackResponseId == null && other.feedbackResponseId != null) || (this.feedbackResponseId != null && !this.feedbackResponseId.equals(other.feedbackResponseId))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "com.TechZoneStore.ebeans.FeedbackResponses[ feedbackResponseId=" + feedbackResponseId + " ]";
    }
    
}
