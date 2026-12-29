/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.TechZoneStore.sbeans;

import com.TechZoneStore.ebeans.GoodsReceiptDetails;
import jakarta.ejb.Local;
import java.util.List;

/**
 *
 * @author ASUS
 */
@Local
public interface GoodsReceiptDetailsFacadeLocal {

    void create(GoodsReceiptDetails goodsReceiptDetails);

    void edit(GoodsReceiptDetails goodsReceiptDetails);

    void remove(GoodsReceiptDetails goodsReceiptDetails);

    GoodsReceiptDetails find(Object id);

    List<GoodsReceiptDetails> findAll();

    List<GoodsReceiptDetails> findRange(int[] range);

    int count();
    
}
