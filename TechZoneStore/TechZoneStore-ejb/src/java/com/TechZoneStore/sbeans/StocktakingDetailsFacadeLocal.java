/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.TechZoneStore.sbeans;

import com.TechZoneStore.ebeans.StocktakingDetails;
import jakarta.ejb.Local;
import java.util.List;

/**
 *
 * @author ASUS
 */
@Local
public interface StocktakingDetailsFacadeLocal {

    void create(StocktakingDetails stocktakingDetails);

    void edit(StocktakingDetails stocktakingDetails);

    void remove(StocktakingDetails stocktakingDetails);

    StocktakingDetails find(Object id);

    List<StocktakingDetails> findAll();

    List<StocktakingDetails> findRange(int[] range);

    int count();
    
}
