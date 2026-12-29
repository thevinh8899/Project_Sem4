/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.TechZoneStore.sbeans;

import com.TechZoneStore.ebeans.Stocktaking;
import jakarta.ejb.Local;
import java.util.List;

/**
 *
 * @author ASUS
 */
@Local
public interface StocktakingFacadeLocal {

    void create(Stocktaking stocktaking);

    void edit(Stocktaking stocktaking);

    void remove(Stocktaking stocktaking);

    Stocktaking find(Object id);

    List<Stocktaking> findAll();

    List<Stocktaking> findRange(int[] range);

    int count();
    
}
