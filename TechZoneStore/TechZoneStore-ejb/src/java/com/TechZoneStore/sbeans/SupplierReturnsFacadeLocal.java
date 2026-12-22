/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.TechZoneStore.sbeans;

import com.TechZoneStore.ebeans.SupplierReturns;
import jakarta.ejb.Local;
import java.util.List;

/**
 *
 * @author ASUS
 */
@Local
public interface SupplierReturnsFacadeLocal {

    void create(SupplierReturns supplierReturns);

    void edit(SupplierReturns supplierReturns);

    void remove(SupplierReturns supplierReturns);

    SupplierReturns find(Object id);

    List<SupplierReturns> findAll();

    List<SupplierReturns> findRange(int[] range);

    int count();
    
}
