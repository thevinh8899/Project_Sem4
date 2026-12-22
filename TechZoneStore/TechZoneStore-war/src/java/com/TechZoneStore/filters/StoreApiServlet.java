package com.TechZoneStore.filters;

import com.TechZoneStore.ebeans.*;
import com.TechZoneStore.sbeans.*;
import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * API JSON nội bộ (/api/store/bootstrap, /api/store/logout) dùng chung cho giao diện /store/index.jsp.
 * Đọc trực tiếp phiên đăng nhập (HttpSession.loggedUser) và dữ liệu thật từ SQL Server qua EJB.
 */
@WebServlet(urlPatterns = {"/api/store/*"})
public class StoreApiServlet extends HttpServlet {

    @EJB private AccountsFacadeLocal accountsFacade;
    @EJB private ProductsFacadeLocal productsFacade;
    @EJB private InventoryFacadeLocal inventoryFacade;
    @EJB private DiscountsFacadeLocal discountsFacade;
    @EJB private OrdersFacadeLocal ordersFacade;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json;charset=UTF-8");
        resp.setHeader("Cache-Control", "no-store");

        String path = req.getPathInfo() != null ? req.getPathInfo() : "";
        if ("/bootstrap".equals(path)) {
            resp.getWriter().write(buildBootstrapJson(req));
            return;
        }
        resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
        resp.getWriter().write("{\"error\":\"Not found\"}");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json;charset=UTF-8");
        String path = req.getPathInfo() != null ? req.getPathInfo() : "";
        if ("/logout".equals(path)) {
            HttpSession session = req.getSession(false);
            if (session != null) {
                session.invalidate();
            }
            resp.getWriter().write("{\"ok\":true}");
            return;
        }
        resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
        resp.getWriter().write("{\"error\":\"Not found\"}");
    }

    private String buildBootstrapJson(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        Accounts logged = session != null ? (Accounts) session.getAttribute("loggedUser") : null;
        if (logged != null && logged.getAccountId() != null) {
            Accounts fresh = accountsFacade.find(logged.getAccountId());
            if (fresh == null || !fresh.getActive()) {
                session.invalidate();
                logged = null;
            } else {
                logged = fresh;
                session.setAttribute("loggedUser", fresh);
            }
        }

        StringBuilder sb = new StringBuilder(4096);
        sb.append("{");

        // 1. User session info
        sb.append("\"user\":");
        if (logged == null) {
            sb.append("{\"loggedIn\":false,\"role\":\"guest\",\"isAdmin\":false,\"isStaff\":false}");
        } else {
            String roleName = (logged.getRoleId() != null && logged.getRoleId().getRoleName() != null)
                    ? logged.getRoleId().getRoleName().trim() : "Customer";
            String rl = roleName.toLowerCase();
            boolean isAdmin = logged.getAdminId() != null || rl.contains("admin") || rl.contains("quản trị");
            boolean isSales = rl.contains("sale") || rl.contains("bán hàng");
            boolean isWarehouse = rl.contains("warehouse") || rl.contains("kho");
            boolean isStaff = isAdmin || isSales || isWarehouse;
            String uiRole = isSales ? "staff" : (isAdmin ? "admin" : "customer");

            String fullName = logged.getUsername();
            String email = "";
            String phone = "";
            String address = "";
            int loyalty = 0;

            if (logged.getAdminId() != null) {
                if (logged.getAdminId().getAdminFullName() != null) fullName = logged.getAdminId().getAdminFullName();
                email = safe(logged.getAdminId().getAdminEmail());
                phone = safe(logged.getAdminId().getAdminPhone());
                address = safe(logged.getAdminId().getAdminAddress());
            } else if (logged.getEmployeeId() != null) {
                if (logged.getEmployeeId().getEmployeeFullName() != null) fullName = logged.getEmployeeId().getEmployeeFullName();
                email = safe(logged.getEmployeeId().getEmployeeEmail());
                phone = safe(logged.getEmployeeId().getEmployeePhone());
                address = safe(logged.getEmployeeId().getEmployeeAddress());
            } else if (logged.getCustomerId() != null) {
                if (logged.getCustomerId().getCustomerFullName() != null) fullName = logged.getCustomerId().getCustomerFullName();
                email = safe(logged.getCustomerId().getCustomerEmail());
                phone = safe(logged.getCustomerId().getCustomerPhone());
                address = safe(logged.getCustomerId().getCustomerAddress());
                loyalty = logged.getCustomerId().getLoyaltyPoints();
            }

            sb.append("{")
              .append("\"loggedIn\":true,")
              .append("\"accountId\":").append(jstr(logged.getAccountId())).append(",")
              .append("\"username\":").append(jstr(logged.getUsername())).append(",")
              .append("\"fullName\":").append(jstr(fullName)).append(",")
              .append("\"email\":").append(jstr(email)).append(",")
              .append("\"phone\":").append(jstr(phone)).append(",")
              .append("\"address\":").append(jstr(address)).append(",")
              .append("\"roleName\":").append(jstr(roleName)).append(",")
              .append("\"role\":").append(jstr(uiRole)).append(",")
              .append("\"isAdmin\":").append(isAdmin).append(",")
              .append("\"isStaff\":").append(isStaff).append(",")
              .append("\"loyaltyPoints\":").append(loyalty)
              .append("}");
        }

        // 2. Live products from SQL Server
        Map<String, Integer> stockMap = new HashMap<>();
        for (Inventory inv : inventoryFacade.findAll()) {
            if (inv.getProductId() != null) {
                stockMap.put(inv.getProductId().getProductId(), Math.max(0, inv.getInStock() - inv.getReservedStock()));
            }
        }

        sb.append(",\"products\":[");
        boolean firstProd = true;
        int seqId = 1;
        for (Products p : productsFacade.findAll()) {
            if (!p.getActive()) continue;
            if (!firstProd) sb.append(",");
            firstProd = false;

            long price = p.getSellingPrice() != null ? p.getSellingPrice().longValue() : 0L;
            long oldPrice = Math.round(price * 1.12);
            int stock = stockMap.getOrDefault(p.getProductId(), 0);
            String catName = p.getCategoryId() != null && p.getCategoryId().getCategoryName() != null
                    ? p.getCategoryId().getCategoryName() : "Điện thoại";
            boolean isAccessory = !p.getIsSerialized()
                    || catName.toLowerCase().contains("phụ kiện")
                    || catName.toLowerCase().contains("sạc")
                    || catName.toLowerCase().contains("tai nghe")
                    || catName.toLowerCase().contains("ốp");
            String img = mapProductImage(p);
            String spec = (p.getProductDescription() != null && !p.getProductDescription().isBlank())
                    ? p.getProductDescription().trim()
                    : (safe(p.getBrandName()) + " chính hãng · Mã " + p.getProductId());

            sb.append("{")
              .append("\"id\":").append(seqId++).append(",")
              .append("\"code\":").append(jstr(p.getProductId())).append(",")
              .append("\"name\":").append(jstr(p.getProductName())).append(",")
              .append("\"brand\":").append(jstr(p.getBrandName())).append(",")
              .append("\"cat\":").append(jstr(isAccessory ? "Phụ kiện" : "Điện thoại")).append(",")
              .append("\"catLabel\":").append(jstr(catName)).append(",")
              .append("\"price\":").append(price).append(",")
              .append("\"old\":").append(oldPrice).append(",")
              .append("\"stock\":").append(stock).append(",")
              .append("\"type\":").append(jstr(isAccessory ? "accessory" : "phone")).append(",")
              .append("\"spec\":").append(jstr(spec)).append(",")
              .append("\"variants\":[\"Bản tiêu chuẩn\",\"Bản cao cấp\"],")
              .append("\"image\":").append(jstr(img))
              .append("}");
        }
        sb.append("]");

        // 3. Live active vouchers from SQL Server
        Date now = new Date();
        sb.append(",\"vouchers\":[");
        boolean firstV = true;
        for (Discounts d : discountsFacade.findAll()) {
            if (!d.getActive()) continue;
            if (d.getUsedCount() >= d.getUsageLimit()) continue;
            if (d.getEndDate() != null && now.after(d.getEndDate())) continue;
            if (!firstV) sb.append(",");
            firstV = false;

            long minOrder = d.getMinOrderAmount() != null ? d.getMinOrderAmount().longValue() : 0L;
            long amount = 0L;
            if (d.getDiscountAmount() != null && d.getDiscountAmount().compareTo(BigDecimal.ZERO) > 0) {
                amount = d.getDiscountAmount().longValue();
            } else if (d.getMaxDiscountAmount() != null && d.getMaxDiscountAmount().compareTo(BigDecimal.ZERO) > 0) {
                amount = d.getMaxDiscountAmount().longValue();
            } else if (d.getDiscountPercent() != null) {
                amount = d.getDiscountPercent().longValue() * 50000L;
            }
            sb.append("{")
              .append("\"code\":").append(jstr(d.getDiscountCode())).append(",")
              .append("\"amount\":").append(amount).append(",")
              .append("\"min\":").append(minOrder).append(",")
              .append("\"text\":").append(jstr(d.getDiscountDescription()))
              .append("}");
        }
        sb.append("]");

        // 4. Live orders from SQL Server (filtered by customer unless staff/admin)
        SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd");
        sb.append(",\"orders\":[");
        boolean firstO = true;
        if (logged != null) {
            boolean seeAll = logged.getAdminId() != null || logged.getEmployeeId() != null;
            String cusId = logged.getCustomerId() != null ? logged.getCustomerId().getCustomerId() : null;
            for (Orders o : ordersFacade.findAll()) {
                if (!seeAll && (o.getCustomerId() == null || !o.getCustomerId().getCustomerId().equals(cusId))) {
                    continue;
                }
                if (!firstO) sb.append(",");
                firstO = false;
                sb.append("{")
                  .append("\"id\":").append(jstr(o.getOrderId())).append(",")
                  .append("\"total\":").append(o.getTotalAmount() != null ? o.getTotalAmount().longValue() : 0L).append(",")
                  .append("\"discount\":").append(o.getDiscountAmount() != null ? o.getDiscountAmount().longValue() : 0L).append(",")
                  .append("\"status\":").append(jstr(o.getOrderStatus() != null ? o.getOrderStatus() : "Pending")).append(",")
                  .append("\"pay\":\"COD\",")
                  .append("\"paid\":false,")
                  .append("\"day\":").append(jstr(o.getOrderDate() != null ? df.format(o.getOrderDate()) : "")).append(",")
                  .append("\"customer\":").append(jstr(o.getCustomerId() != null ? o.getCustomerId().getCustomerFullName() : "Khách hàng")).append(",")
                  .append("\"address\":").append(jstr(o.getOrderAddress() != null ? o.getOrderAddress() : "")).append(",")
                  .append("\"items\":[]")
                  .append("}");
            }
        }
        sb.append("]");

        sb.append("}");
        return sb.toString();
    }

    private String mapProductImage(Products p) {
        String raw = p.getImageUrl() != null ? p.getImageUrl().trim() : "";
        if (raw.startsWith("http://") || raw.startsWith("https://")) return raw;
        String key = (raw + " " + safe(p.getProductName())).toLowerCase();
        if (key.contains("16 pro") || key.contains("17 pro")) return "assets/images/Apple_iPhone_16_Pro_Max.jpg";
        if (key.contains("15 pro")) return "assets/images/Apple_iPhone_15_Pro.jpg";
        if (key.contains("14 pro")) return "assets/images/Apple_iPhone_14_Pro.jpg";
        if (key.contains("iphone")) return "assets/images/Apple_iPhone_15.jpg";
        if (key.contains("s24")) return "assets/images/Samsung_Galaxy_S24_Ultra.jpg";
        if (key.contains("s23")) return "assets/images/Samsung_Galaxy_S23_Ultra.jpg";
        if (key.contains("flip")) return "assets/images/Samsung_Galaxy_Z_Flip6.jpg";
        if (key.contains("fold")) return "assets/images/Samsung_Galaxy_Z_Fold6.jpg";
        if (key.contains("14 ultra")) return "assets/images/Xiaomi_14_Ultra.jpg";
        if (key.contains("14t") || key.contains("xiaomi 14")) return "assets/images/Xiaomi_14.jpg";
        if (key.contains("13 pro")) return "assets/images/Xiaomi_13_Pro.jpg";
        if (key.contains("redmi") || key.contains("xiaomi")) return "assets/images/Xiaomi_Redmi_Note_13_Pro.jpg";
        return "assets/images/Accessories_Catalog.png";
    }

    private String safe(String s) {
        return s == null ? "" : s.trim();
    }

    private String jstr(String s) {
        if (s == null) return "\"\"";
        StringBuilder out = new StringBuilder(s.length() + 4);
        out.append('"');
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"': out.append("\\\""); break;
                case '\\': out.append("\\\\"); break;
                case '\b': out.append("\\b"); break;
                case '\f': out.append("\\f"); break;
                case '\n': out.append("\\n"); break;
                case '\r': out.append("\\r"); break;
                case '\t': out.append("\\t"); break;
                default:
                    if (c < 0x20) out.append(String.format("\\u%04x", (int) c));
                    else out.append(c);
            }
        }
        out.append('"');
        return out.toString();
    }
}
