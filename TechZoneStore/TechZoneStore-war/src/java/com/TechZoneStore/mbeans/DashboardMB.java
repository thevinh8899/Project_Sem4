package com.TechZoneStore.mbeans;

import com.TechZoneStore.ebeans.*;
import com.TechZoneStore.sbeans.*;
import jakarta.ejb.EJB;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Trang Thống kê Tổng quan Doanh thu & Hiệu quả Kinh doanh.
 * Cung cấp đầy đủ KPI, biểu đồ Doanh thu - Chi phí - Lợi nhuận, Đơn hàng gần đây,
 * Top 10 sản phẩm bán chạy, Tỷ trọng theo hãng/danh mục, Hiệu suất nhân viên và Tồn kho thấp.
 */
@Named("dashboardMB")
@ViewScoped
public class DashboardMB implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB private OrdersFacadeLocal ordersFacade;
    @EJB private OrderDetailsFacadeLocal orderDetailsFacade;
    @EJB private ProductsFacadeLocal productsFacade;
    @EJB private InventoryFacadeLocal inventoryFacade;
    @EJB private ProductIMEIFacadeLocal productIMEIFacade;
    @EJB private AccountsFacadeLocal accountsFacade;
    @EJB private CustomersFacadeLocal customersFacade;
    @EJB private WarrantyTicketFacadeLocal warrantyTicketFacade;
    @EJB private GoodsReceiptDetailsFacadeLocal goodsReceiptDetailsFacade;
    @EJB private EmployeesFacadeLocal employeesFacade;

    /** Bộ lọc kỳ báo cáo: day | month | quarter | year */
    private String period = "month";

    public void selectPeriod(String p) {
        if (p != null && (p.equals("day") || p.equals("month") || p.equals("quarter") || p.equals("year"))) {
            this.period = p;
        }
    }

    public String getPeriodLabel() {
        switch (period) {
            case "day": return "Last 7 Days";
            case "quarter": return "4 Quarters";
            case "year": return "Yearly";
            default: return "This Month";
        }
    }

    public String getCurrentMonthRange() {
        Calendar cal = Calendar.getInstance();
        int month = cal.get(Calendar.MONTH) + 1;
        int year = cal.get(Calendar.YEAR);
        int lastDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH);
        return String.format("This Month (01/%02d/%d - %02d/%02d/%d)", month, year, lastDay, month, year);
    }

    // ==================== KPI CARDS ====================

    public BigDecimal getTotalRevenue() {
        BigDecimal total = BigDecimal.ZERO;
        for (Orders o : ordersFacade.findAll()) {
            if (!isCancelled(o) && o.getTotalAmount() != null) {
                total = total.add(o.getTotalAmount());
            }
        }
        return total;
    }

    public String getCompactRevenueLabel() {
        long v = getTotalRevenue().longValue();
        if (v >= 1_000_000_000L) {
            return String.format("%.2fB VND", v / 1_000_000_000.0);
        }
        if (v >= 1_000_000L) {
            return String.format("%.1fM VND", v / 1_000_000.0);
        }
        return String.format("%,d VND", v);
    }

    public BigDecimal getTotalImportCost() {
        BigDecimal total = BigDecimal.ZERO;
        for (GoodsReceiptDetails d : goodsReceiptDetailsFacade.findAll()) {
            if (d.getUnitCost() != null && d.getQuantityAccepted() > 0) {
                total = total.add(d.getUnitCost().multiply(BigDecimal.valueOf(d.getQuantityAccepted())));
            }
        }
        return total;
    }

    public BigDecimal getGrossProfit() {
        return getTotalRevenue().subtract(getTotalImportCost());
    }

    public BigDecimal getTotalInventoryValue() {
        BigDecimal total = BigDecimal.ZERO;
        for (Inventory inv : inventoryFacade.findAll()) {
            if (inv.getProductId() != null && inv.getProductId().getSellingPrice() != null && inv.getInStock() > 0) {
                total = total.add(inv.getProductId().getSellingPrice().multiply(BigDecimal.valueOf(inv.getInStock())));
            }
        }
        return total;
    }

    public int getTotalInventoryQty() {
        int sum = 0;
        for (Inventory inv : inventoryFacade.findAll()) {
            sum += Math.max(0, inv.getInStock());
        }
        return sum;
    }

    public int getTotalUnitsSold() {
        int sum = 0;
        for (OrderDetails d : orderDetailsFacade.findAll()) {
            if (d.getOrderId() != null && isCancelled(d.getOrderId())) continue;
            sum += Math.max(0, d.getQuantity());
        }
        return sum;
    }

    public int getTotalCustomers() { return customersFacade.count(); }
    public int getTotalOrders() { return ordersFacade.count(); }
    public int getTotalProducts() { return productsFacade.count(); }
    public int getTotalAccounts() { return accountsFacade.count(); }
    public int getTotalWarrantyTickets() { return warrantyTicketFacade.count(); }

    public long getSuccessOrderCount() {
        return ordersFacade.findAll().stream().filter(this::isCompleted).count();
    }

    public long getCancelledOrderCount() {
        return ordersFacade.findAll().stream().filter(this::isCancelled).count();
    }

    public long getProcessingOrderCount() {
        return ordersFacade.findAll().stream()
                .filter(o -> !isCompleted(o) && !isCancelled(o))
                .count();
    }

    public double getOrderSuccessRate() {
        long total = ordersFacade.count();
        if (total == 0) return 0.0;
        return BigDecimal.valueOf(getSuccessOrderCount() * 100.0 / total)
                .setScale(1, RoundingMode.HALF_UP).doubleValue();
    }

    public double getOrderCancelRate() {
        long total = ordersFacade.count();
        if (total == 0) return 0.0;
        return BigDecimal.valueOf(getCancelledOrderCount() * 100.0 / total)
                .setScale(1, RoundingMode.HALF_UP).doubleValue();
    }

    public long countImeiByStatus(String status) {
        return productIMEIFacade.findAll().stream()
                .filter(i -> status.equalsIgnoreCase(i.getImeiStatus()))
                .count();
    }

    public List<Inventory> getLowStockInventories() {
        return inventoryFacade.findAll().stream()
                .filter(inv -> inv.getInStock() <= 5)
                .sorted(Comparator.comparingInt(Inventory::getInStock))
                .collect(Collectors.toList());
    }

    // ==================== RECENT ORDERS ====================

    public List<Orders> getRecentOrders() {
        return ordersFacade.findAll().stream()
                .sorted(Comparator.comparing(Orders::getOrderDate, Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(6)
                .collect(Collectors.toList());
    }

    public String getOrderStatusBadgeClass(String status) {
        if (status == null) return "m-badge-gray";
        String s = status.toLowerCase();
        if (s.contains("cancel") || s.contains("hủy")) return "m-badge-red";
        if (s.contains("complete") || s.contains("deliver") || s.contains("giao") || s.contains("thành công") || s.contains("hoàn thành")) return "m-badge-green";
        if (s.contains("confirm") || s.contains("xác nhận") || s.contains("ship")) return "m-badge-blue";
        return "m-badge-orange";
    }

    public String getOrderStatusVi(String status) {
        if (status == null) return "Pending";
        String s = status.toLowerCase();
        if (s.contains("cancel") || s.contains("hủy")) return "Cancelled";
        if (s.contains("complete") || s.contains("deliver") || s.contains("hoàn thành")) return "Completed";
        if (s.contains("confirm")) return "Confirmed";
        if (s.contains("ship") || s.contains("process") || s.contains("dispatch")) return "Processing";
        if (s.contains("pend")) return "Pending";
        return status;
    }

    // ==================== TOP 10 PRODUCTS ====================

    public List<Map<String, Object>> getTop10Products() {
        Map<String, Integer> qtyMap = new LinkedHashMap<>();
        Map<String, BigDecimal> revMap = new LinkedHashMap<>();
        Map<String, Products> prodMap = new HashMap<>();

        for (OrderDetails d : orderDetailsFacade.findAll()) {
            if (d.getOrderId() != null && isCancelled(d.getOrderId())) continue;
            if (d.getProductId() == null) continue;
            String pid = d.getProductId().getProductId();
            qtyMap.merge(pid, d.getQuantity(), Integer::sum);
            BigDecimal line = d.getPrice() != null ? d.getPrice().multiply(BigDecimal.valueOf(d.getQuantity())) : BigDecimal.ZERO;
            revMap.merge(pid, line, BigDecimal::add);
            prodMap.putIfAbsent(pid, d.getProductId());
        }

        // Fallback to active products if no orders yet so UI still showcases catalog cleanly
        if (qtyMap.isEmpty()) {
            for (Products p : productsFacade.findAll()) {
                if (p.getActive()) {
                    qtyMap.put(p.getProductId(), 0);
                    revMap.put(p.getProductId(), BigDecimal.ZERO);
                    prodMap.put(p.getProductId(), p);
                }
            }
        }

        List<Map.Entry<String, Integer>> sorted = qtyMap.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(10)
                .collect(Collectors.toList());

        int maxQty = sorted.isEmpty() ? 1 : Math.max(1, sorted.get(0).getValue());

        List<Map<String, Object>> result = new ArrayList<>();
        int rank = 1;
        for (Map.Entry<String, Integer> e : sorted) {
            Products p = prodMap.get(e.getKey());
            int qty = e.getValue();
            int barPct = qty > 0 ? Math.max(12, (int) Math.round(qty * 100.0 / maxQty)) : 8;
            Map<String, Object> row = new HashMap<>();
            row.put("rank", rank++);
            row.put("productId", p.getProductId());
            row.put("productName", p.getProductName());
            row.put("brandName", p.getBrandName());
            row.put("categoryName", p.getCategoryId() != null ? p.getCategoryId().getCategoryName() : "—");
            row.put("imageUrl", p.getImageUrl());
            row.put("quantity", qty);
            row.put("barPercent", barPct);
            row.put("revenue", revMap.getOrDefault(e.getKey(), BigDecimal.ZERO));
            result.add(row);
        }
        return result;
    }

    // ==================== CATEGORY / BRAND SHARE LEGEND ====================

    public List<Map<String, Object>> getBrandShareItems() {
        String[] colors = {"#228BE6", "#FAB005", "#40C057", "#7950F2", "#15AABF", "#ADB5BD"};
        Map<String, BigDecimal> map = computeBrandRevenueMap();
        BigDecimal grand = map.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);

        List<Map.Entry<String, BigDecimal>> sorted = map.entrySet().stream()
                .sorted(Map.Entry.<String, BigDecimal>comparingByValue().reversed())
                .limit(5)
                .collect(Collectors.toList());

        List<Map<String, Object>> items = new ArrayList<>();
        int idx = 0;
        for (Map.Entry<String, BigDecimal> e : sorted) {
            double pct = grand.compareTo(BigDecimal.ZERO) > 0
                    ? e.getValue().multiply(BigDecimal.valueOf(100)).divide(grand, 1, RoundingMode.HALF_UP).doubleValue()
                    : 0.0;
            Map<String, Object> row = new HashMap<>();
            row.put("label", e.getKey());
            row.put("percent", pct);
            row.put("color", colors[idx % colors.length]);
            items.add(row);
            idx++;
        }
        return items;
    }

    private Map<String, BigDecimal> computeBrandRevenueMap() {
        Map<String, BigDecimal> brandRev = new LinkedHashMap<>();
        for (OrderDetails d : orderDetailsFacade.findAll()) {
            if (d.getOrderId() != null && isCancelled(d.getOrderId())) continue;
            if (d.getProductId() == null) continue;
            String brand = d.getProductId().getBrandName();
            if (brand == null || brand.isBlank()) brand = "Other";
            BigDecimal line = d.getPrice() != null ? d.getPrice().multiply(BigDecimal.valueOf(d.getQuantity())) : BigDecimal.ZERO;
            brandRev.merge(brand.trim(), line, BigDecimal::add);
        }
        if (brandRev.isEmpty()) {
            for (Products p : productsFacade.findAll()) {
                String brand = (p.getBrandName() != null && !p.getBrandName().isBlank()) ? p.getBrandName().trim() : "Other";
                brandRev.merge(brand, p.getSellingPrice() != null ? p.getSellingPrice() : BigDecimal.ONE, BigDecimal::add);
            }
        }
        return brandRev;
    }

    // ==================== EMPLOYEE PERFORMANCE ====================

    public List<Map<String, Object>> getEmployeePerformances() {
        List<Orders> allOrders = ordersFacade.findAll();
        List<Map<String, Object>> rows = new ArrayList<>();

        for (Employees emp : employeesFacade.findAll()) {
            List<Orders> empOrders = allOrders.stream()
                    .filter(o -> o.getEmployeeId() != null && emp.getEmployeeId().equals(o.getEmployeeId().getEmployeeId()))
                    .collect(Collectors.toList());
            long totalCount = empOrders.size();
            long successCount = empOrders.stream().filter(this::isCompleted).count();
            BigDecimal revenue = empOrders.stream()
                    .filter(o -> !isCancelled(o) && o.getTotalAmount() != null)
                    .map(Orders::getTotalAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            double rate = totalCount == 0 ? 0.0
                    : BigDecimal.valueOf(successCount * 100.0 / totalCount).setScale(1, RoundingMode.HALF_UP).doubleValue();

            Map<String, Object> row = new HashMap<>();
            row.put("employeeId", emp.getEmployeeId());
            row.put("fullName", emp.getEmployeeFullName());
            row.put("position", emp.getPosition() != null ? emp.getPosition() : "Staff");
            row.put("totalOrders", totalCount);
            row.put("successOrders", successCount);
            row.put("revenue", revenue);
            row.put("rate", rate);
            rows.add(row);
        }

        rows.sort((a, b) -> ((BigDecimal) b.get("revenue")).compareTo((BigDecimal) a.get("revenue")));
        return rows;
    }

    // ==================== CHART.JS JSON PAYLOADS ====================

    public String getRevenueChartJson() {
        List<String> labels = new ArrayList<>();
        Map<String, Long> revBuckets = new LinkedHashMap<>();
        Map<String, Long> costBuckets = new LinkedHashMap<>();

        Calendar cal = Calendar.getInstance();
        SimpleDateFormat keyFmt;

        if ("day".equals(period)) {
            keyFmt = new SimpleDateFormat("dd/MM");
            for (int i = 6; i >= 0; i--) {
                Calendar c = (Calendar) cal.clone();
                c.add(Calendar.DAY_OF_MONTH, -i);
                String k = keyFmt.format(c.getTime());
                labels.add(k);
                revBuckets.put(k, 0L);
                costBuckets.put(k, 0L);
            }
            for (Orders o : ordersFacade.findAll()) {
                if (!isCancelled(o) && o.getOrderDate() != null && o.getTotalAmount() != null) {
                    String k = keyFmt.format(o.getOrderDate());
                    if (revBuckets.containsKey(k)) {
                        revBuckets.put(k, revBuckets.get(k) + o.getTotalAmount().longValue());
                    }
                }
            }
            for (GoodsReceiptDetails gd : goodsReceiptDetailsFacade.findAll()) {
                if (gd.getReceiptId() != null && gd.getReceiptId().getReceiptDate() != null && gd.getUnitCost() != null) {
                    String k = keyFmt.format(gd.getReceiptId().getReceiptDate());
                    if (costBuckets.containsKey(k)) {
                        costBuckets.put(k, costBuckets.get(k) + gd.getUnitCost().multiply(BigDecimal.valueOf(gd.getQuantityAccepted())).longValue());
                    }
                }
            }
        } else if ("quarter".equals(period)) {
            int curYear = cal.get(Calendar.YEAR);
            for (int q = 1; q <= 4; q++) {
                String k = "Q" + q + "/" + curYear;
                labels.add(k);
                revBuckets.put(k, 0L);
                costBuckets.put(k, 0L);
            }
            for (Orders o : ordersFacade.findAll()) {
                if (!isCancelled(o) && o.getOrderDate() != null && o.getTotalAmount() != null) {
                    Calendar oc = Calendar.getInstance();
                    oc.setTime(o.getOrderDate());
                    int q = (oc.get(Calendar.MONTH) / 3) + 1;
                    String k = "Q" + q + "/" + oc.get(Calendar.YEAR);
                    if (revBuckets.containsKey(k)) {
                        revBuckets.put(k, revBuckets.get(k) + o.getTotalAmount().longValue());
                    }
                }
            }
            for (GoodsReceiptDetails gd : goodsReceiptDetailsFacade.findAll()) {
                if (gd.getReceiptId() != null && gd.getReceiptId().getReceiptDate() != null && gd.getUnitCost() != null) {
                    Calendar gc = Calendar.getInstance();
                    gc.setTime(gd.getReceiptId().getReceiptDate());
                    int q = (gc.get(Calendar.MONTH) / 3) + 1;
                    String k = "Q" + q + "/" + gc.get(Calendar.YEAR);
                    if (costBuckets.containsKey(k)) {
                        costBuckets.put(k, costBuckets.get(k) + gd.getUnitCost().multiply(BigDecimal.valueOf(gd.getQuantityAccepted())).longValue());
                    }
                }
            }
        } else if ("year".equals(period)) {
            int curYear = cal.get(Calendar.YEAR);
            for (int y = curYear - 3; y <= curYear; y++) {
                String k = String.valueOf(y);
                labels.add(k);
                revBuckets.put(k, 0L);
                costBuckets.put(k, 0L);
            }
            for (Orders o : ordersFacade.findAll()) {
                if (!isCancelled(o) && o.getOrderDate() != null && o.getTotalAmount() != null) {
                    Calendar oc = Calendar.getInstance();
                    oc.setTime(o.getOrderDate());
                    String k = String.valueOf(oc.get(Calendar.YEAR));
                    if (revBuckets.containsKey(k)) {
                        revBuckets.put(k, revBuckets.get(k) + o.getTotalAmount().longValue());
                    }
                }
            }
            for (GoodsReceiptDetails gd : goodsReceiptDetailsFacade.findAll()) {
                if (gd.getReceiptId() != null && gd.getReceiptId().getReceiptDate() != null && gd.getUnitCost() != null) {
                    Calendar gc = Calendar.getInstance();
                    gc.setTime(gd.getReceiptId().getReceiptDate());
                    String k = String.valueOf(gc.get(Calendar.YEAR));
                    if (costBuckets.containsKey(k)) {
                        costBuckets.put(k, costBuckets.get(k) + gd.getUnitCost().multiply(BigDecimal.valueOf(gd.getQuantityAccepted())).longValue());
                    }
                }
            }
        } else {
            keyFmt = new SimpleDateFormat("MM/yyyy");
            for (int i = 5; i >= 0; i--) {
                Calendar c = (Calendar) cal.clone();
                c.add(Calendar.MONTH, -i);
                String k = keyFmt.format(c.getTime());
                labels.add("M" + k);
                revBuckets.put(k, 0L);
                costBuckets.put(k, 0L);
            }
            for (Orders o : ordersFacade.findAll()) {
                if (!isCancelled(o) && o.getOrderDate() != null && o.getTotalAmount() != null) {
                    String k = keyFmt.format(o.getOrderDate());
                    if (revBuckets.containsKey(k)) {
                        revBuckets.put(k, revBuckets.get(k) + o.getTotalAmount().longValue());
                    }
                }
            }
            for (GoodsReceiptDetails gd : goodsReceiptDetailsFacade.findAll()) {
                if (gd.getReceiptId() != null && gd.getReceiptId().getReceiptDate() != null && gd.getUnitCost() != null) {
                    String k = keyFmt.format(gd.getReceiptId().getReceiptDate());
                    if (costBuckets.containsKey(k)) {
                        costBuckets.put(k, costBuckets.get(k) + gd.getUnitCost().multiply(BigDecimal.valueOf(gd.getQuantityAccepted())).longValue());
                    }
                }
            }
        }

        List<Long> revArr = new ArrayList<>();
        List<Long> costArr = new ArrayList<>();
        List<Long> profitArr = new ArrayList<>();
        for (String key : revBuckets.keySet()) {
            long revM = Math.round(revBuckets.get(key) / 1_000_000.0);
            long costM = Math.round(costBuckets.get(key) / 1_000_000.0);
            revArr.add(revM);
            costArr.add(costM);
            profitArr.add(revM - costM);
        }

        return "{\"labels\":[" + toJsonStrings(labels) + "],"
                + "\"revenue\":[" + toJsonNumbers(revArr) + "],"
                + "\"cost\":[" + toJsonNumbers(costArr) + "],"
                + "\"profit\":[" + toJsonNumbers(profitArr) + "]}";
    }

    public String getBrandShareChartJson() {
        Map<String, BigDecimal> brandRev = computeBrandRevenueMap();
        List<Map.Entry<String, BigDecimal>> sorted = brandRev.entrySet().stream()
                .sorted(Map.Entry.<String, BigDecimal>comparingByValue().reversed())
                .collect(Collectors.toList());

        List<String> labels = new ArrayList<>();
        List<Long> data = new ArrayList<>();
        long otherSum = 0;
        for (int i = 0; i < sorted.size(); i++) {
            long valM = Math.max(1, Math.round(sorted.get(i).getValue().doubleValue() / 1_000_000.0));
            if (i < 5) {
                labels.add(sorted.get(i).getKey());
                data.add(valM);
            } else {
                otherSum += valM;
            }
        }
        if (otherSum > 0) {
            labels.add("Other");
            data.add(otherSum);
        }
        return "{\"labels\":[" + toJsonStrings(labels) + "],\"data\":[" + toJsonNumbers(data) + "]}";
    }

    public String getOrderStatusChartJson() {
        return "{\"labels\":[\"Completed\",\"Processing\",\"Cancelled\"],\"data\":["
                + getSuccessOrderCount() + ","
                + getProcessingOrderCount() + ","
                + getCancelledOrderCount() + "]}";
    }

    public String getImeiChartJson() {
        return "{\"labels\":[\"InStock\",\"Sold\",\"Warranty\",\"Defective\"],\"data\":["
                + countImeiByStatus("InStock") + ","
                + countImeiByStatus("Sold") + ","
                + countImeiByStatus("Warranty") + ","
                + countImeiByStatus("Defective") + "]}";
    }

    private boolean isCancelled(Orders o) {
        if (o == null || o.getOrderStatus() == null) return false;
        String st = o.getOrderStatus().toLowerCase();
        return st.contains("cancel") || st.contains("hủy");
    }

    private boolean isCompleted(Orders o) {
        if (o == null || o.getOrderStatus() == null) return false;
        String st = o.getOrderStatus().toLowerCase();
        return st.contains("complete") || st.contains("deliver") || st.contains("hoàn thành") || st.contains("thành công");
    }

    private String toJsonStrings(List<String> items) {
        return items.stream()
                .map(s -> "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"") + "\"")
                .collect(Collectors.joining(","));
    }

    private String toJsonNumbers(List<Long> items) {
        return items.stream().map(String::valueOf).collect(Collectors.joining(","));
    }

    public String getPeriod() { return period; }
    public void setPeriod(String period) { this.period = period; }
}
