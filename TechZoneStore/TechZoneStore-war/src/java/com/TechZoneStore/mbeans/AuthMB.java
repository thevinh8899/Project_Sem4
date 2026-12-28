package com.TechZoneStore.mbeans;

import com.TechZoneStore.ebeans.*;
import com.TechZoneStore.sbeans.*;
import jakarta.ejb.EJB;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpSession;

import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;

@Named("authMB")
@SessionScoped
public class AuthMB implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB private AccountsFacadeLocal accountsFacade;
    @EJB private CustomersFacadeLocal customersFacade;
    @EJB private CartFacadeLocal cartFacade;
    @EJB private RoleFacadeLocal roleFacade;

    private Accounts currentAccount;

    // Login form
    private String username;
    private String password;

    // Register form
    private String regFullName;
    private String regUsername;
    private String regEmail;
    private String regPhone;
    private String regAddress;
    private String regPassword;
    private String regConfirmPassword;

    public String login() {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Vui lòng nhập tên đăng nhập và mật khẩu.");
            return null;
        }
        String inputUser = username.trim();
        String hashed = sha256(password);

        Accounts matched = null;
        for (Accounts acc : accountsFacade.findAll()) {
            boolean nameMatches = acc.getUsername() != null && acc.getUsername().equalsIgnoreCase(inputUser);
            boolean emailMatches = (acc.getCustomerId() != null && inputUser.equalsIgnoreCase(acc.getCustomerId().getCustomerEmail()))
                    || (acc.getEmployeeId() != null && inputUser.equalsIgnoreCase(acc.getEmployeeId().getEmployeeEmail()))
                    || (acc.getAdminId() != null && inputUser.equalsIgnoreCase(acc.getAdminId().getAdminEmail()));
            if (nameMatches || emailMatches) {
                boolean pwMatches = password.equals(acc.getPassword()) || hashed.equalsIgnoreCase(acc.getPassword());
                if (pwMatches) {
                    matched = acc;
                    break;
                }
            }
        }

        if (matched == null) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Tên đăng nhập/Email hoặc mật khẩu không chính xác.");
            return null;
        }
        if (!matched.getActive()) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Tài khoản này hiện đang bị khóa.");
            return null;
        }

        this.currentAccount = matched;
        this.password = null;
        HttpSession session = (HttpSession) FacesContext.getCurrentInstance().getExternalContext().getSession(true);
        session.setAttribute("loggedUser", matched);

        if (isAdmin()) {
            return "/admin/index.xhtml?faces-redirect=true";
        }
<<<<<<< Updated upstream
        if (isWarehouse()) {
            return "/admin/stock-in.xhtml?faces-redirect=true";
=======
        else if (isWarehouse()) {
            return "/warehouse/index.xhtml?faces-redirect=true";
>>>>>>> Stashed changes
        }
        try {
            var ext = FacesContext.getCurrentInstance().getExternalContext();
            ext.redirect(ext.getRequestContextPath() + "/store/index.jsp");
            FacesContext.getCurrentInstance().responseComplete();
            return null;
        } catch (Exception e) {
            return "/admin/index.xhtml?faces-redirect=true";
        }
    }

    public String register() {
        if (regFullName == null || regFullName.isBlank() || regUsername == null || regUsername.isBlank()) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Vui lòng nhập đầy đủ họ tên và tên đăng nhập.");
            return null;
        }
        if (regEmail == null || regEmail.isBlank() || !regEmail.contains("@")) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Vui lòng nhập địa chỉ email hợp lệ.");
            return null;
        }
        if (regPhone == null || regPhone.isBlank() || regPhone.trim().length() > 15) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Vui lòng nhập số điện thoại hợp lệ (tối đa 15 ký tự).");
            return null;
        }
        if (regPassword == null || regPassword.length() < 6) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Mật khẩu phải có ít nhất 6 ký tự.");
            return null;
        }
        if (!regPassword.equals(regConfirmPassword)) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Mật khẩu xác nhận không khớp.");
            return null;
        }
        String cleanUser = regUsername.trim();
        String cleanEmail = regEmail.trim();
        for (Accounts a : accountsFacade.findAll()) {
            if (a.getUsername() != null && a.getUsername().equalsIgnoreCase(cleanUser)) {
                addMsg(FacesMessage.SEVERITY_ERROR, "Tên đăng nhập '" + cleanUser + "' đã tồn tại.");
                return null;
            }
            if (a.getCustomerId() != null && a.getCustomerId().getCustomerEmail() != null
                    && a.getCustomerId().getCustomerEmail().equalsIgnoreCase(cleanEmail)) {
                addMsg(FacesMessage.SEVERITY_ERROR, "Email '" + cleanEmail + "' đã được đăng ký.");
                return null;
            }
        }

        try {
            String suffix = String.format("%06d", System.currentTimeMillis() % 1000000L);
            Customers cus = new Customers();
            cus.setCustomerId("CU" + suffix);
            cus.setCustomerFullName(regFullName.trim());
            cus.setCustomerBirth(java.sql.Date.valueOf("2000-01-01"));
            cus.setCustomerEmail(cleanEmail);
            cus.setCustomerPhone(regPhone.trim());
            cus.setCustomerAddress(regAddress != null && !regAddress.isBlank() ? regAddress.trim() : "Việt Nam");
            cus.setLoyaltyPoints(0);
            customersFacade.create(cus);

            Cart cart = new Cart();
            cart.setCartId("CA" + suffix);
            cart.setCustomerId(cus);
            cartFacade.create(cart);

            Role customerRole = findCustomerRole();

            Accounts acc = new Accounts();
            acc.setAccountId("AC" + suffix);
            acc.setUsername(cleanUser);
            acc.setPassword(sha256(regPassword));
            acc.setActive(true);
            acc.setCustomerId(cus);
            acc.setRoleId(customerRole);
            accountsFacade.create(acc);

            clearRegisterForm();
            FacesContext.getCurrentInstance().getExternalContext().getFlash().setKeepMessages(true);
            addMsg(FacesMessage.SEVERITY_INFO, "Đăng ký tài khoản thành công! Bạn có thể đăng nhập ngay.");
            return "/login.xhtml?faces-redirect=true";
        } catch (Exception e) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Lỗi đăng ký tài khoản: " + e.getMessage());
            return null;
        }
    }

    public String logout() {
        this.currentAccount = null;
        HttpSession session = (HttpSession) FacesContext.getCurrentInstance().getExternalContext().getSession(false);
        if (session != null) session.invalidate();
        return "/login.xhtml?faces-redirect=true";
    }

    public void refreshCurrentAccount() {
        if (currentAccount != null && currentAccount.getAccountId() != null) {
            Accounts fresh = accountsFacade.find(currentAccount.getAccountId());
            if (fresh != null) {
                this.currentAccount = fresh;
                HttpSession session = (HttpSession) FacesContext.getCurrentInstance().getExternalContext().getSession(false);
                if (session != null) session.setAttribute("loggedUser", fresh);
            }
        }
    }

    public boolean isLoggedIn() { return currentAccount != null; }

    public String getRoleName() {
        if (currentAccount == null || currentAccount.getRoleId() == null || currentAccount.getRoleId().getRoleName() == null) {
            return "";
        }
        return currentAccount.getRoleId().getRoleName().trim();
    }

    public boolean isAdmin() {
        return currentAccount != null && (currentAccount.getAdminId() != null || getRoleName().toLowerCase().contains("admin"));
    }

    public boolean isSales() {
        return currentAccount != null && (getRoleName().toLowerCase().contains("sale") || getRoleName().toLowerCase().contains("bán hàng"));
    }

    public boolean isWarehouse() {
        return currentAccount != null && (getRoleName().toLowerCase().contains("warehouse") || getRoleName().toLowerCase().contains("kho"));
    }

    public boolean isCustomer() {
        return currentAccount != null && !isAdmin() && !isSales() && !isWarehouse();
    }

    public boolean isInternalStaff() {
        return isAdmin() || isSales() || isWarehouse();
    }

    public String getDisplayName() {
        if (currentAccount == null) return "";
        if (currentAccount.getAdminId() != null && currentAccount.getAdminId().getAdminFullName() != null) {
            return currentAccount.getAdminId().getAdminFullName();
        }
        if (currentAccount.getEmployeeId() != null && currentAccount.getEmployeeId().getEmployeeFullName() != null) {
            return currentAccount.getEmployeeId().getEmployeeFullName();
        }
        if (currentAccount.getCustomerId() != null && currentAccount.getCustomerId().getCustomerFullName() != null) {
            return currentAccount.getCustomerId().getCustomerFullName();
        }
        return currentAccount.getUsername();
    }

    private Role findCustomerRole() {
        List<Role> roles = roleFacade.findAll();
        for (Role r : roles) {
            if (r.getRoleName() != null && r.getRoleName().toLowerCase().contains("customer")) {
                return r;
            }
        }
        return roles.isEmpty() ? null : roles.get(0);
    }

    public static String sha256(String raw) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(raw.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            return raw;
        }
    }

    private void clearRegisterForm() {
        regFullName = null; regUsername = null; regEmail = null;
        regPhone = null; regAddress = null; regPassword = null; regConfirmPassword = null;
    }

    private void addMsg(FacesMessage.Severity sev, String text) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(sev, text, null));
    }

    public Accounts getCurrentAccount() { return currentAccount; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getRegFullName() { return regFullName; }
    public void setRegFullName(String regFullName) { this.regFullName = regFullName; }
    public String getRegUsername() { return regUsername; }
    public void setRegUsername(String regUsername) { this.regUsername = regUsername; }
    public String getRegEmail() { return regEmail; }
    public void setRegEmail(String regEmail) { this.regEmail = regEmail; }
    public String getRegPhone() { return regPhone; }
    public void setRegPhone(String regPhone) { this.regPhone = regPhone; }
    public String getRegAddress() { return regAddress; }
    public void setRegAddress(String regAddress) { this.regAddress = regAddress; }
    public String getRegPassword() { return regPassword; }
    public void setRegPassword(String regPassword) { this.regPassword = regPassword; }
    public String getRegConfirmPassword() { return regConfirmPassword; }
    public void setRegConfirmPassword(String regConfirmPassword) { this.regConfirmPassword = regConfirmPassword; }
}
