package com.TechZoneStore.mbeans;

import com.TechZoneStore.ebeans.Customers;
import com.TechZoneStore.ebeans.Feedbacks;
import com.TechZoneStore.ebeans.OrderDetails;
import com.TechZoneStore.sbeans.FeedbacksFacadeLocal;
import com.TechZoneStore.sbeans.OrderDetailsFacadeLocal;
import jakarta.ejb.EJB;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.io.Serializable;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Named("feedbackMB")
@ViewScoped
public class FeedbackMB implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB private FeedbacksFacadeLocal feedbacksFacade;
    @EJB private OrderDetailsFacadeLocal orderDetailsFacade;

    @Inject private AuthMB authMB;

    private String selectedOrderDetailId;
    private int rated = 5;
    private String feedbackDescription;

    public List<OrderDetails> getCompletedOrderDetails() {
        if (!authMB.isLoggedIn() || authMB.getCurrentAccount().getCustomerId() == null) {
            return Collections.emptyList();
        }
        String cid = authMB.getCurrentAccount().getCustomerId().getCustomerId();
        return orderDetailsFacade.findAll().stream()
                .filter(od -> od.getOrderId() != null
                        && od.getOrderId().getCustomerId() != null
                        && cid.equals(od.getOrderId().getCustomerId().getCustomerId())
                        && "Completed".equalsIgnoreCase(od.getOrderId().getOrderStatus()))
                .collect(Collectors.toList());
    }

    public void submitFeedback() {
        if (!authMB.isLoggedIn() || authMB.getCurrentAccount().getCustomerId() == null) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Vui lòng đăng nhập tài khoản khách hàng để gửi đánh giá.");
            return;
        }
        if (selectedOrderDetailId == null || selectedOrderDetailId.isBlank()) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Vui lòng chọn sản phẩm trong đơn hàng đã hoàn thành.");
            return;
        }
        if (feedbackDescription == null || feedbackDescription.isBlank()) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Vui lòng nhập nội dung nhận xét.");
            return;
        }
        OrderDetails od = orderDetailsFacade.find(selectedOrderDetailId);
        if (od == null) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Chi tiết đơn hàng không tồn tại.");
            return;
        }

        Customers cus = authMB.getCurrentAccount().getCustomerId();
        Feedbacks fb = new Feedbacks();
        fb.setFeedbackId("FB" + (System.currentTimeMillis() % 1000000L));
        fb.setCustomerId(cus);
        fb.setOrderDetailId(od);
        fb.setRated(Math.max(1, Math.min(5, rated)));
        fb.setFeedbackDescription(feedbackDescription.trim());
        fb.setAllowed("Approved");
        fb.setCreatedAt(new Date());
        feedbacksFacade.create(fb);

        this.feedbackDescription = null;
        this.rated = 5;
        addMsg(FacesMessage.SEVERITY_INFO, "Cảm ơn bạn đã gửi đánh giá " + fb.getRated() + " sao!");
    }

    private void addMsg(FacesMessage.Severity sev, String text) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(sev, text, null));
    }

    public String getSelectedOrderDetailId() { return selectedOrderDetailId; }
    public void setSelectedOrderDetailId(String selectedOrderDetailId) { this.selectedOrderDetailId = selectedOrderDetailId; }
    public int getRated() { return rated; }
    public void setRated(int rated) { this.rated = rated; }
    public String getFeedbackDescription() { return feedbackDescription; }
    public void setFeedbackDescription(String feedbackDescription) { this.feedbackDescription = feedbackDescription; }
}
