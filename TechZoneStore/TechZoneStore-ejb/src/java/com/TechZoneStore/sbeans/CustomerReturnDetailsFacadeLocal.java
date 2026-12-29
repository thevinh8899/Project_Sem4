/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.TechZoneStore.sbeans;

import com.TechZoneStore.ebeans.CustomerReturnDetails;
import jakarta.ejb.Local;
import java.util.List;

/**
 *
 * @author ASUS
 */
@Local
public interface CustomerReturnDetailsFacadeLocal {

    void create(CustomerReturnDetails customerReturnDetails);

    void edit(CustomerReturnDetails customerReturnDetails);

    void remove(CustomerReturnDetails customerReturnDetails);

    CustomerReturnDetails find(Object id);

    List<CustomerReturnDetails> findAll();

    List<CustomerReturnDetails> findRange(int[] range);

    int count();
    
}
