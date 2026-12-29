package com.TechZoneStore.filters;

import com.TechZoneStore.ebeans.*;
import com.TechZoneStore.mbeans.AdminBannerMB;
import com.TechZoneStore.sbeans.*;
import jakarta.ejb.EJB;
import jakarta.annotation.Resource;
import jakarta.transaction.UserTransaction;
import jakarta.transaction.Status;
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
    @EJB private PaymentDetailsFacadeLocal paymentDetailsFacade;
    @EJB private MockPaymentService mockPaymentService;
    @EJB private SavedVoucherService savedVoucherService;
    @Resource private UserTransaction transaction;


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
        if ("/cards".equals(path)) {
            handleCards(req, resp);
            return;
        }
        if ("/vouchers".equals(path)) {
            handleSavedVoucher(req, resp);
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

        // Payment instruments are read only for the authenticated customer, not from browser storage.
        List<MockCard> myCards = Collections.emptyList();
        List<MockTransaction> myTransactions = Collections.emptyList();
        boolean mockPaymentReady = false;
        if (logged != null && logged.getCustomerId() != null) {
            try {
                mockPaymentReady = mockPaymentService.ready() && choosePaymentMethod(true)!=null;
                myCards = mockPaymentService.cards(logged.getAccountId());
                myTransactions = mockPaymentService.transactions(logged.getAccountId());
            } catch (Exception ex) {
                mockPaymentReady = false;
                myCards = Collections.emptyList();
                myTransactions = Collections.emptyList();
                log("Mock payment tables unavailable; execute 003_TechZoneStore_Upgrade.sql.", ex);
            }
        }
        sb.append(",\"mockPaymentReady\":").append(mockPaymentReady);
        sb.append(",\"cards\":[");
        boolean firstCard = true;
        for (MockCard card : myCards) {
            if (!firstCard) sb.append(",");
            firstCard = false;
            sb.append("{\"id\":").append(jstr(card.getId()))
              .append(",\"name\":").append(jstr(card.getBank()))
              .append(",\"holder\":").append(jstr(card.getHolder()))
              .append(",\"last\":").append(jstr(card.getLast4()))
              .append(",\"expiry\":").append(jstr(card.getExpiry()))
              .append(",\"balance\":").append(card.getBalance())
              .append(",\"def\":").append(card.isPreferred()).append("}");
        }
        sb.append("],\"transactions\":[");
        SimpleDateFormat transactionDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        boolean firstTx = true;
        for (MockTransaction tx : myTransactions) {
            if (!firstTx) sb.append(",");
            firstTx = false;
            String type = switch (tx.getKind()) {
                case "PAYMENT" -> "Thanh toán";
                case "REFUND" -> "Hoàn tiền";
                default -> tx.getAmount() == 0 ? "Liên kết thẻ" : "Nạp tiền";
            };
            sb.append("{\"id\":").append(jstr(tx.getId()))
              .append(",\"kind\":").append(jstr(tx.getKind()))
              .append(",\"type\":").append(jstr(type))
              .append(",\"amount\":").append(tx.getAmount())
              .append(",\"before\":").append(tx.getBalanceBefore())
              .append(",\"after\":").append(tx.getBalanceAfter())
              .append(",\"cardId\":").append(jstr(tx.getCardId()))
              .append(",\"order\":").append(jstr(tx.getOrderId()))
              .append(",\"day\":").append(jstr(transactionDate.format(tx.getCreatedAt())))
              .append("}");
        }
        sb.append("]");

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
        for (Products p : productsFacade.findAll().stream().sorted(Comparator.comparing(Products::getProductId)).collect(Collectors.toList())) {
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
            int tile = isAccessory && !img.startsWith("http") ? accessoryTile(p, catName) : -1;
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
              .append("\"variants\":[\"Bản tiêu chuẩn\"],")
              .append("\"tile\":").append(tile).append(",")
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

        // Saved vouchers belong only to the authenticated customer.
        List<String> savedCodes=Collections.emptyList();
        boolean voucherReady=false;
        if(logged!=null && logged.getCustomerId()!=null){
            try{savedCodes=savedVoucherService.savedCodes(logged.getAccountId()); voucherReady=true;}
            catch(Exception e){log("Saved voucher table unavailable; install migration 003.",e);}
        }
        sb.append(",\"voucherReady\":").append(voucherReady)
          .append(",\"savedVouchers\":").append(stringArray(savedCodes));

        // 1E. Live active vouchers from SQL Server
        Date now = new Date();
        sb.append(",\"vouchers\":[");
        boolean firstV = true;
        for (Discounts d : discountsFacade.findAll()) {
            if (!SavedVoucherService.available(d,now)) continue;
            if (!firstV) sb.append(",");
            firstV = false;

            long minOrder = d.getMinOrderAmount() != null ? d.getMinOrderAmount().longValue() : 0L;
            long amount = d.getDiscountAmount() != null ? d.getDiscountAmount().longValue() : 0L;
            double percent = d.getDiscountPercent() != null ? d.getDiscountPercent().doubleValue() : 0.0;
            long maxDisc = d.getMaxDiscountAmount() != null ? d.getMaxDiscountAmount().longValue() : 0L;
            sb.append("{")
              .append("\"code\":").append(jstr(safe(d.getDiscountCode()).toUpperCase(Locale.ROOT))).append(",")
              .append("\"type\":").append(jstr(d.getDiscountType())).append(",")
              .append("\"percent\":").append(percent).append(",")
              .append("\"amount\":").append(amount).append(",")
              .append("\"maxDiscount\":").append(maxDisc).append(",")
              .append("\"min\":").append(minOrder).append(",")
              .append("\"usedCount\":").append(d.getUsedCount()).append(",")
              .append("\"usageLimit\":").append(d.getUsageLimit()).append(",")
              .append("\"text\":").append(jstr(d.getDiscountDescription()))
              .append("}");
        }
        sb.append("]");

        // 1F. Live orders + OrderDetails from SQL Server
        SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd");
        List<OrderDetails> allDetails = orderDetailsFacade.findAll();
        Map<String, List<OrderDetails>> detailsByOrder = allDetails.stream()
                .filter(d -> d.getOrderId() != null)
                .collect(Collectors.groupingBy(d -> d.getOrderId().getOrderId()));

        Map<String, Payments> paymentByOrder = new HashMap<>();
        if (logged != null) {
            for (Payments pay : paymentsFacade.findAll()) {
                if (pay.getOrderId()!=null) paymentByOrder.put(pay.getOrderId().getOrderId(), pay);
            }
        }
        Map<String, MockTransaction> myPaidOrders = new HashMap<>();
        for (MockTransaction tx : myTransactions) {
            if ("PAYMENT".equals(tx.getKind()) && tx.getOrderId()!=null) myPaidOrders.put(tx.getOrderId(),tx);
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

                List<OrderDetails> ods = detailsByOrder.getOrDefault(o.getOrderId(), Collections.emptyList());
                Payments pay = paymentByOrder.get(o.getOrderId());
                MockTransaction ledger = myPaidOrders.get(o.getOrderId());
                String provider = pay!=null && !safe(pay.getPaymentProvider()).isEmpty() ? pay.getPaymentProvider() : "COD";
                boolean paid = pay!=null ? "Paid".equalsIgnoreCase(pay.getPaymentStatus()) : "Completed".equalsIgnoreCase(o.getOrderStatus());
                boolean refunded = pay!=null && "Refunded".equalsIgnoreCase(pay.getPaymentStatus());
                sb.append("{")
                  .append("\"id\":").append(jstr(o.getOrderId())).append(",")
                  .append("\"total\":").append(o.getTotalAmount() != null ? o.getTotalAmount().longValue() : 0L).append(",")
                  .append("\"discount\":").append(o.getDiscountAmount() != null ? o.getDiscountAmount().longValue() : 0L).append(",")
                  .append("\"status\":").append(jstr(o.getOrderStatus() != null ? o.getOrderStatus() : "Pending")).append(",")
                  .append("\"pay\":").append(jstr(provider)).append(",")
                  .append("\"paid\":").append(paid).append(",")
                  .append("\"refund\":").append(refunded).append(",")
                  .append("\"cardId\":").append(jstr(ledger!=null ? ledger.getCardId() : "")).append(",")
                  .append("\"transaction\":").append(jstr(ledger!=null ? ledger.getId() : (pay!=null ? pay.getTransactionCode() : ""))).append(",")
                  .append("\"before\":").append(ledger!=null ? ledger.getBalanceBefore() : 0).append(",")
                  .append("\"after\":").append(ledger!=null ? ledger.getBalanceAfter() : 0).append(",")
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
                    int itemSeq = prodCodeToSeq.getOrDefault(od.getProductId().getProductId(), -1);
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
        if (logged == null || logged.getCustomerId() == null) {
            writeError(resp,HttpServletResponse.SC_UNAUTHORIZED,"Vui lòng đăng nhập bằng tài khoản khách hàng.");
            return;
        }
        String address = safe(req.getParameter("address"));
        String method = safe(req.getParameter("method"));
        String voucherCode = safe(req.getParameter("voucherCode")).toUpperCase(Locale.ROOT);
        String itemsParam = safe(req.getParameter("items"));
        boolean isCard = "MOCK_CARD".equals(method);
        if (!isCard && !"COD".equals(method)) { writeError(resp,400,"Phương thức thanh toán không hợp lệ."); return; }
        if (address.isEmpty() || itemsParam.isEmpty()) { writeError(resp,400,"Vui lòng chọn địa chỉ và sản phẩm."); return; }
        try {
            transaction.begin();
            Customers customer = logged.getCustomerId();
            String account = logged.getAccountId();
            mockPaymentService.lockOwner(account);
            String requestId = isCard ? MockPaymentService.validateRequest(req.getParameter("requestId")) : null;
            if (isCard) {
                MockTransaction previous = mockPaymentService.findRequest(account, requestId);
                if (previous != null) {
                    if (!"PAYMENT".equals(previous.getKind()) || previous.getOrderId()==null)
                        throw new MockPaymentService.Problem("Mã yêu cầu đã được sử dụng.");
                    Orders existing = ordersFacade.find(previous.getOrderId());
                    if (existing == null || existing.getCustomerId()==null
                            || !customer.getCustomerId().equals(existing.getCustomerId().getCustomerId()))
                        throw new MockPaymentService.Problem("Không tìm thấy đơn đã thanh toán.");
                    transaction.commit();
                    respondOrder(resp, existing.getOrderId(), existing.getTotalAmount(), existing.getDiscountAmount());
                    return;
                }
            }

            Map<String,Integer> quantities = new TreeMap<>();
            for (String token : itemsParam.split(",")) {
                String[] kv=token.trim().split(":");
                if(kv.length!=2) throw new MockPaymentService.Problem("Dữ liệu giỏ hàng không hợp lệ.");
                int qty=Integer.parseInt(kv[1].trim());
                if(qty<=0 || qty>10000) throw new MockPaymentService.Problem("Số lượng không hợp lệ.");
                quantities.merge(kv[0].trim(),qty,Math::addExact);
            }
            Map<Products,Integer> orderLines=new LinkedHashMap<>();
            Map<String,Inventory> lockedInventory=new HashMap<>();
            BigDecimal subTotal=BigDecimal.ZERO;
            for(Map.Entry<String,Integer> entry:quantities.entrySet()){
                Products prod=productsFacade.find(entry.getKey());
                if(prod==null || !prod.getActive() || prod.getSellingPrice()==null || prod.getSellingPrice().signum()<0)
                    throw new MockPaymentService.Problem("Sản phẩm không còn khả dụng.");
                Inventory inv=findInventoryByProduct(prod.getProductId());
                inv=inv==null?null:mockPaymentService.lockInventory(inv.getInventoryId());
                int avail=inv==null?0:Math.max(0,inv.getInStock()-inv.getReservedStock());
                int qty=entry.getValue();
                if(qty>avail) throw new MockPaymentService.Problem("Sản phẩm "+prod.getProductName()+" chỉ còn "+avail+" trong kho.");
                lockedInventory.put(prod.getProductId(),inv);
                orderLines.put(prod,qty);
                subTotal=subTotal.add(prod.getSellingPrice().multiply(BigDecimal.valueOf(qty)));
            }
            if(orderLines.isEmpty()) throw new MockPaymentService.Problem("Giỏ hàng trống.");

            Discounts applied=null;
            BigDecimal discountAmt=BigDecimal.ZERO;
            if(!voucherCode.isEmpty()){
                Date now=new Date();
                for(Discounts candidate:discountsFacade.findAll()){
                    if(!voucherCode.equalsIgnoreCase(safe(candidate.getDiscountCode()))) continue;
                    Discounts d=mockPaymentService.lockDiscount(candidate.getDiscountId());
                    if(SavedVoucherService.available(d,now)
                           && (d.getMinOrderAmount()==null || subTotal.compareTo(d.getMinOrderAmount())>=0)) applied=d;
                    break;
                }
                if(applied==null) throw new MockPaymentService.Problem("Voucher không còn hợp lệ. Vui lòng cập nhật giỏ hàng.");
                if(("PERCENT".equalsIgnoreCase(applied.getDiscountType()) || "ACCESSORY_BUNDLE".equalsIgnoreCase(applied.getDiscountType()))
                       && applied.getDiscountPercent()!=null){
                    discountAmt=subTotal.multiply(applied.getDiscountPercent()).divide(BigDecimal.valueOf(100),0,RoundingMode.HALF_UP);
                    if(applied.getMaxDiscountAmount()!=null && applied.getMaxDiscountAmount().signum()>0) discountAmt=discountAmt.min(applied.getMaxDiscountAmount());
                } else if(applied.getDiscountAmount()!=null) discountAmt=applied.getDiscountAmount();
                discountAmt=discountAmt.max(BigDecimal.ZERO).min(subTotal);
            }
            BigDecimal grandTotal=subTotal.subtract(discountAmt).max(BigDecimal.ZERO);
            if((isCard || !safe(req.getParameter("expectedTotal")).isEmpty()) && grandTotal.compareTo(new BigDecimal(safe(req.getParameter("expectedTotal"))))!=0)
                throw new MockPaymentService.Problem("Tổng tiền đã thay đổi. Vui lòng kiểm tra lại giá và voucher.");
            String suffix;
            do { suffix=UUID.randomUUID().toString().replace("-","").substring(0,12).toUpperCase(Locale.ROOT); }
            while (ordersFacade.find("ORD"+suffix)!=null);
            String orderId="ORD"+suffix;
            PaymentMethods pm=choosePaymentMethod(isCard);
            if(pm==null) throw new MockPaymentService.Problem("Phương thức thanh toán chưa được cấu hình. Hãy chạy SQL 003_TechZoneStore_Upgrade.sql.");
            MockTransaction debit=null;
            if(isCard){
                long topup=MockPaymentService.parseAmount(req.getParameter("topup"),true);
                debit=mockPaymentService.checkout(account,safe(req.getParameter("cardId")),
                    req.getParameter("cardNumber"),req.getParameter("bank"),req.getParameter("holder"),req.getParameter("expiry"),
                    topup,grandTotal.longValueExact(),requestId,orderId);
            }
            Orders order=new Orders();
            order.setOrderId(orderId);
            order.setOrderDate(new Date());
            order.setOrderAddress(address.length()>255?address.substring(0,255):address);
            order.setOrderType("Online");
            order.setOrderStatus("Pending");
            order.setSubTotal(subTotal);
            order.setDiscountAmount(discountAmt);
            order.setTotalAmount(grandTotal);
            order.setCustomerId(customer);
            order.setDiscountId(applied);
            ordersFacade.create(order);
            int idx=1;
            for(Map.Entry<Products,Integer> entry:orderLines.entrySet()){
                Products prod=entry.getKey(); int qty=entry.getValue();
                OrderDetails od=new OrderDetails();
                od.setOrderDetailId("OD"+suffix+String.format("%03d",idx++));
                od.setOrderId(order);
                od.setProductId(prod);
                od.setQuantity(qty);
                od.setPrice(prod.getSellingPrice());
                orderDetailsFacade.create(od);
                Inventory inv=lockedInventory.get(prod.getProductId());
                inv.setInStock(inv.getInStock()-qty);
                inv.setUpdatedAt(new Date());
                inventoryFacade.edit(inv);
            }
            if(applied!=null){applied.setUsedCount(applied.getUsedCount()+1);discountsFacade.edit(applied);}
            if(pm!=null){
                Payments pay=new Payments();
                pay.setPaymentId("PM"+suffix);
                pay.setOrderId(order);
                pay.setPaymentMethodId(pm);
                pay.setPaymentAmount(grandTotal);
                pay.setPaymentStatus(isCard?"Paid":"Unpaid");
                pay.setPaymentDate(isCard?new Date():null);
                pay.setTransactionCode(isCard?debit.getId():"TX"+suffix);
                pay.setPaymentProvider(isCard?MockPaymentService.PROVIDER:"COD");
                paymentsFacade.create(pay);
                if(isCard){
                    MockCard card=mockPaymentService.cardForReceipt(account,debit.getCardId());
                    PaymentDetails detail=new PaymentDetails();
                    detail.setPaymentDetailId("PD"+suffix);
                    detail.setPaymentId(pay);
                    detail.setCardholderName(card.getHolder());
                    detail.setCardLastFour(card.getLast4());
                    detail.setCardBrand("TechZone Mock");
                    detail.setCardType("SIMULATED");
                    detail.setBankName(card.getBank());
                    detail.setPaymentToken(card.getId());
                    paymentDetailsFacade.create(detail);
                }
            }
            transaction.commit();
            respondOrder(resp, orderId, grandTotal, discountAmt);
        } catch(MockPaymentService.Problem ex){
            writeError(resp,400,ex.getMessage());
        } catch(NumberFormatException | ArithmeticException ex){
            writeError(resp,400,"Số tiền hoặc số lượng không hợp lệ.");
        } catch(Exception ex){
            log("Order/payment transaction failed",ex);
            writeError(resp,500,"Không thể lưu đơn hàng. Hãy kiểm tra GlassFish Server log và SQL 003_TechZoneStore_Upgrade.sql.");
        } finally { rollbackIfActive(); }
    }

    private PaymentMethods choosePaymentMethod(boolean mock){
        // The exported TechZone schema already has PM_CARD and PM_COD.
        PaymentMethods configured=paymentMethodsFacade.find(mock?"PM_CARD":"PM_COD");
        if(configured!=null && configured.getIsActive())return configured;
        for(PaymentMethods pm:paymentMethodsFacade.findAll()){
            if(!pm.getIsActive()) continue;
            String name=safe(pm.getMethodName());
            if(mock && MockPaymentService.PROVIDER.equalsIgnoreCase(name)) return pm;
            if(!mock && (name.toLowerCase(Locale.ROOT).contains("cod") || name.toLowerCase(Locale.ROOT).contains("cash")
                    || name.toLowerCase(Locale.ROOT).contains("nhận hàng") || name.toLowerCase(Locale.ROOT).contains("tiền mặt"))) return pm;
        }
        return null;
    }

    private void respondOrder(HttpServletResponse resp,String orderId,BigDecimal total,BigDecimal discount) throws IOException {
        resp.getWriter().write("{\"ok\":true,\"orderId\":"+jstr(orderId)+",\"total\":"+total.longValue()+",\"discount\":"+(discount!=null?discount.longValue():0)+"}");
    }

    private String stringArray(List<String> values) {
        return values.stream().map(this::jstr).collect(Collectors.joining(",","[","]"));
    }

    private void handleSavedVoucher(HttpServletRequest req,HttpServletResponse resp) throws IOException {
        Accounts logged=resolveLiveSessionAccount(req);
        if(logged==null || logged.getCustomerId()==null){writeError(resp,401,"Vui lòng đăng nhập bằng tài khoản khách hàng.");return;}
        String action=safe(req.getParameter("action"));
        if(!"save".equals(action) && !"remove".equals(action)){writeError(resp,400,"Thao tác không hợp lệ.");return;}
        try{
            List<String> codes=savedVoucherService.change(logged.getAccountId(),req.getParameter("code"),"save".equals(action));
            resp.getWriter().write("{\"ok\":true,\"savedVouchers\":"+stringArray(codes)+"}");
        }catch(MockPaymentService.Problem e){writeError(resp,400,e.getMessage());}
        catch(Exception e){log("Saved voucher operation failed",e);writeError(resp,500,"Không thể lưu voucher. Kiểm tra script SQL 003_TechZoneStore_Upgrade.sql.");}
    }

    private void handleCards(HttpServletRequest req,HttpServletResponse resp) throws IOException {
        Accounts logged=resolveLiveSessionAccount(req);
        if(logged==null || logged.getCustomerId()==null){writeError(resp,401,"Vui lòng đăng nhập bằng tài khoản khách hàng.");return;}
        try {
            String account=logged.getAccountId(), action=safe(req.getParameter("action")), cardId=safe(req.getParameter("cardId"));
            switch(action) {
                case "add" -> mockPaymentService.addCard(account,req.getParameter("cardNumber"),req.getParameter("bank"),
                    req.getParameter("holder"),req.getParameter("expiry"),
                    MockPaymentService.parseAmount(req.getParameter("topup"),true),req.getParameter("requestId"));
                case "topup" -> mockPaymentService.topUp(account,cardId,MockPaymentService.parseAmount(req.getParameter("topup"),false),req.getParameter("requestId"));
                case "default" -> mockPaymentService.setDefault(account,cardId);
                case "remove" -> mockPaymentService.unlink(account,cardId);
                default -> {writeError(resp,400,"Thao tác không hợp lệ.");return;}
            }
            resp.getWriter().write("{\"ok\":true}");
        } catch(MockPaymentService.Problem ex){
            writeError(resp,400,ex.getMessage());
        } catch(Exception ex){
            log("Mock card operation failed",ex);
            writeError(resp,500,"Không thể cập nhật thẻ. Hãy chạy script SQL 003_TechZoneStore_Upgrade.sql trong database TechZoneStore, rồi thử lại.");
        }
    }

    private void writeError(HttpServletResponse resp,int code,String message) throws IOException {
        resp.setStatus(code);
        resp.getWriter().write("{\"ok\":false,\"error\":"+jstr(message)+"}");
    }
    private void rollbackIfActive(){
        try { int status=transaction.getStatus(); if(status==Status.STATUS_ACTIVE || status==Status.STATUS_MARKED_ROLLBACK) transaction.rollback(); }
        catch(Exception ex){log("Transaction rollback failed",ex);}
    }

    // ==================== 3. UPDATE ORDER STATUS -> SQL SERVER ====================

    private void handleUpdateOrderStatus(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Accounts logged=resolveLiveSessionAccount(req);
        if(logged==null){writeError(resp,401,"Chưa đăng nhập.");return;}
        String orderId=safe(req.getParameter("orderId")), next=safe(req.getParameter("status"));
        try{
            transaction.begin();
            Orders o=mockPaymentService.lockOrder(orderId);
            if(o==null){writeError(resp,404,"Không tìm thấy đơn hàng.");return;}
            boolean staff=logged.getEmployeeId()!=null || logged.getAdminId()!=null;
            boolean owner=logged.getCustomerId()!=null && o.getCustomerId()!=null &&
                logged.getCustomerId().getCustomerId().equals(o.getCustomerId().getCustomerId());
            if(!owner && !staff){writeError(resp,403,"Không có quyền với đơn hàng này.");return;}
            String old=safe(o.getOrderStatus());
            if(old.equals(next)){
                transaction.commit();
                resp.getWriter().write("{\"ok\":true}");
                return;
            }
            boolean allowed = ("Pending".equals(old) && "Cancelled".equals(next)) ||
                ("Delivering".equals(old) && "Completed".equals(next)) ||
                (staff && "Pending".equals(old) && "Awaiting Dispatch".equals(next)) ||
                (staff && "Awaiting Dispatch".equals(old) && "Delivering".equals(next));
            if(!allowed){writeError(resp,400,"Chuyển trạng thái không hợp lệ.");return;}
            Payments payment=null;
            for(Payments p:paymentsFacade.findAll()) if(p.getOrderId()!=null && orderId.equals(p.getOrderId().getOrderId())){payment=p;break;}
            if("Cancelled".equals(next)){
                if(payment!=null && MockPaymentService.PROVIDER.equals(payment.getPaymentProvider()) && "Paid".equalsIgnoreCase(payment.getPaymentStatus())){
                    if(mockPaymentService.refund(orderId)==null) throw new MockPaymentService.Problem("Không tìm thấy giao dịch để hoàn tiền.");
                    payment.setPaymentStatus("Refunded");
                    paymentsFacade.edit(payment);
                }
                for(OrderDetails od:orderDetailsFacade.findAll()){
                    if(od.getOrderId()!=null && orderId.equals(od.getOrderId().getOrderId()) && od.getProductId()!=null){
                        Inventory inv=findInventoryByProduct(od.getProductId().getProductId());
                        if(inv!=null){
                            inv=mockPaymentService.lockInventory(inv.getInventoryId());
                            inv.setInStock(inv.getInStock()+od.getQuantity());inv.setUpdatedAt(new Date());inventoryFacade.edit(inv);
                        }
                    }
                }
                if(o.getDiscountId()!=null){
                    Discounts d=mockPaymentService.lockDiscount(o.getDiscountId().getDiscountId());
                    if(d!=null && d.getUsedCount()>0){d.setUsedCount(d.getUsedCount()-1);discountsFacade.edit(d);}
                }
            }
            if("Completed".equals(next) && payment!=null && ("Unpaid".equalsIgnoreCase(payment.getPaymentStatus()) || "Pending".equalsIgnoreCase(payment.getPaymentStatus()))){
                payment.setPaymentStatus("Paid"); payment.setPaymentDate(new Date()); paymentsFacade.edit(payment);
            }
            o.setOrderStatus(next);
            if(logged.getEmployeeId()!=null) o.setEmployeeId(logged.getEmployeeId());
            ordersFacade.edit(o);
            transaction.commit();
            resp.getWriter().write("{\"ok\":true,\"orderId\":"+jstr(orderId)+",\"status\":"+jstr(next)+"}");
        } catch(MockPaymentService.Problem ex){writeError(resp,400,ex.getMessage());}
        catch(Exception ex){log("Order status transaction failed",ex);writeError(resp,500,"Không thể cập nhật đơn hàng.");}
        finally{rollbackIfActive();}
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

    private int accessoryTile(Products p,String category) {
        String raw=safe(p.getImageUrl());
        if(raw.matches(".*#tile=([0-9]|1[0-5])$")) return Integer.parseInt(raw.substring(raw.lastIndexOf('=')+1));
        String key=(safe(p.getProductName())+" "+category).toLowerCase(Locale.ROOT);
        if(key.contains("cường lực") || key.contains("kính bảo vệ")) return 8;
        if(key.contains("ốp")) return key.contains("silicone") || key.contains("nhám") ? 7 : 6;
        if(key.contains("3 trong 1")) return 15;
        if(key.contains("không dây") && key.contains("sạc")) return 5;
        if(key.contains("pin dự phòng")) return 4;
        if(key.contains("chụp tai")) return 11;
        if(key.contains("tai nghe")) return key.contains("có dây") ? 14 : key.contains("đen") ? 2 : 0;
        if(key.contains("cáp")) return 3;
        if(key.contains("sạc")) return 1;
        if(key.contains("giá đỡ")) return key.contains("ô tô") ? 10 : 9;
        if(key.contains("đồng hồ")) return 12;
        if(key.contains("hub")) return 13;
        return 1;
    }

    private String mapProductImage(Products p) {
        String raw = p.getImageUrl() != null ? p.getImageUrl().trim() : "";
        if (raw.startsWith("http://") || raw.startsWith("https://")) return raw;
        if(raw.matches("assets/images/[A-Za-z0-9_]+\\.(jpg|png)(#tile=[0-9]+)?")) return raw;
        String key = (raw + " " + safe(p.getProductName())).toLowerCase();
        if (key.contains("16 pro")) return "assets/images/Apple_iPhone_16_Pro_Max.jpg";
        if (key.contains("15 pro")) return "assets/images/Apple_iPhone_15_Pro.jpg";
        if (key.contains("14 pro")) return "assets/images/Apple_iPhone_14_Pro.jpg";
        if (key.contains("iphone") && !key.contains("17")) return "assets/images/Apple_iPhone_15.jpg";
        if (key.contains("s24")) return "assets/images/Samsung_Galaxy_S24_Ultra.jpg";
        if (key.contains("s23")) return "assets/images/Samsung_Galaxy_S23_Ultra.jpg";
        if (key.contains("flip")) return "assets/images/Samsung_Galaxy_Z_Flip6.jpg";
        if (key.contains("fold")) return "assets/images/Samsung_Galaxy_Z_Fold6.jpg";
        if (key.contains("14 ultra")) return "assets/images/Xiaomi_14_Ultra.jpg";
        if (key.contains("14t") || key.contains("xiaomi 14")) return "assets/images/Xiaomi_14.jpg";
        if (key.contains("13 pro")) return "assets/images/Xiaomi_13_Pro.jpg";
        if (key.contains("redmi") || key.contains("xiaomi")) return "assets/images/Xiaomi_Redmi_Note_13_Pro.jpg";
        return p.getIsSerialized() && !safe(p.getProductName()).toLowerCase(Locale.ROOT).contains("tai nghe") ? "" : "assets/images/Accessories_Catalog.png";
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
