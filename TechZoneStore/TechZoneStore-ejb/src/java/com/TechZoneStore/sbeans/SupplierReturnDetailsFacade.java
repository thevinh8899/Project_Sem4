/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.TechZoneStore.sbeans;

import com.TechZoneStore.ebeans.SupplierReturnDetails;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

/**
 *
 * @author ASUS
 */
@Stateless
public class SupplierReturnDetailsFacade extends AbstractFacade<SupplierReturnDetails> implements SupplierReturnDetailsFacadeLocal {

    @PersistenceContext(unitName = "TechZoneStore-ejbPU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public SupplierReturnDetailsFacade() {
        super(SupplierReturnDetails.class);
    }
    
}
