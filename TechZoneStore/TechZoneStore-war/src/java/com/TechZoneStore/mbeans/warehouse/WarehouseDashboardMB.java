package com.TechZoneStore.mbeans.warehouse;

import com.TechZoneStore.ebeans.GoodsReceipts;
import com.TechZoneStore.ebeans.Inventory;
import com.TechZoneStore.ebeans.OrderDetails;
import com.TechZoneStore.ebeans.Orders;
import com.TechZoneStore.sbeans.GoodsReceiptsFacadeLocal;
import com.TechZoneStore.sbeans.InventoryFacadeLocal;
import com.TechZoneStore.sbeans.OrderDetailsFacadeLocal;
import com.TechZoneStore.sbeans.OrdersFacadeLocal;

import jakarta.ejb.EJB;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import jakarta.annotation.PostConstruct;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Named("warehouseDashboardMB")
@ViewScoped
public class WarehouseDashboardMB implements Serializable {

    private static final long serialVersionUID = 1L;

    // Ngưỡng tồn kho thấp: 5 sản phẩm
    private static final int LOW_STOCK_THRESHOLD = 5;

    @EJB
    private InventoryFacadeLocal inventoryFacade;

    @EJB
    private OrdersFacadeLocal ordersFacade;

    @EJB
    private OrderDetailsFacadeLocal orderDetailsFacade;

    @EJB
    private GoodsReceiptsFacadeLocal goodsReceiptsFacade;

    private List<Inventory> inventoryList;
    private List<Orders> pendingOrders;
    private List<GoodsReceipts> recentReceipts;

    private int totalProducts;
    private int totalStock;
    private int availableStock;
    private int pendingOrderCount;
    private int todayReceiptCount;

    private List<OrderDetails> orderDetailsList;

    @PostConstruct
    public void init() {
        loadDashboardData();
    }

    private void loadDashboardData() {
        // Inventory
        inventoryList = inventoryFacade.findAll();
        orderDetailsList = orderDetailsFacade.findAll();
        totalProducts = inventoryList.size();
        totalStock = 0;
        availableStock = 0;

        for (Inventory item : inventoryList) {
            int inStock = item.getInStock();
            int reserved = item.getReservedStock();

            totalStock += inStock;
            availableStock += Math.max(0, inStock - reserved);
        }

        // Orders đang chờ Warehouse xử lý
        pendingOrders = ordersFacade.findAll().stream()
                .filter(order -> order.getOrderStatus() != null
                && "Awaiting Dispatch".equalsIgnoreCase(order.getOrderStatus()))
                .sorted(Comparator.comparing(
                        Orders::getOrderDate,
                        Comparator.nullsLast(Comparator.reverseOrder())
                ))
                .collect(Collectors.toList());

        pendingOrderCount = pendingOrders.size();

        // Goods Receipts
        List<GoodsReceipts> allReceipts = goodsReceiptsFacade.findAll();

        Date today = new Date();

        todayReceiptCount = (int) allReceipts.stream()
                .filter(receipt -> isSameDay(receipt.getReceiptDate(), today))
                .count();

        // Chỉ hiển thị các phiếu nhập gần đây
        recentReceipts = allReceipts.stream()
                .sorted(Comparator.comparing(
                        GoodsReceipts::getReceiptDate,
                        Comparator.nullsLast(Comparator.reverseOrder())
                ))
                .limit(5)
                .collect(Collectors.toList());
    }

    private boolean isSameDay(Date date1, Date date2) {
        if (date1 == null || date2 == null) {
            return false;
        }

        Calendar c1 = Calendar.getInstance();
        Calendar c2 = Calendar.getInstance();

        c1.setTime(date1);
        c2.setTime(date2);

        return c1.get(Calendar.YEAR) == c2.get(Calendar.YEAR)
                && c1.get(Calendar.DAY_OF_YEAR) == c2.get(Calendar.DAY_OF_YEAR);
    }

    // =========================
    // Dashboard Statistics
    // =========================
    public int getTotalProducts() {
        return totalProducts;
    }

    public int getTotalStock() {
        return totalStock;
    }

    public int getAvailableStock() {
        return availableStock;
    }

    public int getPendingOrderCount() {
        return pendingOrderCount;
    }

    public int getTodayReceiptCount() {
        return todayReceiptCount;
    }

    // =========================
    // Pending Orders
    // =========================
    public List<Orders> getPendingOrders() {
        if (pendingOrders == null) {
            return new ArrayList<>();
        }

        return pendingOrders.stream()
                .limit(5)
                .collect(Collectors.toList());
    }

    public int getOrderItemCount(Orders order) {
        if (order == null || orderDetailsList == null) {
            return 0;
        }

        int count = 0;

        for (OrderDetails detail : orderDetailsList) {
            if (detail.getOrderId() != null
                    && order.getOrderId().equals(
                            detail.getOrderId().getOrderId())) {

                count += detail.getQuantity();
            }
        }

        return count;
    }

    // =========================
    // Low Stock Products
    // =========================
    public List<Inventory> getLowStockItems() {
        if (inventoryList == null) {
            return new ArrayList<>();
        }

        return inventoryList.stream()
                .filter(item -> item.getInStock() <= LOW_STOCK_THRESHOLD)
                .sorted(Comparator.comparingInt(Inventory::getInStock))
                .limit(5)
                .collect(Collectors.toList());
    }

    public int getLowStockThreshold() {
        return LOW_STOCK_THRESHOLD;
    }

    // =========================
    // Recent Goods Receipts
    // =========================
    public List<GoodsReceipts> getRecentReceipts() {
        if (recentReceipts == null) {
            return new ArrayList<>();
        }

        return recentReceipts;
    }
}
