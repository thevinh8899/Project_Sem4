/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.TechZoneStore.sbeans;

import com.TechZoneStore.ebeans.Stocktaking;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

/**
 *
 * @author ASUS
 */
@Stateless
public class StocktakingFacade extends AbstractFacade<Stocktaking> implements StocktakingFacadeLocal {

    @PersistenceContext(unitName = "TechZoneStore-ejbPU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public StocktakingFacade() {
        super(Stocktaking.class);
    }
    
}
