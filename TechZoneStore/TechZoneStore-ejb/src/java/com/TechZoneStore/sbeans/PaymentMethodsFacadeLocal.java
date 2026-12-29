/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.TechZoneStore.sbeans;

import com.TechZoneStore.ebeans.PaymentMethods;
import jakarta.ejb.Local;
import java.util.List;

/**
 *
 * @author ASUS
 */
@Local
public interface PaymentMethodsFacadeLocal {

    void create(PaymentMethods paymentMethods);

    void edit(PaymentMethods paymentMethods);

    void remove(PaymentMethods paymentMethods);

    PaymentMethods find(Object id);

    List<PaymentMethods> findAll();

    List<PaymentMethods> findRange(int[] range);

    int count();
    
}
