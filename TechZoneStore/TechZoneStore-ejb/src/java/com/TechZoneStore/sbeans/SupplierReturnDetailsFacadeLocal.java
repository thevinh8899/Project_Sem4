/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.TechZoneStore.sbeans;

import com.TechZoneStore.ebeans.SupplierReturnDetails;
import jakarta.ejb.Local;
import java.util.List;

/**
 *
 * @author ASUS
 */
@Local
public interface SupplierReturnDetailsFacadeLocal {

    void create(SupplierReturnDetails supplierReturnDetails);

    void edit(SupplierReturnDetails supplierReturnDetails);

    void remove(SupplierReturnDetails supplierReturnDetails);

    SupplierReturnDetails find(Object id);

    List<SupplierReturnDetails> findAll();

    List<SupplierReturnDetails> findRange(int[] range);

    int count();
    
}
