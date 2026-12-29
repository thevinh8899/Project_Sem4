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
import jakarta.persistence.NamedQueries;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.OneToOne;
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
@Table(name = "Payment_Details")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "PaymentDetails.findAll", query = "SELECT p FROM PaymentDetails p"),
    @NamedQuery(name = "PaymentDetails.findByPaymentDetailId", query = "SELECT p FROM PaymentDetails p WHERE p.paymentDetailId = :paymentDetailId"),
    @NamedQuery(name = "PaymentDetails.findByCardholderName", query = "SELECT p FROM PaymentDetails p WHERE p.cardholderName = :cardholderName"),
    @NamedQuery(name = "PaymentDetails.findByCardLastFour", query = "SELECT p FROM PaymentDetails p WHERE p.cardLastFour = :cardLastFour"),
    @NamedQuery(name = "PaymentDetails.findByCardBrand", query = "SELECT p FROM PaymentDetails p WHERE p.cardBrand = :cardBrand"),
    @NamedQuery(name = "PaymentDetails.findByCardType", query = "SELECT p FROM PaymentDetails p WHERE p.cardType = :cardType"),
    @NamedQuery(name = "PaymentDetails.findByPaymentToken", query = "SELECT p FROM PaymentDetails p WHERE p.paymentToken = :paymentToken"),
    @NamedQuery(name = "PaymentDetails.findByBankName", query = "SELECT p FROM PaymentDetails p WHERE p.bankName = :bankName")})
public class PaymentDetails implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 15)
    @Column(name = "payment_detail_id")
    private String paymentDetailId;
    @Size(max = 100)
    @Column(name = "cardholder_name")
    private String cardholderName;
    @Size(max = 4)
    @Column(name = "card_last_four")
    private String cardLastFour;
    @Size(max = 30)
    @Column(name = "card_brand")
    private String cardBrand;
    @Size(max = 30)
    @Column(name = "card_type")
    private String cardType;
    @Size(max = 255)
    @Column(name = "payment_token")
    private String paymentToken;
    @Size(max = 100)
    @Column(name = "bank_name")
    private String bankName;
    @JoinColumn(name = "payment_id", referencedColumnName = "payment_id")
    @OneToOne(optional = false)
    private Payments paymentId;

    public PaymentDetails() {
    }

    public PaymentDetails(String paymentDetailId) {
        this.paymentDetailId = paymentDetailId;
    }

    public String getPaymentDetailId() {
        return paymentDetailId;
    }

    public void setPaymentDetailId(String paymentDetailId) {
        this.paymentDetailId = paymentDetailId;
    }

    public String getCardholderName() {
        return cardholderName;
    }

    public void setCardholderName(String cardholderName) {
        this.cardholderName = cardholderName;
    }

    public String getCardLastFour() {
        return cardLastFour;
    }

    public void setCardLastFour(String cardLastFour) {
        this.cardLastFour = cardLastFour;
    }

    public String getCardBrand() {
        return cardBrand;
    }

    public void setCardBrand(String cardBrand) {
        this.cardBrand = cardBrand;
    }

    public String getCardType() {
        return cardType;
    }

    public void setCardType(String cardType) {
        this.cardType = cardType;
    }

    public String getPaymentToken() {
        return paymentToken;
    }

    public void setPaymentToken(String paymentToken) {
        this.paymentToken = paymentToken;
    }

    public String getBankName() {
        return bankName;
    }

    public void setBankName(String bankName) {
        this.bankName = bankName;
    }

    public Payments getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(Payments paymentId) {
        this.paymentId = paymentId;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (paymentDetailId != null ? paymentDetailId.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof PaymentDetails)) {
            return false;
        }
        PaymentDetails other = (PaymentDetails) object;
        if ((this.paymentDetailId == null && other.paymentDetailId != null) || (this.paymentDetailId != null && !this.paymentDetailId.equals(other.paymentDetailId))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "com.TechZoneStore.ebeans.PaymentDetails[ paymentDetailId=" + paymentDetailId + " ]";
    }
    
}
