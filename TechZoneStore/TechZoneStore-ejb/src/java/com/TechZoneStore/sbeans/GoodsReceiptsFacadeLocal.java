/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.TechZoneStore.sbeans;

import com.TechZoneStore.ebeans.GoodsReceipts;
import jakarta.ejb.Local;
import java.util.List;

/**
 *
 * @author ASUS
 */
@Local
public interface GoodsReceiptsFacadeLocal {

    void create(GoodsReceipts goodsReceipts);

    void edit(GoodsReceipts goodsReceipts);

    void remove(GoodsReceipts goodsReceipts);

    GoodsReceipts find(Object id);

    List<GoodsReceipts> findAll();

    List<GoodsReceipts> findRange(int[] range);

    int count();
    
}
