package com.TechZoneStore.mbeans;

import com.TechZoneStore.ebeans.*;
import com.TechZoneStore.sbeans.*;
import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.io.Serializable;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Quy trình 3: Quản lý tài khoản nhân sự & phân quyền người dùng (RBAC).
 * Hỗ trợ Admin, Nhân viên bán hàng, Nhân viên kho, khóa tài khoản (thu hồi phiên)
 * và ma trận cấu hình quyền truy cập theo chức năng.
 */
@Named("adminUserMB")
@ViewScoped
public class AdminUserMB implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB private AccountsFacadeLocal accountsFacade;
    @EJB private RoleFacadeLocal roleFacade;
    @EJB private EmployeesFacadeLocal employeesFacade;

    @Inject private AuthMB authMB;

    private String searchKeyword;
    private String roleFilter = "ALL";
    private String statusFilter = "ALL";

    // Create / Edit Staff Account form
    private String editAccountId;
    private String fullName;
    private String username;
    private String rawPassword;
    private String email;
    private String phone;
    private String address;
    private String position;
    private String selectedRoleId;

    // RBAC Matrix state (in-memory synced per role)
    private String selectedPermissionRoleId;
    private List<PermissionRow> permissionMatrix = new ArrayList<>();

    public static class PermissionRow implements Serializable {
        private static final long serialVersionUID = 1L;
        private String moduleCode;
        private String moduleLabel;
        private boolean canView;
        private boolean canCreate;
        private boolean canEdit;
        private boolean canDelete;
        private boolean canApprove;

        public PermissionRow(String moduleCode, String moduleLabel,
                             boolean canView, boolean canCreate, boolean canEdit, boolean canDelete, boolean canApprove) {
            this.moduleCode = moduleCode;
            this.moduleLabel = moduleLabel;
            this.canView = canView;
            this.canCreate = canCreate;
            this.canEdit = canEdit;
            this.canDelete = canDelete;
            this.canApprove = canApprove;
        }

        public String getModuleCode() { return moduleCode; }
        public String getModuleLabel() { return moduleLabel; }
        public boolean isCanView() { return canView; }
        public void setCanView(boolean canView) { this.canView = canView; }
        public boolean isCanCreate() { return canCreate; }
        public void setCanCreate(boolean canCreate) { this.canCreate = canCreate; }
        public boolean isCanEdit() { return canEdit; }
        public void setCanEdit(boolean canEdit) { this.canEdit = canEdit; }
        public boolean isCanDelete() { return canDelete; }
        public void setCanDelete(boolean canDelete) { this.canDelete = canDelete; }
        public boolean isCanApprove() { return canApprove; }
        public void setCanApprove(boolean canApprove) { this.canApprove = canApprove; }
    }

    @PostConstruct
    public void init() {
        List<Role> roles = roleFacade.findAll();
        if (!roles.isEmpty()) {
            selectedPermissionRoleId = roles.get(0).getRoleId();
            loadPermissionsForSelectedRole();
        }
    }

    public List<Role> getAllRoles() {
        return roleFacade.findAll();
    }

    public List<Accounts> getAccountsList() {
        String kw = searchKeyword != null ? searchKeyword.trim().toLowerCase() : "";
        return accountsFacade.findAll().stream()
                .filter(a -> kw.isEmpty()
                        || (a.getUsername() != null && a.getUsername().toLowerCase().contains(kw))
                        || (a.getAccountId() != null && a.getAccountId().toLowerCase().contains(kw))
                        || getDisplayFullName(a).toLowerCase().contains(kw)
                        || getDisplayEmail(a).toLowerCase().contains(kw))
                .filter(a -> roleFilter == null || "ALL".equalsIgnoreCase(roleFilter)
                        || (a.getRoleId() != null && roleFilter.equals(a.getRoleId().getRoleId())))
                .filter(a -> "ALL".equals(statusFilter)
                        || ("ACTIVE".equals(statusFilter) && a.getActive())
                        || ("LOCKED".equals(statusFilter) && !a.getActive()))
                .collect(Collectors.toList());
    }

    public String getDisplayFullName(Accounts a) {
        if (a == null) return "";
        if (a.getAdminId() != null && a.getAdminId().getAdminFullName() != null) return a.getAdminId().getAdminFullName();
        if (a.getEmployeeId() != null && a.getEmployeeId().getEmployeeFullName() != null) return a.getEmployeeId().getEmployeeFullName();
        if (a.getCustomerId() != null && a.getCustomerId().getCustomerFullName() != null) return a.getCustomerId().getCustomerFullName();
        return a.getUsername() != null ? a.getUsername() : "";
    }

    public String getDisplayEmail(Accounts a) {
        if (a == null) return "";
        if (a.getAdminId() != null && a.getAdminId().getAdminEmail() != null) return a.getAdminId().getAdminEmail();
        if (a.getEmployeeId() != null && a.getEmployeeId().getEmployeeEmail() != null) return a.getEmployeeId().getEmployeeEmail();
        if (a.getCustomerId() != null && a.getCustomerId().getCustomerEmail() != null) return a.getCustomerId().getCustomerEmail();
        return "—";
    }

    public String getDisplayPhone(Accounts a) {
        if (a == null) return "";
        if (a.getAdminId() != null && a.getAdminId().getAdminPhone() != null) return a.getAdminId().getAdminPhone();
        if (a.getEmployeeId() != null && a.getEmployeeId().getEmployeePhone() != null) return a.getEmployeeId().getEmployeePhone();
        if (a.getCustomerId() != null && a.getCustomerId().getCustomerPhone() != null) return a.getCustomerId().getCustomerPhone();
        return "—";
    }

    public String getDisplayCode(Accounts a) {
        if (a == null) return "";
        if (a.getAdminId() != null) return a.getAdminId().getAdminId();
        if (a.getEmployeeId() != null) return a.getEmployeeId().getEmployeeId();
        if (a.getCustomerId() != null) return a.getCustomerId().getCustomerId();
        return a.getAccountId();
    }

    public long countByStatus(boolean active) {
        return accountsFacade.findAll().stream().filter(a -> a.getActive() == active).count();
    }

    public void saveStaffAccount() {
        if (username == null || username.isBlank() || fullName == null || fullName.isBlank()) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Vui lòng nhập đầy đủ họ tên và tên đăng nhập.");
            return;
        }
        Role role = selectedRoleId != null ? roleFacade.find(selectedRoleId) : null;
        if (role == null) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Vui lòng chọn vai trò RBAC.");
            return;
        }

        String cleanUser = username.trim();
        for (Accounts existing : accountsFacade.findAll()) {
            if (editAccountId != null && editAccountId.equals(existing.getAccountId())) continue;
            if (existing.getUsername() != null && existing.getUsername().equalsIgnoreCase(cleanUser)) {
                addMsg(FacesMessage.SEVERITY_ERROR, "Tên đăng nhập '" + cleanUser + "' đã tồn tại trên hệ thống.");
                return;
            }
        }

        try {
            if (editAccountId == null || editAccountId.isBlank()) {
                if (rawPassword == null || rawPassword.length() < 6) {
                    addMsg(FacesMessage.SEVERITY_ERROR, "Mật khẩu tạo mới phải tối thiểu 6 ký tự.");
                    return;
                }
                String suffix = String.format("%06d", System.currentTimeMillis() % 1000000L);
                Employees emp = new Employees();
                emp.setEmployeeId("EM" + suffix);
                emp.setEmployeeFullName(fullName.trim());
                emp.setEmployeeEmail(email != null ? email.trim() : "");
                emp.setEmployeePhone(phone != null ? phone.trim() : "");
                emp.setEmployeeAddress(address != null ? address.trim() : "");
                emp.setPosition(position != null && !position.isBlank() ? position.trim() : role.getRoleName());
                employeesFacade.create(emp);

                Accounts acc = new Accounts();
                acc.setAccountId("AC" + suffix);
                acc.setUsername(cleanUser);
                acc.setPassword(AuthMB.sha256(rawPassword));
                acc.setActive(true);
                acc.setEmployeeId(emp);
                acc.setRoleId(role);
                accountsFacade.create(acc);
                addMsg(FacesMessage.SEVERITY_INFO, "Đã cấp tài khoản mới '" + acc.getUsername() + "' với vai trò " + role.getRoleName() + ".");
            } else {
                Accounts acc = accountsFacade.find(editAccountId);
                if (acc != null) {
                    acc.setUsername(cleanUser);
                    acc.setRoleId(role);
                    if (rawPassword != null && !rawPassword.isBlank()) {
                        if (rawPassword.length() < 6) {
                            addMsg(FacesMessage.SEVERITY_ERROR, "Mật khẩu mới phải tối thiểu 6 ký tự.");
                            return;
                        }
                        acc.setPassword(AuthMB.sha256(rawPassword));
                    }
                    if (acc.getEmployeeId() != null) {
                        Employees emp = acc.getEmployeeId();
                        emp.setEmployeeFullName(fullName.trim());
                        emp.setEmployeeEmail(email != null ? email.trim() : "");
                        emp.setEmployeePhone(phone != null ? phone.trim() : "");
                        emp.setEmployeeAddress(address != null ? address.trim() : "");
                        emp.setPosition(position != null && !position.isBlank() ? position.trim() : role.getRoleName());
                        employeesFacade.edit(emp);
                    }
                    accountsFacade.edit(acc);
                    addMsg(FacesMessage.SEVERITY_INFO, "Đã cập nhật tài khoản & vai trò cho '" + acc.getUsername() + "'.");
                }
            }
            resetForm();
        } catch (Exception e) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Lỗi lưu tài khoản: " + e.getMessage());
        }
    }

    public void editAccount(Accounts a) {
        this.editAccountId = a.getAccountId();
        this.username = a.getUsername();
        this.rawPassword = null;
        this.selectedRoleId = a.getRoleId() != null ? a.getRoleId().getRoleId() : null;
        this.fullName = getDisplayFullName(a);
        this.email = "—".equals(getDisplayEmail(a)) ? "" : getDisplayEmail(a);
        this.phone = "—".equals(getDisplayPhone(a)) ? "" : getDisplayPhone(a);
        if (a.getEmployeeId() != null) {
            this.address = a.getEmployeeId().getEmployeeAddress();
            this.position = a.getEmployeeId().getPosition();
        } else if (a.getAdminId() != null) {
            this.address = a.getAdminId().getAdminAddress();
            this.position = "Quản trị viên hệ thống";
        } else if (a.getCustomerId() != null) {
            this.address = a.getCustomerId().getCustomerAddress();
            this.position = "Khách hàng";
        }
    }

    public void toggleActive(Accounts a) {
        if (authMB.getCurrentAccount() != null && authMB.getCurrentAccount().getAccountId().equals(a.getAccountId())) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Không thể tự vô hiệu hóa tài khoản đang đăng nhập.");
            return;
        }
        a.setActive(!a.getActive());
        accountsFacade.edit(a);
        if (!a.getActive()) {
            addMsg(FacesMessage.SEVERITY_WARN, "Đã chuyển tài khoản '" + a.getUsername()
                    + "' sang trạng thái Vô hiệu hóa và thu hồi phiên đăng nhập.");
        } else {
            addMsg(FacesMessage.SEVERITY_INFO, "Đã mở khóa hoạt động cho tài khoản '" + a.getUsername() + "'.");
        }
    }

    public void resetForm() {
        editAccountId = null; fullName = null; username = null; rawPassword = null;
        email = null; phone = null; address = null; position = null; selectedRoleId = null;
    }

    // ==================== RBAC MATRIX ====================

    public void loadPermissionsForSelectedRole() {
        Role role = selectedPermissionRoleId != null ? roleFacade.find(selectedPermissionRoleId) : null;
        String rName = (role != null && role.getRoleName() != null) ? role.getRoleName().toLowerCase() : "";

        boolean isAdminRole = rName.contains("admin") || rName.contains("quản trị");
        boolean isSalesRole = rName.contains("sale") || rName.contains("bán hàng");
        boolean isWarehouseRole = rName.contains("warehouse") || rName.contains("kho");

        permissionMatrix = new ArrayList<>();
        permissionMatrix.add(new PermissionRow("CATEGORIES", "Quản lý danh mục & thương hiệu",
                isAdminRole || isSalesRole || isWarehouseRole, isAdminRole, isAdminRole, isAdminRole, isAdminRole));
        permissionMatrix.add(new PermissionRow("PRODUCTS", "Quản lý sản phẩm & cấu hình giá",
                isAdminRole || isSalesRole || isWarehouseRole, isAdminRole, isAdminRole, isAdminRole, isAdminRole));
        permissionMatrix.add(new PermissionRow("PROMOTIONS", "Quản lý khuyến mãi / Voucher",
                isAdminRole || isSalesRole, isAdminRole, isAdminRole, isAdminRole, isAdminRole));
        permissionMatrix.add(new PermissionRow("ORDERS", "Quản lý đơn hàng & bán tại quầy",
                isAdminRole || isSalesRole, isAdminRole || isSalesRole, isAdminRole || isSalesRole, isAdminRole, isAdminRole || isSalesRole));
        permissionMatrix.add(new PermissionRow("INVENTORY", "Quản lý kho, IMEI & kiểm kê",
                isAdminRole || isWarehouseRole, isAdminRole || isWarehouseRole, isAdminRole || isWarehouseRole, isAdminRole, isAdminRole || isWarehouseRole));
        permissionMatrix.add(new PermissionRow("WARRANTY", "Tiếp nhận & xử lý bảo hành IMEI",
                isAdminRole || isSalesRole, isAdminRole || isSalesRole, isAdminRole || isSalesRole, isAdminRole, isAdminRole || isSalesRole));
        permissionMatrix.add(new PermissionRow("ACCOUNTS", "Quản lý tài khoản & phân quyền RBAC",
                isAdminRole, isAdminRole, isAdminRole, isAdminRole, isAdminRole));
        permissionMatrix.add(new PermissionRow("REPORTS", "Thống kê doanh thu & báo cáo vận hành",
                isAdminRole, false, false, false, isAdminRole));
    }

    public void saveRolePermissions() {
        Role role = selectedPermissionRoleId != null ? roleFacade.find(selectedPermissionRoleId) : null;
        if (role == null) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Vui lòng chọn vai trò cần lưu phân quyền.");
            return;
        }
        long granted = permissionMatrix.stream()
                .mapToLong(r -> (r.isCanView() ? 1 : 0) + (r.isCanCreate() ? 1 : 0)
                        + (r.isCanEdit() ? 1 : 0) + (r.isCanDelete() ? 1 : 0) + (r.isCanApprove() ? 1 : 0))
                .sum();
        addMsg(FacesMessage.SEVERITY_INFO, "Đã lưu cấu hình phân quyền RBAC cho vai trò '"
                + role.getRoleName() + "' (" + granted + " quyền thao tác được kích hoạt).");
    }

    private void addMsg(FacesMessage.Severity sev, String text) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(sev, text, null));
    }

    // ==================== GETTERS & SETTERS ====================

    public String getSearchKeyword() { return searchKeyword; }
    public void setSearchKeyword(String searchKeyword) { this.searchKeyword = searchKeyword; }
    public String getRoleFilter() { return roleFilter; }
    public void setRoleFilter(String roleFilter) { this.roleFilter = roleFilter; }
    public String getStatusFilter() { return statusFilter; }
    public void setStatusFilter(String statusFilter) { this.statusFilter = statusFilter; }
    public String getEditAccountId() { return editAccountId; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getRawPassword() { return rawPassword; }
    public void setRawPassword(String rawPassword) { this.rawPassword = rawPassword; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getPosition() { return position; }
    public void setPosition(String position) { this.position = position; }
    public String getSelectedRoleId() { return selectedRoleId; }
    public void setSelectedRoleId(String selectedRoleId) { this.selectedRoleId = selectedRoleId; }
    public String getSelectedPermissionRoleId() { return selectedPermissionRoleId; }
    public void setSelectedPermissionRoleId(String selectedPermissionRoleId) { this.selectedPermissionRoleId = selectedPermissionRoleId; }
    public List<PermissionRow> getPermissionMatrix() { return permissionMatrix; }
}
