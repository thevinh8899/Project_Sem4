/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.TechZoneStore.sbeans;

import com.TechZoneStore.ebeans.PaymentDetails;
import jakarta.ejb.Local;
import java.util.List;

/**
 *
 * @author ASUS
 */
@Local
public interface PaymentDetailsFacadeLocal {

    void create(PaymentDetails paymentDetails);

    void edit(PaymentDetails paymentDetails);

    void remove(PaymentDetails paymentDetails);

    PaymentDetails find(Object id);

    List<PaymentDetails> findAll();

    List<PaymentDetails> findRange(int[] range);

    int count();
    
}
