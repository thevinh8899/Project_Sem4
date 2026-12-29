package com.TechZoneStore.filters;

import com.TechZoneStore.ebeans.Accounts;
import com.TechZoneStore.sbeans.AccountsFacadeLocal;
import jakarta.ejb.EJB;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Bảo vệ khu vực nội bộ (/faces/admin/* và /admin/*) theo phân quyền RBAC từ Accounts -> Role.
 * Tự động kiểm tra trạng thái active từ CSDL để thu hồi phiên đăng nhập ngay khi tài khoản bị khóa.
 */
@WebFilter(urlPatterns = {"/faces/admin/*", "/admin/*", "/faces/warehouse/*", "/warehouse/*"})
public class AuthFilter implements Filter {

    @EJB
    private AccountsFacadeLocal accountsFacade;

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) servletRequest;
        HttpServletResponse resp = (HttpServletResponse) servletResponse;
        HttpSession session = req.getSession(false);

        Accounts logged = session != null ? (Accounts) session.getAttribute("loggedUser") : null;
        if (logged == null) {
            resp.sendRedirect(req.getContextPath() + "/faces/login.xhtml");
            return;
        }

        // Kiểm tra trạng thái tài khoản trực tiếp từ CSDL để thu hồi phiên nếu bị Admin vô hiệu hóa
        if (accountsFacade != null && logged.getAccountId() != null) {
            Accounts fresh = accountsFacade.find(logged.getAccountId());
            if (fresh == null || !fresh.getActive()) {
                session.invalidate();
                resp.sendRedirect(req.getContextPath() + "/faces/login.xhtml?locked=1");
                return;
            }
            logged = fresh;
            session.setAttribute("loggedUser", fresh);
        } else if (!logged.getActive()) {
            session.invalidate();
            resp.sendRedirect(req.getContextPath() + "/faces/login.xhtml?locked=1");
            return;
        }

        String roleName = (logged.getRoleId() != null && logged.getRoleId().getRoleName() != null)
                ? logged.getRoleId().getRoleName().trim().toLowerCase()
                : "";

        boolean isAdmin = roleName.contains("admin") || roleName.contains("quản trị") || logged.getAdminId() != null;
        boolean isSales = roleName.contains("sale") || roleName.contains("bán hàng");
        boolean isWarehouse = roleName.contains("warehouse") || roleName.contains("kho");

        if (!isAdmin && !isSales && !isWarehouse) {
            resp.sendRedirect(req.getContextPath() + "/faces/login.xhtml?denied=1");
            return;
        }

        String uri = req.getRequestURI().toLowerCase();
        if (!isAuthorized(isAdmin, isSales, isWarehouse, uri)) {
            if (isWarehouse) {
                resp.sendRedirect(req.getContextPath() + "/faces/warehouse/index.xhtml");
            } else if (isSales) {
                resp.sendRedirect(req.getContextPath() + "/store/index.jsp");
            } else {
                resp.sendRedirect(req.getContextPath() + "/faces/login.xhtml?denied=1");
            }
            return;
        }

        chain.doFilter(req, resp);
    }

    private boolean isAuthorized(boolean isAdmin, boolean isSales, boolean isWarehouse, String uri) {
        if (isAdmin) return true;
        if (uri.contains("/warehouse/")) {
            return isWarehouse;
        }
        if (uri.contains("/admin/")) {
            if (isSales && (uri.contains("/admin/orders.xhtml")
                    || uri.contains("/admin/order-detail.xhtml")
                    || uri.contains("/admin/counter-order.xhtml")
                    || uri.contains("/admin/warranty.xhtml")
                    || uri.contains("/admin/feedbacks.xhtml"))) {
                return true;
            }
            return false;
        }
        return false;
    }
}
