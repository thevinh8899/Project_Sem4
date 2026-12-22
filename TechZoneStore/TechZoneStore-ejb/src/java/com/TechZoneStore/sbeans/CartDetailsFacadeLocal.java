/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.TechZoneStore.sbeans;

import com.TechZoneStore.ebeans.CartDetails;
import jakarta.ejb.Local;
import java.util.List;

/**
 *
 * @author ASUS
 */
@Local
public interface CartDetailsFacadeLocal {

    void create(CartDetails cartDetails);

    void edit(CartDetails cartDetails);

    void remove(CartDetails cartDetails);

    CartDetails find(Object id);

    List<CartDetails> findAll();

    List<CartDetails> findRange(int[] range);

    int count();
    
}
