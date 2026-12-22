package com.TechZoneStore.filters;

import com.TechZoneStore.ebeans.*;
import com.TechZoneStore.mbeans.AdminBannerMB;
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
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * API đồng bộ 2 chiều (/api/store/*) giữa giao diện Khách hàng/Sales (/store/index.jsp)
 * và hệ thống Quản trị Admin (/faces/admin/*) thông qua SQL Server + EJB + AdminBannerMB.
 */
@WebServlet(urlPatterns = {"/api/store/*"})
public class StoreApiServlet extends HttpServlet {

    @EJB private AccountsFacadeLocal accountsFacade;
    @EJB private CustomersFacadeLocal customersFacade;
    @EJB private CategoriesFacadeLocal categoriesFacade;
    @EJB private ProductsFacadeLocal productsFacade;
    @EJB private InventoryFacadeLocal inventoryFacade;
    @EJB private DiscountsFacadeLocal discountsFacade;
    @EJB private OrdersFacadeLocal ordersFacade;
    @EJB private OrderDetailsFacadeLocal orderDetailsFacade;
    @EJB private PaymentsFacadeLocal paymentsFacade;
    @EJB private PaymentMethodsFacadeLocal paymentMethodsFacade;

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
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");
        resp.setHeader("Cache-Control", "no-store");

        String path = req.getPathInfo() != null ? req.getPathInfo() : "";
        if ("/logout".equals(path)) {
            HttpSession session = req.getSession(false);
            if (session != null) session.invalidate();
            resp.getWriter().write("{\"ok\":true}");
            return;
        }
        if ("/orders".equals(path)) {
            handleCreateOrder(req, resp);
            return;
        }
        if ("/orders/status".equals(path)) {
            handleUpdateOrderStatus(req, resp);
            return;
        }
        if ("/profile".equals(path)) {
            handleUpdateProfile(req, resp);
            return;
        }

        resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
        resp.getWriter().write("{\"error\":\"Not found\"}");
    }

    // ==================== 1. BOOTSTRAP (LIVE READ FROM SQL SERVER + BANNERS) ====================

    private String buildBootstrapJson(HttpServletRequest req) {
        String ctx = req.getContextPath();
        Accounts logged = resolveLiveSessionAccount(req);

        StringBuilder sb = new StringBuilder(8192);
        sb.append("{");

        // 1A. User session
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

        // 1B. Live active banners from AdminBannerMB
        sb.append(",\"banners\":[");
        boolean firstBanner = true;
        for (AdminBannerMB.BannerItem b : AdminBannerMB.readMetaListStatic()) {
            if (!b.isActive()) continue;
            if (!firstBanner) sb.append(",");
            firstBanner = false;
            String imgPath = safe(b.getImagePath());
            String resolved = (imgPath.startsWith("http://") || imgPath.startsWith("https://"))
                    ? imgPath
                    : (ctx + (imgPath.startsWith("/") ? imgPath : "/" + imgPath));
            sb.append("{")
              .append("\"id\":").append(jstr(b.getId())).append(",")
              .append("\"label\":").append(jstr(b.getLabel())).append(",")
              .append("\"imageUrl\":").append(jstr(resolved))
              .append("}");
        }
        sb.append("]");

        // 1C. Live active categories from SQL Server
        sb.append(",\"categories\":[");
        boolean firstCat = true;
        for (Categories c : categoriesFacade.findAll()) {
            if (!c.getActive()) continue;
            if (!firstCat) sb.append(",");
            firstCat = false;
            sb.append("{")
              .append("\"id\":").append(jstr(c.getCategoryId())).append(",")
              .append("\"name\":").append(jstr(c.getCategoryName()))
              .append("}");
        }
        sb.append("]");

        // 1D. Live active products + real Inventory stock
        Map<String, Integer> stockMap = new HashMap<>();
        for (Inventory inv : inventoryFacade.findAll()) {
            if (inv.getProductId() != null) {
                stockMap.put(inv.getProductId().getProductId(), Math.max(0, inv.getInStock() - inv.getReservedStock()));
            }
        }

        Map<String, Integer> prodCodeToSeq = new HashMap<>();
        Set<String> brandsSet = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        sb.append(",\"products\":[");
        boolean firstProd = true;
        int seqId = 1;
        for (Products p : productsFacade.findAll()) {
            if (!p.getActive()) continue;
            if (p.getCategoryId() != null && !p.getCategoryId().getActive()) continue;
            if (!firstProd) sb.append(",");
            firstProd = false;

            int mySeq = seqId++;
            prodCodeToSeq.put(p.getProductId(), mySeq);
            if (p.getBrandName() != null && !p.getBrandName().isBlank()) {
                brandsSet.add(p.getBrandName().trim());
            }

            long price = p.getSellingPrice() != null ? p.getSellingPrice().longValue() : 0L;
            long oldPrice = Math.round(price * 1.12);
            int stock = stockMap.getOrDefault(p.getProductId(), 0);
            String catName = p.getCategoryId() != null && p.getCategoryId().getCategoryName() != null
                    ? p.getCategoryId().getCategoryName().trim() : "Điện thoại";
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
              .append("\"id\":").append(mySeq).append(",")
              .append("\"code\":").append(jstr(p.getProductId())).append(",")
              .append("\"name\":").append(jstr(p.getProductName())).append(",")
              .append("\"brand\":").append(jstr(p.getBrandName())).append(",")
              .append("\"cat\":").append(jstr(catName)).append(",")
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

        sb.append(",\"brands\":[");
        boolean firstBr = true;
        for (String br : brandsSet) {
            if (!firstBr) sb.append(",");
            firstBr = false;
            sb.append(jstr(br));
        }
        sb.append("]");

        // 1E. Live active vouchers from SQL Server
        Date now = new Date();
        sb.append(",\"vouchers\":[");
        boolean firstV = true;
        for (Discounts d : discountsFacade.findAll()) {
            if (!d.getActive()) continue;
            if (d.getUsedCount() >= d.getUsageLimit()) continue;
            if (d.getStartDate() != null && now.before(d.getStartDate())) continue;
            if (d.getEndDate() != null && now.after(d.getEndDate())) continue;
            if (!firstV) sb.append(",");
            firstV = false;

            long minOrder = d.getMinOrderAmount() != null ? d.getMinOrderAmount().longValue() : 0L;
            long amount = d.getDiscountAmount() != null ? d.getDiscountAmount().longValue() : 0L;
            double percent = d.getDiscountPercent() != null ? d.getDiscountPercent().doubleValue() : 0.0;
            long maxDisc = d.getMaxDiscountAmount() != null ? d.getMaxDiscountAmount().longValue() : 0L;
            String desc = safe(d.getDiscountDescription());
            if (desc.isEmpty()) {
                if (("PERCENT".equalsIgnoreCase(d.getDiscountType()) || "ACCESSORY_BUNDLE".equalsIgnoreCase(d.getDiscountType())) && percent > 0) {
                    desc = "Giảm " + (percent == Math.floor(percent) ? String.valueOf((long) percent) : String.valueOf(percent)) + "%"
                            + (maxDisc > 0 ? " (tối đa " + String.format("%,d", maxDisc).replace(',', '.') + " ₫)" : "")
                            + (minOrder > 0 ? " cho đơn từ " + String.format("%,d", minOrder).replace(',', '.') + " ₫" : "");
                } else {
                    desc = "Giảm " + String.format("%,d", amount).replace(',', '.') + " ₫"
                            + (minOrder > 0 ? " cho đơn từ " + String.format("%,d", minOrder).replace(',', '.') + " ₫" : "");
                }
            }
            sb.append("{")
              .append("\"code\":").append(jstr(d.getDiscountCode())).append(",")
              .append("\"type\":").append(jstr(d.getDiscountType())).append(",")
              .append("\"percent\":").append(percent).append(",")
              .append("\"amount\":").append(amount).append(",")
              .append("\"maxDiscount\":").append(maxDisc).append(",")
              .append("\"min\":").append(minOrder).append(",")
              .append("\"usedCount\":").append(d.getUsedCount()).append(",")
              .append("\"usageLimit\":").append(d.getUsageLimit()).append(",")
              .append("\"text\":").append(jstr(desc))
              .append("}");
        }
        sb.append("]");

        // 1F. Live orders + OrderDetails + Payments from SQL Server
        SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd");
        List<OrderDetails> allDetails = orderDetailsFacade.findAll();
        Map<String, List<OrderDetails>> detailsByOrder = allDetails.stream()
                .filter(d -> d.getOrderId() != null)
                .collect(Collectors.groupingBy(d -> d.getOrderId().getOrderId()));
        Map<String, Payments> paymentByOrder = new HashMap<>();
        for (Payments pay : paymentsFacade.findAll()) {
            if (pay.getOrderId() != null) {
                paymentByOrder.put(pay.getOrderId().getOrderId(), pay);
            }
        }

        sb.append(",\"orders\":[");
        boolean firstO = true;
        if (logged != null) {
            boolean seeAll = logged.getAdminId() != null || logged.getEmployeeId() != null;
            String cusId = logged.getCustomerId() != null ? logged.getCustomerId().getCustomerId() : null;
            List<Orders> sortedOrders = ordersFacade.findAll().stream()
                    .sorted(Comparator.comparing(Orders::getOrderDate, Comparator.nullsLast(Comparator.reverseOrder())))
                    .collect(Collectors.toList());

            for (Orders o : sortedOrders) {
                if (!seeAll && (o.getCustomerId() == null || !o.getCustomerId().getCustomerId().equals(cusId))) {
                    continue;
                }
                if (!firstO) sb.append(",");
                firstO = false;

                Payments pay = paymentByOrder.get(o.getOrderId());
                String payLabel = (pay != null && pay.getPaymentProvider() != null && !pay.getPaymentProvider().isBlank())
                        ? pay.getPaymentProvider()
                        : (pay != null && pay.getPaymentMethodId() != null ? safe(pay.getPaymentMethodId().getMethodName()) : "COD");
                if (payLabel.isEmpty()) payLabel = "COD";
                boolean isPaid = "Completed".equalsIgnoreCase(o.getOrderStatus())
                        || (pay != null && "Paid".equalsIgnoreCase(pay.getPaymentStatus()));

                List<OrderDetails> ods = detailsByOrder.getOrDefault(o.getOrderId(), Collections.emptyList());
                sb.append("{")
                  .append("\"id\":").append(jstr(o.getOrderId())).append(",")
                  .append("\"total\":").append(o.getTotalAmount() != null ? o.getTotalAmount().longValue() : 0L).append(",")
                  .append("\"discount\":").append(o.getDiscountAmount() != null ? o.getDiscountAmount().longValue() : 0L).append(",")
                  .append("\"status\":").append(jstr(o.getOrderStatus() != null ? o.getOrderStatus() : "Pending")).append(",")
                  .append("\"pay\":").append(jstr(payLabel)).append(",")
                  .append("\"paid\":").append(isPaid).append(",")
                  .append("\"day\":").append(jstr(o.getOrderDate() != null ? df.format(o.getOrderDate()) : "")).append(",")
                  .append("\"customer\":").append(jstr(o.getCustomerId() != null ? o.getCustomerId().getCustomerFullName() : "Khách hàng")).append(",")
                  .append("\"address\":").append(jstr(o.getOrderAddress() != null ? o.getOrderAddress() : "")).append(",")
                  .append("\"voucher\":").append(jstr(o.getDiscountId() != null ? o.getDiscountId().getDiscountCode() : "")).append(",")
                  .append("\"items\":[");

                boolean firstOd = true;
                for (OrderDetails od : ods) {
                    if (od.getProductId() == null) continue;
                    if (!firstOd) sb.append(",");
                    firstOd = false;
                    int itemSeq = prodCodeToSeq.getOrDefault(od.getProductId().getProductId(), 1);
                    sb.append("{")
                      .append("\"id\":").append(itemSeq).append(",")
                      .append("\"code\":").append(jstr(od.getProductId().getProductId())).append(",")
                      .append("\"name\":").append(jstr(od.getProductId().getProductName())).append(",")
                      .append("\"variant\":\"Chính hãng\",")
                      .append("\"qty\":").append(od.getQuantity()).append(",")
                      .append("\"price\":").append(od.getPrice() != null ? od.getPrice().longValue() : 0L)
                      .append("}");
                }
                sb.append("]}");
            }
        }
        sb.append("]");

        sb.append("}");
        return sb.toString();
    }

    // ==================== 2. CREATE ORDER -> SQL SERVER (Orders + OrderDetails + Payments + Inventory) ====================

    private void handleCreateOrder(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Accounts logged = resolveLiveSessionAccount(req);
        if (logged == null) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            resp.getWriter().write("{\"ok\":false,\"error\":\"Vui lòng đăng nhập để đặt hàng.\"}");
            return;
        }

        String address = safe(req.getParameter("address"));
        String method = safe(req.getParameter("method"));
        String voucherCode = safe(req.getParameter("voucherCode")).toUpperCase();
        String itemsParam = safe(req.getParameter("items")); // format: PRD001:1,PRD002:2

        if (address.isEmpty()) address = "Nhận tại cửa hàng TechZone";
        if (itemsParam.isEmpty()) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"ok\":false,\"error\":\"Giỏ hàng trống.\"}");
            return;
        }

        try {
            // Resolve Customer (use logged customer, or fallback to first customer if Admin is testing checkout)
            Customers customer = logged.getCustomerId();
            if (customer == null) {
                List<Customers> allCus = customersFacade.findAll();
                if (allCus.isEmpty()) {
                    resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    resp.getWriter().write("{\"ok\":false,\"error\":\"Chưa có hồ sơ khách hàng để gán đơn.\"}");
                    return;
                }
                customer = allCus.get(0);
            }

            // Parse & validate items against real SQL Server Products & Inventory
            Map<Products, Integer> orderLines = new LinkedHashMap<>();
            BigDecimal subTotal = BigDecimal.ZERO;

            for (String token : itemsParam.split(",")) {
                String[] kv = token.trim().split(":");
                if (kv.length != 2) continue;
                Products prod = productsFacade.find(kv[0].trim());
                int qty = Integer.parseInt(kv[1].trim());
                if (prod == null || !prod.getActive() || qty <= 0) continue;

                Inventory inv = findInventoryByProduct(prod.getProductId());
                int avail = inv != null ? Math.max(0, inv.getInStock() - inv.getReservedStock()) : 0;
                if (inv != null && qty > avail) {
                    resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    resp.getWriter().write("{\"ok\":false,\"error\":" + jstr("Sản phẩm " + prod.getProductName() + " chỉ còn " + avail + " trong kho.") + "}");
                    return;
                }
                orderLines.put(prod, qty);
                if (prod.getSellingPrice() != null) {
                    subTotal = subTotal.add(prod.getSellingPrice().multiply(BigDecimal.valueOf(qty)));
                }
            }

            if (orderLines.isEmpty()) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().write("{\"ok\":false,\"error\":\"Không tìm thấy sản phẩm hợp lệ trong CSDL.\"}");
                return;
            }

            // Validate & apply Discount from SQL Server
            Discounts applied = null;
            BigDecimal discountAmt = BigDecimal.ZERO;
            if (!voucherCode.isEmpty()) {
                Date now = new Date();
                for (Discounts d : discountsFacade.findAll()) {
                    if (d.getActive() && d.getDiscountCode() != null && d.getDiscountCode().equalsIgnoreCase(voucherCode)
                            && d.getUsedCount() < d.getUsageLimit()
                            && (d.getStartDate() == null || !now.before(d.getStartDate()))
                            && (d.getEndDate() == null || !now.after(d.getEndDate()))
                            && (d.getMinOrderAmount() == null || subTotal.compareTo(d.getMinOrderAmount()) >= 0)) {
                        applied = d;
                        break;
                    }
                }
                if (applied != null) {
                    if (("PERCENT".equalsIgnoreCase(applied.getDiscountType()) || "ACCESSORY_BUNDLE".equalsIgnoreCase(applied.getDiscountType()))
                            && applied.getDiscountPercent() != null) {
                        discountAmt = subTotal.multiply(applied.getDiscountPercent())
                                .divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP);
                        if (applied.getMaxDiscountAmount() != null && applied.getMaxDiscountAmount().compareTo(BigDecimal.ZERO) > 0) {
                            discountAmt = discountAmt.min(applied.getMaxDiscountAmount());
                        }
                    } else if (applied.getDiscountAmount() != null) {
                        discountAmt = applied.getDiscountAmount();
                    }
                    discountAmt = discountAmt.min(subTotal);
                }
            }

            BigDecimal grandTotal = subTotal.subtract(discountAmt).max(BigDecimal.ZERO);
            String suffix = String.format("%06d", System.currentTimeMillis() % 1000000L);
            String orderId = "ORD" + suffix;

            Orders order = new Orders();
            order.setOrderId(orderId);
            order.setOrderDate(new Date());
            order.setOrderAddress(address.length() > 255 ? address.substring(0, 255) : address);
            order.setOrderType("Online");
            order.setOrderStatus("Pending");
            order.setSubTotal(subTotal);
            order.setDiscountAmount(discountAmt);
            order.setTotalAmount(grandTotal);
            order.setCustomerId(customer);
            order.setDiscountId(applied);
            ordersFacade.create(order);

            int idx = 1;
            for (Map.Entry<Products, Integer> entry : orderLines.entrySet()) {
                Products p = entry.getKey();
                int qty = entry.getValue();

                OrderDetails od = new OrderDetails();
                od.setOrderDetailId("OD" + suffix + String.format("%02d", idx++));
                od.setOrderId(order);
                od.setProductId(p);
                od.setQuantity(qty);
                od.setPrice(p.getSellingPrice() != null ? p.getSellingPrice() : BigDecimal.ZERO);
                orderDetailsFacade.create(od);

                // Deduct real stock in Inventory
                Inventory inv = findInventoryByProduct(p.getProductId());
                if (inv != null) {
                    inv.setInStock(Math.max(0, inv.getInStock() - qty));
                    inv.setUpdatedAt(new Date());
                    inventoryFacade.edit(inv);
                }
            }

            if (applied != null) {
                applied.setUsedCount(applied.getUsedCount() + 1);
                discountsFacade.edit(applied);
            }

            // Create Payment record if PaymentMethods exists
            List<PaymentMethods> pms = paymentMethodsFacade.findAll();
            if (!pms.isEmpty()) {
                PaymentMethods pm = pms.get(0);
                for (PaymentMethods cand : pms) {
                    if (cand.getIsActive() && cand.getMethodName() != null
                            && ((method.contains("Ví") && !cand.getMethodName().toLowerCase().contains("cod"))
                                || (!method.contains("Ví") && cand.getMethodName().toLowerCase().contains("cod")))) {
                        pm = cand;
                        break;
                    }
                }
                Payments pay = new Payments();
                pay.setPaymentId("PM" + suffix);
                pay.setOrderId(order);
                pay.setPaymentMethodId(pm);
                pay.setPaymentAmount(grandTotal);
                pay.setPaymentStatus(method.contains("Ví") ? "Paid" : "Unpaid");
                pay.setPaymentDate(new Date());
                pay.setTransactionCode("TX" + suffix);
                pay.setPaymentProvider(method.isEmpty() ? "COD" : method);
                paymentsFacade.create(pay);
            }

            resp.getWriter().write("{\"ok\":true,\"orderId\":" + jstr(orderId)
                    + ",\"total\":" + grandTotal.longValue()
                    + ",\"discount\":" + discountAmt.longValue() + "}");
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write("{\"ok\":false,\"error\":" + jstr("Lỗi lưu đơn hàng: " + e.getMessage()) + "}");
        }
    }

    // ==================== 3. UPDATE ORDER STATUS -> SQL SERVER ====================

    private void handleUpdateOrderStatus(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Accounts logged = resolveLiveSessionAccount(req);
        if (logged == null) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            resp.getWriter().write("{\"ok\":false,\"error\":\"Chưa đăng nhập.\"}");
            return;
        }
        String orderId = safe(req.getParameter("orderId"));
        String nextStatus = safe(req.getParameter("status"));
        if (orderId.isEmpty() || nextStatus.isEmpty()) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"ok\":false,\"error\":\"Thiếu mã đơn hoặc trạng thái.\"}");
            return;
        }

        Orders o = ordersFacade.find(orderId);
        if (o == null) {
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
            resp.getWriter().write("{\"ok\":false,\"error\":\"Không tìm thấy đơn hàng.\"}");
            return;
        }

        boolean isStaffOrAdmin = logged.getAdminId() != null || logged.getEmployeeId() != null;
        if (!isStaffOrAdmin) {
            String myCusId = logged.getCustomerId() != null ? logged.getCustomerId().getCustomerId() : "";
            String orderCusId = o.getCustomerId() != null ? o.getCustomerId().getCustomerId() : "";
            if (!myCusId.equals(orderCusId) || (!"Cancelled".equalsIgnoreCase(nextStatus) && !"Completed".equalsIgnoreCase(nextStatus))) {
                resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
                resp.getWriter().write("{\"ok\":false,\"error\":\"Không có quyền cập nhật trạng thái đơn này.\"}");
                return;
            }
        }

        String oldStatus = o.getOrderStatus() != null ? o.getOrderStatus() : "";
        o.setOrderStatus(nextStatus);
        if (logged.getEmployeeId() != null) {
            o.setEmployeeId(logged.getEmployeeId());
        }
        ordersFacade.edit(o);

        // Sync Payment status when order completes or cancels
        for (Payments pay : paymentsFacade.findAll()) {
            if (pay.getOrderId() != null && orderId.equals(pay.getOrderId().getOrderId())) {
                if ("Completed".equalsIgnoreCase(nextStatus) && !"Paid".equalsIgnoreCase(pay.getPaymentStatus())) {
                    pay.setPaymentStatus("Paid");
                    paymentsFacade.edit(pay);
                } else if ("Cancelled".equalsIgnoreCase(nextStatus) && "Paid".equalsIgnoreCase(pay.getPaymentStatus())) {
                    pay.setPaymentStatus("Refunded");
                    paymentsFacade.edit(pay);
                }
            }
        }

        // If cancelling from non-cancelled state, restore Inventory stock
        if ("Cancelled".equalsIgnoreCase(nextStatus) && !"Cancelled".equalsIgnoreCase(oldStatus)) {
            for (OrderDetails od : orderDetailsFacade.findAll()) {
                if (od.getOrderId() != null && orderId.equals(od.getOrderId().getOrderId()) && od.getProductId() != null) {
                    Inventory inv = findInventoryByProduct(od.getProductId().getProductId());
                    if (inv != null) {
                        inv.setInStock(inv.getInStock() + od.getQuantity());
                        inv.setUpdatedAt(new Date());
                        inventoryFacade.edit(inv);
                    }
                }
            }
        }

        resp.getWriter().write("{\"ok\":true,\"orderId\":" + jstr(orderId) + ",\"status\":" + jstr(nextStatus) + "}");
    }

    // ==================== 4. UPDATE CUSTOMER PROFILE -> SQL SERVER ====================

    private void handleUpdateProfile(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Accounts logged = resolveLiveSessionAccount(req);
        if (logged == null) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            resp.getWriter().write("{\"ok\":false,\"error\":\"Chưa đăng nhập.\"}");
            return;
        }
        String name = safe(req.getParameter("name"));
        String email = safe(req.getParameter("email"));
        String phone = safe(req.getParameter("phone"));
        String address = safe(req.getParameter("address"));

        try {
            if (logged.getCustomerId() != null) {
                Customers cus = customersFacade.find(logged.getCustomerId().getCustomerId());
                if (cus != null) {
                    if (!name.isEmpty()) cus.setCustomerFullName(name);
                    if (!email.isEmpty()) cus.setCustomerEmail(email);
                    if (!phone.isEmpty() && phone.length() <= 15) cus.setCustomerPhone(phone);
                    if (!address.isEmpty()) cus.setCustomerAddress(address);
                    customersFacade.edit(cus);
                }
            }
            resp.getWriter().write("{\"ok\":true}");
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write("{\"ok\":false,\"error\":" + jstr("Lỗi cập nhật hồ sơ: " + e.getMessage()) + "}");
        }
    }

    // ==================== HELPERS ====================

    private Accounts resolveLiveSessionAccount(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        Accounts logged = session != null ? (Accounts) session.getAttribute("loggedUser") : null;
        if (logged != null && logged.getAccountId() != null) {
            Accounts fresh = accountsFacade.find(logged.getAccountId());
            if (fresh == null || !fresh.getActive()) {
                session.invalidate();
                return null;
            }
            session.setAttribute("loggedUser", fresh);
            return fresh;
        }
        return logged;
    }

    private Inventory findInventoryByProduct(String productId) {
        for (Inventory inv : inventoryFacade.findAll()) {
            if (inv.getProductId() != null && productId.equals(inv.getProductId().getProductId())) {
                return inv;
            }
        }
        return null;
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
