package com.TechZoneStore.mbeans;

import com.TechZoneStore.ebeans.*;
import com.TechZoneStore.sbeans.*;
import jakarta.ejb.EJB;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Named("cartMB")
@SessionScoped
public class CartMB implements Serializable {

    private static final long serialVersionUID = 1L;

    public static class CartLine implements Serializable {
        private static final long serialVersionUID = 1L;
        private Products product;
        private int quantity;

        public CartLine(Products product, int quantity) {
            this.product = product;
            this.quantity = quantity;
        }
        public Products getProduct() { return product; }
        public void setProduct(Products product) { this.product = product; }
        public int getQuantity() { return quantity; }
        public void setQuantity(int quantity) { this.quantity = quantity; }
        public BigDecimal getLineTotal() {
            BigDecimal price = product != null && product.getSellingPrice() != null ? product.getSellingPrice() : BigDecimal.ZERO;
            return price.multiply(BigDecimal.valueOf(quantity));
        }
    }

    @EJB private ProductsFacadeLocal productsFacade;
    @EJB private DiscountsFacadeLocal discountsFacade;
    @EJB private OrdersFacadeLocal ordersFacade;
    @EJB private OrderDetailsFacadeLocal orderDetailsFacade;
    @EJB private PaymentsFacadeLocal paymentsFacade;
    @EJB private PaymentMethodsFacadeLocal paymentMethodsFacade;
    @EJB private PaymentDetailsFacadeLocal paymentDetailsFacade;

    @Inject private AuthMB authMB;

    private final Map<String, CartLine> items = new LinkedHashMap<>();
    private String discountCodeInput;
    private Discounts appliedDiscount;

    // Checkout form
    private String orderAddress;
    private String selectedPaymentMethodId;
    private String cardholderName;
    private String cardNumberDemo;
    private String bankName;
    private Orders lastOrder;

    public List<PaymentMethods> getActivePaymentMethods() {
        List<PaymentMethods> list = new ArrayList<>();
        for (PaymentMethods pm : paymentMethodsFacade.findAll()) {
            if (pm.getIsActive()) list.add(pm);
        }
        return list;
    }

    public String addToCart(String productId, int qty) {
        Products p = productsFacade.find(productId);
        if (p == null || !p.getActive()) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Sản phẩm không tồn tại hoặc đã ngừng bán.");
            return null;
        }
        int safeQty = Math.max(1, qty);
        CartLine existing = items.get(productId);
        int nextQty = (existing != null ? existing.getQuantity() : 0) + safeQty;
        items.put(productId, new CartLine(p, nextQty));
        addMsg(FacesMessage.SEVERITY_INFO, "Đã thêm " + p.getProductName() + " vào giỏ hàng.");
        return null;
    }

    public String buyNow(String productId) {
        addToCart(productId, 1);
        return "/cart.xhtml?faces-redirect=true";
    }

    public void increaseQty(String productId) {
        CartLine line = items.get(productId);
        if (line != null) line.setQuantity(line.getQuantity() + 1);
    }

    public void decreaseQty(String productId) {
        CartLine line = items.get(productId);
        if (line != null) {
            if (line.getQuantity() <= 1) items.remove(productId);
            else line.setQuantity(line.getQuantity() - 1);
        }
    }

    public void removeLine(String productId) { items.remove(productId); }

    public void applyDiscount() {
        if (discountCodeInput == null || discountCodeInput.isBlank()) {
            this.appliedDiscount = null;
            addMsg(FacesMessage.SEVERITY_WARN, "Vui lòng nhập mã giảm giá.");
            return;
        }
        Date now = new Date();
        Discounts matched = null;
        for (Discounts d : discountsFacade.findAll()) {
            if (d.getDiscountCode() != null && d.getDiscountCode().equalsIgnoreCase(discountCodeInput.trim())) {
                matched = d;
                break;
            }
        }
        if (matched == null || !matched.getActive() || matched.getUsedCount() >= matched.getUsageLimit()
                || (matched.getStartDate() != null && now.before(matched.getStartDate()))
                || (matched.getEndDate() != null && now.after(matched.getEndDate()))) {
            this.appliedDiscount = null;
            addMsg(FacesMessage.SEVERITY_ERROR, "Mã giảm giá không hợp lệ hoặc đã hết hạn.");
            return;
        }
        if (matched.getMinOrderAmount() != null && getSubtotal().compareTo(matched.getMinOrderAmount()) < 0) {
            this.appliedDiscount = null;
            addMsg(FacesMessage.SEVERITY_ERROR, "Đơn hàng chưa đạt mức tối thiểu để áp dụng mã " + matched.getDiscountCode());
            return;
        }
        this.appliedDiscount = matched;
        addMsg(FacesMessage.SEVERITY_INFO, "Áp dụng mã " + matched.getDiscountCode() + " thành công!");
    }

    public void removeDiscount() {
        this.appliedDiscount = null;
        this.discountCodeInput = null;
    }

    public void prefillAddress() {
        if ((orderAddress == null || orderAddress.isBlank())
                && authMB.isLoggedIn() && authMB.getCurrentAccount().getCustomerId() != null) {
            this.orderAddress = authMB.getCurrentAccount().getCustomerId().getCustomerAddress();
        }
    }

    public String placeOrder() {
        if (items.isEmpty()) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Giỏ hàng đang trống.");
            return null;
        }
        if (!authMB.isLoggedIn() || authMB.getCurrentAccount().getCustomerId() == null) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Vui lòng đăng nhập bằng tài khoản khách hàng để đặt hàng.");
            return "/login.xhtml?faces-redirect=true";
        }
        if (orderAddress == null || orderAddress.isBlank()) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Vui lòng nhập địa chỉ giao hàng.");
            return null;
        }

        try {
            String suffix = String.valueOf(System.currentTimeMillis() % 1000000L);
            BigDecimal sub = getSubtotal();
            BigDecimal disc = getDiscountAmount();
            BigDecimal total = getGrandTotal();

            Orders order = new Orders();
            order.setOrderId("OR" + suffix);
            order.setOrderDate(new Date());
            order.setOrderAddress(orderAddress.trim());
            order.setOrderType("ONLINE");
            order.setOrderStatus("Pending");
            order.setSubTotal(sub);
            order.setDiscountAmount(disc);
            order.setTotalAmount(total);
            order.setCustomerId(authMB.getCurrentAccount().getCustomerId());
            order.setDiscountId(appliedDiscount);
            ordersFacade.create(order);

            int idx = 1;
            for (CartLine line : items.values()) {
                OrderDetails od = new OrderDetails();
                od.setOrderDetailId("OD" + suffix + idx++);
                od.setOrderId(order);
                od.setProductId(line.getProduct());
                od.setQuantity(line.getQuantity());
                od.setPrice(line.getProduct().getSellingPrice());
                orderDetailsFacade.create(od);
            }

            if (appliedDiscount != null) {
                appliedDiscount.setUsedCount(appliedDiscount.getUsedCount() + 1);
                discountsFacade.edit(appliedDiscount);
            }

            PaymentMethods pm = selectedPaymentMethodId != null ? paymentMethodsFacade.find(selectedPaymentMethodId) : null;
            if (pm == null) {
                List<PaymentMethods> allPm = getActivePaymentMethods();
                if (!allPm.isEmpty()) pm = allPm.get(0);
            }
            if (pm != null) {
                Payments pay = new Payments();
                pay.setPaymentId("PM" + suffix);
                pay.setOrderId(order);
                pay.setPaymentMethodId(pm);
                pay.setPaymentAmount(total);
                boolean isCard = cardNumberDemo != null && cardNumberDemo.trim().length() >= 4;
                pay.setPaymentStatus(isCard ? "Paid" : "Unpaid");
                pay.setPaymentDate(new Date());
                pay.setTransactionCode(isCard ? "TX" + suffix : null);
                pay.setPaymentProvider(isCard ? "TechZone Demo Gateway" : "COD");
                paymentsFacade.create(pay);

                if (isCard) {
                    PaymentDetails pd = new PaymentDetails();
                    pd.setPaymentDetailId("PD" + suffix);
                    pd.setPaymentId(pay);
                    pd.setCardholderName(cardholderName != null && !cardholderName.isBlank() ? cardholderName.trim() : authMB.getDisplayName());
                    String digits = cardNumberDemo.replaceAll("\\D", "");
                    pd.setCardLastFour(digits.length() >= 4 ? digits.substring(digits.length() - 4) : "0000");
                    pd.setCardBrand("VISA");
                    pd.setCardType("DEBIT");
                    pd.setBankName(bankName != null ? bankName.trim() : "Demo Bank");
                    paymentDetailsFacade.create(pd);
                }
            }

            this.lastOrder = order;
            items.clear();
            appliedDiscount = null;
            discountCodeInput = null;
            cardNumberDemo = null;
            return "/order-success.xhtml?faces-redirect=true";
        } catch (Exception e) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Lỗi tạo đơn hàng: " + e.getMessage());
            return null;
        }
    }

    public List<CartLine> getCartLines() { return new ArrayList<>(items.values()); }
    public int getTotalItems() { return items.values().stream().mapToInt(CartLine::getQuantity).sum(); }
    public boolean isEmpty() { return items.isEmpty(); }

    public BigDecimal getSubtotal() {
        BigDecimal sum = BigDecimal.ZERO;
        for (CartLine l : items.values()) sum = sum.add(l.getLineTotal());
        return sum;
    }

    public BigDecimal getDiscountAmount() {
        if (appliedDiscount == null) return BigDecimal.ZERO;
        BigDecimal sub = getSubtotal();
        if (appliedDiscount.getMinOrderAmount() != null && sub.compareTo(appliedDiscount.getMinOrderAmount()) < 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal disc = BigDecimal.ZERO;
        if ("PERCENT".equalsIgnoreCase(appliedDiscount.getDiscountType()) && appliedDiscount.getDiscountPercent() != null) {
            disc = sub.multiply(appliedDiscount.getDiscountPercent()).divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP);
            if (appliedDiscount.getMaxDiscountAmount() != null && appliedDiscount.getMaxDiscountAmount().compareTo(BigDecimal.ZERO) > 0) {
                disc = disc.min(appliedDiscount.getMaxDiscountAmount());
            }
        } else if (appliedDiscount.getDiscountAmount() != null) {
            disc = appliedDiscount.getDiscountAmount();
        }
        return disc.min(sub);
    }

    public BigDecimal getGrandTotal() { return getSubtotal().subtract(getDiscountAmount()).max(BigDecimal.ZERO); }

    private void addMsg(FacesMessage.Severity sev, String text) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(sev, text, null));
    }

    public String getDiscountCodeInput() { return discountCodeInput; }
    public void setDiscountCodeInput(String discountCodeInput) { this.discountCodeInput = discountCodeInput; }
    public Discounts getAppliedDiscount() { return appliedDiscount; }
    public String getOrderAddress() { return orderAddress; }
    public void setOrderAddress(String orderAddress) { this.orderAddress = orderAddress; }
    public String getSelectedPaymentMethodId() { return selectedPaymentMethodId; }
    public void setSelectedPaymentMethodId(String selectedPaymentMethodId) { this.selectedPaymentMethodId = selectedPaymentMethodId; }
    public String getCardholderName() { return cardholderName; }
    public void setCardholderName(String cardholderName) { this.cardholderName = cardholderName; }
    public String getCardNumberDemo() { return cardNumberDemo; }
    public void setCardNumberDemo(String cardNumberDemo) { this.cardNumberDemo = cardNumberDemo; }
    public String getBankName() { return bankName; }
    public void setBankName(String bankName) { this.bankName = bankName; }
    public Orders getLastOrder() { return lastOrder; }
}
