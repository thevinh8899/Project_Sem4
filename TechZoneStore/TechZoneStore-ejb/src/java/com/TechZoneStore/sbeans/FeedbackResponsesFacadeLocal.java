/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.TechZoneStore.sbeans;

import com.TechZoneStore.ebeans.FeedbackResponses;
import jakarta.ejb.Local;
import java.util.List;

/**
 *
 * @author ASUS
 */
@Local
public interface FeedbackResponsesFacadeLocal {

    void create(FeedbackResponses feedbackResponses);

    void edit(FeedbackResponses feedbackResponses);

    void remove(FeedbackResponses feedbackResponses);

    FeedbackResponses find(Object id);

    List<FeedbackResponses> findAll();

    List<FeedbackResponses> findRange(int[] range);

    int count();
    
}
