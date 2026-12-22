/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.TechZoneStore.sbeans;

import com.TechZoneStore.ebeans.FeedbackResponses;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

/**
 *
 * @author ASUS
 */
@Stateless
public class FeedbackResponsesFacade extends AbstractFacade<FeedbackResponses> implements FeedbackResponsesFacadeLocal {

    @PersistenceContext(unitName = "TechZoneStore-ejbPU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public FeedbackResponsesFacade() {
        super(FeedbackResponses.class);
    }
    
}
