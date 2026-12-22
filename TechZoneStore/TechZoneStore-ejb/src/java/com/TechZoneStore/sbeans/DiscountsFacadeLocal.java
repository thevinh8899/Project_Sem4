/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.TechZoneStore.sbeans;

import com.TechZoneStore.ebeans.Discounts;
import jakarta.ejb.Local;
import java.util.List;

/**
 *
 * @author ASUS
 */
@Local
public interface DiscountsFacadeLocal {

    void create(Discounts discounts);

    void edit(Discounts discounts);

    void remove(Discounts discounts);

    Discounts find(Object id);

    List<Discounts> findAll();

    List<Discounts> findRange(int[] range);

    int count();
    
}
