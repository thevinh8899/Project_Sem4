/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.TechZoneStore.sbeans;

import com.TechZoneStore.ebeans.CustomerReturns;
import jakarta.ejb.Local;
import java.util.List;

/**
 *
 * @author ASUS
 */
@Local
public interface CustomerReturnsFacadeLocal {

    void create(CustomerReturns customerReturns);

    void edit(CustomerReturns customerReturns);

    void remove(CustomerReturns customerReturns);

    CustomerReturns find(Object id);

    List<CustomerReturns> findAll();

    List<CustomerReturns> findRange(int[] range);

    int count();
    
}
