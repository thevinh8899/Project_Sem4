/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.TechZoneStore.sbeans;

import com.TechZoneStore.ebeans.PriceHistory;
import jakarta.ejb.Local;
import java.util.List;

/**
 *
 * @author ASUS
 */
@Local
public interface PriceHistoryFacadeLocal {

    void create(PriceHistory priceHistory);

    void edit(PriceHistory priceHistory);

    void remove(PriceHistory priceHistory);

    PriceHistory find(Object id);

    List<PriceHistory> findAll();

    List<PriceHistory> findRange(int[] range);

    int count();
    
}
