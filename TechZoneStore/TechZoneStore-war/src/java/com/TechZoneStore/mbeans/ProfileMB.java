package com.TechZoneStore.mbeans;

import com.TechZoneStore.ebeans.Accounts;
import com.TechZoneStore.ebeans.Customers;
import com.TechZoneStore.ebeans.Orders;
import com.TechZoneStore.sbeans.AccountsFacadeLocal;
import com.TechZoneStore.sbeans.CustomersFacadeLocal;
import com.TechZoneStore.sbeans.OrdersFacadeLocal;
import jakarta.ejb.EJB;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Named("profileMB")
@ViewScoped
public class ProfileMB implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB private CustomersFacadeLocal customersFacade;
    @EJB private AccountsFacadeLocal accountsFacade;
    @EJB private OrdersFacadeLocal ordersFacade;

    @Inject private AuthMB authMB;

    private String fullName;
    private String phone;
    private String email;
    private String address;
    private String currentPassword;
    private String newPassword;
    private boolean initialized;

    public void loadProfile() {
        if (!initialized && authMB.isLoggedIn() && authMB.getCurrentAccount().getCustomerId() != null) {
            Customers c = customersFacade.find(authMB.getCurrentAccount().getCustomerId().getCustomerId());
            if (c != null) {
                this.fullName = c.getCustomerFullName();
                this.phone = c.getCustomerPhone();
                this.email = c.getCustomerEmail();
                this.address = c.getCustomerAddress();
            }
            this.initialized = true;
        }
    }

    public void updateProfile() {
        if (!authMB.isLoggedIn() || authMB.getCurrentAccount().getCustomerId() == null) return;
        Customers c = customersFacade.find(authMB.getCurrentAccount().getCustomerId().getCustomerId());
        if (c != null) {
            c.setCustomerFullName(fullName != null ? fullName.trim() : c.getCustomerFullName());
            c.setCustomerPhone(phone != null ? phone.trim() : "");
            c.setCustomerEmail(email != null ? email.trim() : "");
            c.setCustomerAddress(address != null ? address.trim() : "");
            customersFacade.edit(c);
            authMB.refreshCurrentAccount();
            addMsg(FacesMessage.SEVERITY_INFO, "Cập nhật thông tin cá nhân thành công!");
        }
    }

    public void changePassword() {
        if (!authMB.isLoggedIn()) return;
        Accounts acc = accountsFacade.find(authMB.getCurrentAccount().getAccountId());
        if (acc == null) return;
        String hashedCur = AuthMB.sha256(currentPassword != null ? currentPassword : "");
        if (!hashedCur.equalsIgnoreCase(acc.getPassword()) && !acc.getPassword().equals(currentPassword)) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Mật khẩu hiện tại không đúng.");
            return;
        }
        if (newPassword == null || newPassword.length() < 6) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Mật khẩu mới tối thiểu 6 ký tự.");
            return;
        }
        acc.setPassword(AuthMB.sha256(newPassword));
        accountsFacade.edit(acc);
        authMB.refreshCurrentAccount();
        currentPassword = null;
        newPassword = null;
        addMsg(FacesMessage.SEVERITY_INFO, "Đổi mật khẩu thành công!");
    }

    public List<Orders> getMyOrders() {
        if (!authMB.isLoggedIn() || authMB.getCurrentAccount().getCustomerId() == null) {
            return Collections.emptyList();
        }
        String cid = authMB.getCurrentAccount().getCustomerId().getCustomerId();
        return ordersFacade.findAll().stream()
                .filter(o -> o.getCustomerId() != null && cid.equals(o.getCustomerId().getCustomerId()))
                .sorted(Comparator.comparing(Orders::getOrderDate, Comparator.nullsLast(Comparator.reverseOrder())))
                .collect(Collectors.toList());
    }

    public BigDecimal getTotalSpending() {
        BigDecimal total = BigDecimal.ZERO;
        for (Orders o : getMyOrders()) {
            if (!"Cancelled".equalsIgnoreCase(o.getOrderStatus()) && o.getTotalAmount() != null) {
                total = total.add(o.getTotalAmount());
            }
        }
        return total;
    }

    public void cancelOrder(String orderId) {
        Orders o = ordersFacade.find(orderId);
        if (o != null && "Pending".equalsIgnoreCase(o.getOrderStatus())) {
            o.setOrderStatus("Cancelled");
            ordersFacade.edit(o);
            addMsg(FacesMessage.SEVERITY_INFO, "Đã hủy đơn hàng " + orderId);
        } else {
            addMsg(FacesMessage.SEVERITY_ERROR, "Chỉ được hủy đơn hàng ở trạng thái Chờ xác nhận.");
        }
    }

    public void confirmReceived(String orderId) {
        Orders o = ordersFacade.find(orderId);
        if (o != null && "Shipping".equalsIgnoreCase(o.getOrderStatus())) {
            o.setOrderStatus("Completed");
            ordersFacade.edit(o);
            addMsg(FacesMessage.SEVERITY_INFO, "Đã xác nhận nhận hàng cho đơn " + orderId);
        }
    }

    private void addMsg(FacesMessage.Severity sev, String text) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(sev, text, null));
    }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getCurrentPassword() { return currentPassword; }
    public void setCurrentPassword(String currentPassword) { this.currentPassword = currentPassword; }
    public String getNewPassword() { return newPassword; }
    public void setNewPassword(String newPassword) { this.newPassword = newPassword; }
}
