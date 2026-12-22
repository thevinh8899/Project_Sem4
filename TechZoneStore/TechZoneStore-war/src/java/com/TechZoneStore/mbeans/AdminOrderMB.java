package com.TechZoneStore.mbeans;

import com.TechZoneStore.ebeans.*;
import com.TechZoneStore.sbeans.*;
import jakarta.ejb.EJB;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Named("adminOrderMB")
@ViewScoped
public class AdminOrderMB implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB private OrdersFacadeLocal ordersFacade;
    @EJB private OrderDetailsFacadeLocal orderDetailsFacade;
    @EJB private ProductsFacadeLocal productsFacade;
    @EJB private CustomersFacadeLocal customersFacade;
    @EJB private WarrantyTicketFacadeLocal warrantyTicketFacade;
    @EJB private ProductIMEIFacadeLocal productIMEIFacade;
    @EJB private FeedbacksFacadeLocal feedbacksFacade;
    @EJB private FeedbackResponsesFacadeLocal feedbackResponsesFacade;

    @Inject private AuthMB authMB;

    private String statusFilter = "ALL";
    private String detailOrderId;
    private Orders selectedOrder;

    // Counter order form
    private String counterCustomerId;
    private String counterProductId;
    private int counterQty = 1;
    private String counterAddress = "Mua trực tiếp tại cửa hàng TECHZONE STORE";

    // Warranty handling
    private WarrantyTicket selectedTicket;
    private String ticketStatusUpdate;
    private String ticketResolution;
    private BigDecimal ticketFee = BigDecimal.ZERO;

    // Feedback moderation & reply
    private Feedbacks selectedFeedback;
    private String responseText;

    public List<Orders> getOrders() {
        List<Orders> all = ordersFacade.findAll();
        all.sort(Comparator.comparing(Orders::getOrderDate, Comparator.nullsLast(Comparator.reverseOrder())));
        if (statusFilter == null || "ALL".equalsIgnoreCase(statusFilter)) return all;
        return all.stream()
                .filter(o -> statusFilter.equalsIgnoreCase(o.getOrderStatus()))
                .collect(Collectors.toList());
    }

    public List<Products> getAllProducts() { return productsFacade.findAll(); }
    public List<Customers> getAllCustomers() { return customersFacade.findAll(); }
    public List<WarrantyTicket> getAllTickets() { return warrantyTicketFacade.findAll(); }
    public List<Feedbacks> getAllFeedbacks() { return feedbacksFacade.findAll(); }

    public void loadOrderDetail() {
        if (detailOrderId != null && !detailOrderId.isBlank()) {
            this.selectedOrder = ordersFacade.find(detailOrderId);
        }
    }

    public List<OrderDetails> getSelectedOrderDetails() {
        if (selectedOrder == null) return List.of();
        return orderDetailsFacade.findAll().stream()
                .filter(d -> d.getOrderId() != null && selectedOrder.getOrderId().equals(d.getOrderId().getOrderId()))
                .collect(Collectors.toList());
    }

    public void changeOrderStatus(String orderId, String newStatus) {
        Orders o = ordersFacade.find(orderId);
        if (o != null) {
            o.setOrderStatus(newStatus);
            if (authMB.getCurrentAccount() != null && authMB.getCurrentAccount().getEmployeeId() != null && o.getEmployeeId() == null) {
                o.setEmployeeId(authMB.getCurrentAccount().getEmployeeId());
            }
            ordersFacade.edit(o);
            if (selectedOrder != null && orderId.equals(selectedOrder.getOrderId())) {
                this.selectedOrder = o;
            }
            addMsg(FacesMessage.SEVERITY_INFO, "Đã chuyển trạng thái đơn " + orderId + " sang " + newStatus);
        }
    }

    public String createCounterOrder() {
        Customers cus = counterCustomerId != null ? customersFacade.find(counterCustomerId) : null;
        Products prod = counterProductId != null ? productsFacade.find(counterProductId) : null;
        if (cus == null || prod == null || counterQty <= 0) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Vui lòng chọn khách hàng, sản phẩm và số lượng hợp lệ.");
            return null;
        }
        try {
            String suffix = String.valueOf(System.currentTimeMillis() % 1000000L);
            BigDecimal total = prod.getSellingPrice().multiply(BigDecimal.valueOf(counterQty));

            Orders order = new Orders();
            order.setOrderId("OR" + suffix);
            order.setOrderDate(new Date());
            order.setOrderAddress(counterAddress);
            order.setOrderType("COUNTER");
            order.setOrderStatus("Confirmed");
            order.setSubTotal(total);
            order.setDiscountAmount(BigDecimal.ZERO);
            order.setTotalAmount(total);
            order.setCustomerId(cus);
            order.setEmployeeId(authMB.getCurrentAccount() != null ? authMB.getCurrentAccount().getEmployeeId() : null);
            ordersFacade.create(order);

            OrderDetails od = new OrderDetails();
            od.setOrderDetailId("OD" + suffix);
            od.setOrderId(order);
            od.setProductId(prod);
            od.setQuantity(counterQty);
            od.setPrice(prod.getSellingPrice());
            orderDetailsFacade.create(od);

            addMsg(FacesMessage.SEVERITY_INFO, "Đã tạo đơn tại quầy " + order.getOrderId() + "!");
            return "/admin/orders.xhtml?faces-redirect=true";
        } catch (Exception e) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Lỗi tạo đơn tại quầy: " + e.getMessage());
            return null;
        }
    }

    public void selectTicket(WarrantyTicket t) {
        this.selectedTicket = t;
        this.ticketStatusUpdate = t.getWarrantyStatus();
        this.ticketResolution = t.getResolution();
        this.ticketFee = t.getWarrantyFee() != null ? t.getWarrantyFee() : BigDecimal.ZERO;
    }

    public void saveTicketUpdate() {
        if (selectedTicket == null) return;
        selectedTicket.setWarrantyStatus(ticketStatusUpdate);
        selectedTicket.setResolution(ticketResolution);
        selectedTicket.setWarrantyFee(ticketFee);
        if (authMB.getCurrentAccount() != null && authMB.getCurrentAccount().getEmployeeId() != null) {
            selectedTicket.setEmployeeId(authMB.getCurrentAccount().getEmployeeId());
        }
        if ("Completed".equalsIgnoreCase(ticketStatusUpdate) || "Rejected".equalsIgnoreCase(ticketStatusUpdate)) {
            selectedTicket.setCompletedDate(new Date());
            if (selectedTicket.getImeiId() != null) {
                ProductIMEI im = selectedTicket.getImeiId();
                im.setImeiStatus("Sold");
                productIMEIFacade.edit(im);
            }
        }
        warrantyTicketFacade.edit(selectedTicket);
        addMsg(FacesMessage.SEVERITY_INFO, "Đã cập nhật phiếu bảo hành " + selectedTicket.getTicketId());
        selectedTicket = null;
    }

    public void selectFeedback(Feedbacks fb) {
        this.selectedFeedback = fb;
        this.responseText = "";
    }

    public void submitFeedbackResponse() {
        if (selectedFeedback == null || responseText == null || responseText.isBlank()) return;
        FeedbackResponses resp = new FeedbackResponses();
        resp.setFeedbackResponseId("FR" + (System.currentTimeMillis() % 1000000L));
        resp.setFeedbackId(selectedFeedback);
        resp.setFeedbackResponseDescription(responseText.trim());
        resp.setRespondedAt(new Date());
        resp.setEmployeeId(authMB.getCurrentAccount() != null ? authMB.getCurrentAccount().getEmployeeId() : null);
        feedbackResponsesFacade.create(resp);
        addMsg(FacesMessage.SEVERITY_INFO, "Đã gửi phản hồi đánh giá khách hàng.");
        selectedFeedback = null;
        responseText = null;
    }

    public void changeFeedbackAllowed(Feedbacks fb, String allowedStatus) {
        fb.setAllowed(allowedStatus);
        feedbacksFacade.edit(fb);
        addMsg(FacesMessage.SEVERITY_INFO, "Đã cập nhật trạng thái kiểm duyệt đánh giá.");
    }

    private void addMsg(FacesMessage.Severity sev, String text) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(sev, text, null));
    }

    public String getStatusFilter() { return statusFilter; }
    public void setStatusFilter(String statusFilter) { this.statusFilter = statusFilter; }
    public String getDetailOrderId() { return detailOrderId; }
    public void setDetailOrderId(String detailOrderId) { this.detailOrderId = detailOrderId; }
    public Orders getSelectedOrder() { return selectedOrder; }
    public String getCounterCustomerId() { return counterCustomerId; }
    public void setCounterCustomerId(String counterCustomerId) { this.counterCustomerId = counterCustomerId; }
    public String getCounterProductId() { return counterProductId; }
    public void setCounterProductId(String counterProductId) { this.counterProductId = counterProductId; }
    public int getCounterQty() { return counterQty; }
    public void setCounterQty(int counterQty) { this.counterQty = counterQty; }
    public String getCounterAddress() { return counterAddress; }
    public void setCounterAddress(String counterAddress) { this.counterAddress = counterAddress; }
    public WarrantyTicket getSelectedTicket() { return selectedTicket; }
    public String getTicketStatusUpdate() { return ticketStatusUpdate; }
    public void setTicketStatusUpdate(String ticketStatusUpdate) { this.ticketStatusUpdate = ticketStatusUpdate; }
    public String getTicketResolution() { return ticketResolution; }
    public void setTicketResolution(String ticketResolution) { this.ticketResolution = ticketResolution; }
    public BigDecimal getTicketFee() { return ticketFee; }
    public void setTicketFee(BigDecimal ticketFee) { this.ticketFee = ticketFee; }
    public Feedbacks getSelectedFeedback() { return selectedFeedback; }
    public String getResponseText() { return responseText; }
    public void setResponseText(String responseText) { this.responseText = responseText; }
}
