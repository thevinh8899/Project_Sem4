/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.TechZoneStore.sbeans;

import com.TechZoneStore.ebeans.ProductIMEI;
import jakarta.ejb.Local;
import java.util.List;

/**
 *
 * @author ASUS
 */
@Local
public interface ProductIMEIFacadeLocal {

    void create(ProductIMEI productIMEI);

    void edit(ProductIMEI productIMEI);

    void remove(ProductIMEI productIMEI);

    ProductIMEI find(Object id);

    List<ProductIMEI> findAll();

    List<ProductIMEI> findRange(int[] range);

    int count();
    
}
