/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.TechZoneStore.sbeans;

import com.TechZoneStore.ebeans.WarrantyTicket;
import jakarta.ejb.Local;
import java.util.List;

/**
 *
 * @author ASUS
 */
@Local
public interface WarrantyTicketFacadeLocal {

    void create(WarrantyTicket warrantyTicket);

    void edit(WarrantyTicket warrantyTicket);

    void remove(WarrantyTicket warrantyTicket);

    WarrantyTicket find(Object id);

    List<WarrantyTicket> findAll();

    List<WarrantyTicket> findRange(int[] range);

    int count();
    
}
