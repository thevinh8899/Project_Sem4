package com.TechZoneStore.mbeans.warehouse;

import com.TechZoneStore.ebeans.Inventory;
import com.TechZoneStore.ebeans.OrderDetails;
import com.TechZoneStore.ebeans.Orders;
import com.TechZoneStore.ebeans.ProductIMEI;
import com.TechZoneStore.ebeans.Products;
import com.TechZoneStore.sbeans.InventoryFacadeLocal;
import com.TechZoneStore.sbeans.OrderDetailsFacadeLocal;
import com.TechZoneStore.sbeans.OrdersFacadeLocal;
import com.TechZoneStore.sbeans.ProductIMEIFacadeLocal;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import jakarta.transaction.Transactional;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Named("goodsIssueMB")
@ViewScoped
public class GoodsIssueMB implements Serializable {

    private static final long serialVersionUID = 1L;

    public static class ImeiOption implements Serializable {

        private static final long serialVersionUID = 1L;

        private String imeiId;
        private String imeiNumber;
        private String imeiStatus;
        private boolean selected;

        public ImeiOption(String imeiId, String imeiNumber, String imeiStatus) {
            this.imeiId = imeiId;
            this.imeiNumber = imeiNumber;
            this.imeiStatus = imeiStatus;
            this.selected = false;
        }

        public String getImeiId() {
            return imeiId;
        }

        public String getImeiNumber() {
            return imeiNumber;
        }

        public String getImeiStatus() {
            return imeiStatus;
        }

        public boolean isSelected() {
            return selected;
        }

        public void setSelected(boolean selected) {
            this.selected = selected;
        }
    }

    private static final int PAGE_SIZE = 8;

    private Map<String, List<ImeiOption>> imeiOptions = new HashMap<>();

    @EJB
    private OrdersFacadeLocal ordersFacade;

    @EJB
    private OrderDetailsFacadeLocal orderDetailsFacade;

    @EJB
    private InventoryFacadeLocal inventoryFacade;

    @EJB
    private ProductIMEIFacadeLocal imeiFacade;

    private List<Orders> allOrders = new ArrayList<>();
    private List<OrderDetails> allOrderDetails = new ArrayList<>();
    private List<Inventory> allInventories = new ArrayList<>();
    private List<ProductIMEI> allImeis = new ArrayList<>();

    private List<Orders> filteredOrders = new ArrayList<>();

    private String keyword;
    private String selectedOrderId;

    private int currentPage = 1;

    // Key: orderDetailId, Value: selected IMEI IDs
    private Map<String, List<String>> selectedImeiIds = new HashMap<>();

    private Orders selectedOrder;

    @PostConstruct
    public void init() {
        loadData();
    }

    private void initializeImeiOptions() {

        imeiOptions.clear();

        if (selectedOrder == null) {
            return;
        }

        for (OrderDetails detail : getSelectedOrderDetails()) {

            if (detail.getProductId() == null
                    || !detail.getProductId().getIsSerialized()) {
                continue;
            }

            List<ImeiOption> options = new ArrayList<>();

            for (ProductIMEI imei : getAvailableImeis(detail)) {

                options.add(new ImeiOption(
                        imei.getImeiId(),
                        imei.getImeiNumber(),
                        imei.getImeiStatus()
                ));
            }

            imeiOptions.put(detail.getOrderDetailId(), options);
        }
    }

    // =========================================================
    // LOAD DATA
    // =========================================================
    public void loadData() {
        try {
            allOrders = ordersFacade.findAll();
            allOrderDetails = orderDetailsFacade.findAll();
            allInventories = inventoryFacade.findAll();
            allImeis = imeiFacade.findAll();

            if (allOrders == null) {
                allOrders = new ArrayList<>();
            }

            if (allOrderDetails == null) {
                allOrderDetails = new ArrayList<>();
            }

            if (allInventories == null) {
                allInventories = new ArrayList<>();
            }

            if (allImeis == null) {
                allImeis = new ArrayList<>();
            }

            sortOrders();
            applyFilters();

        } catch (Exception e) {
            addMessage(FacesMessage.SEVERITY_ERROR,
                    "Error", "Unable to load goods issue data.");
        }
    }

    private void sortOrders() {
        Collections.sort(allOrders, new Comparator<Orders>() {
            @Override
            public int compare(Orders a, Orders b) {
                Date dateA = a.getOrderDate();
                Date dateB = b.getOrderDate();

                if (dateA == null && dateB == null) {
                    return 0;
                }
                if (dateA == null) {
                    return 1;
                }
                if (dateB == null) {
                    return -1;
                }

                return dateB.compareTo(dateA);
            }
        });
    }

    // =========================================================
    // FILTER
    // =========================================================
    public void applyFilters() {
        filteredOrders = new ArrayList<>();

        String search = keyword == null
                ? ""
                : keyword.trim().toLowerCase();

        for (Orders order : allOrders) {

            if (!"Awaiting Dispatch".equals(order.getOrderStatus())) {
                continue;
            }

            boolean matches = search.isEmpty()
                    || contains(order.getOrderId(), search)
                    || contains(order.getOrderAddress(), search)
                    || contains(order.getOrderType(), search);

            if (matches) {
                filteredOrders.add(order);
            }
        }

        currentPage = 1;
    }

    private boolean contains(String value, String search) {
        return value != null
                && value.toLowerCase().contains(search);
    }

    public void resetFilters() {
        keyword = null;
        applyFilters();
    }

    // =========================================================
    // ORDER SELECTION
    // =========================================================
    public void selectOrder(String orderId) {

        selectedOrderId = orderId;
        selectedOrder = findOrder(orderId);

        selectedImeiIds.clear();
        imeiOptions.clear();

        if (selectedOrder == null
                || !"Awaiting Dispatch".equals(selectedOrder.getOrderStatus())) {

            addMessage(FacesMessage.SEVERITY_WARN,
                    "Warning",
                    "This order is no longer available for goods issue.");

            selectedOrder = null;
            selectedOrderId = null;

            return;
        }

        initializeImeiOptions();
    }

    public void closeOrderDetails() {

        selectedOrder = null;
        selectedOrderId = null;

        selectedImeiIds.clear();
        imeiOptions.clear();
    }

    private Orders findOrder(String orderId) {
        if (orderId == null) {
            return null;
        }

        for (Orders order : allOrders) {
            if (orderId.equals(order.getOrderId())) {
                return order;
            }
        }

        return null;
    }

    public List<OrderDetails> getSelectedOrderDetails() {
        List<OrderDetails> result = new ArrayList<>();

        if (selectedOrder == null) {
            return result;
        }

        for (OrderDetails detail : allOrderDetails) {
            if (detail.getOrderId() != null
                    && selectedOrder.getOrderId().equals(
                            detail.getOrderId().getOrderId())) {

                result.add(detail);
            }
        }

        return result;
    }

    // =========================================================
    // INVENTORY
    // =========================================================
    public Inventory getInventory(Products product) {
        if (product == null) {
            return null;
        }

        for (Inventory inventory : allInventories) {
            if (inventory.getProductId() != null
                    && product.getProductId().equals(
                            inventory.getProductId().getProductId())) {

                return inventory;
            }
        }

        return null;
    }

    public int getAvailableStock(Products product) {
        Inventory inventory = getInventory(product);

        if (inventory == null) {
            return 0;
        }

        return Math.max(
                0,
                inventory.getInStock() - inventory.getReservedStock()
        );
    }

    public boolean isStockAvailable(OrderDetails detail) {
        if (detail == null || detail.getProductId() == null) {
            return false;
        }

        Products product = detail.getProductId();

        Inventory inventory = getInventory(product);

        if (inventory == null) {
            return false;
        }

        if (product.getIsSerialized()) {
            return getAvailableImeis(detail).size() >= detail.getQuantity();
        }

        return getAvailableStock(product) >= detail.getQuantity();
    }

    // =========================================================
    // IMEI
    // =========================================================
    public List<ProductIMEI> getAvailableImeis(OrderDetails detail) {
        List<ProductIMEI> result = new ArrayList<>();

        if (detail == null || detail.getProductId() == null) {
            return result;
        }

        String productId = detail.getProductId().getProductId();
        String detailId = detail.getOrderDetailId();

        for (ProductIMEI imei : allImeis) {

            if (imei.getProductId() == null
                    || !productId.equals(
                            imei.getProductId().getProductId())) {
                continue;
            }

            boolean inStock = "In_Stock".equals(imei.getImeiStatus())
                    && imei.getOrderDetailId() == null;

            boolean reservedForThisOrder
                    = "Reserved".equals(imei.getImeiStatus())
                    && imei.getOrderDetailId() != null
                    && detailId.equals(
                            imei.getOrderDetailId().getOrderDetailId());

            if (inStock || reservedForThisOrder) {
                result.add(imei);
            }
        }

        return result;
    }

    public Map<String, List<String>> getSelectedImeiIds() {
        return selectedImeiIds;
    }

    public void setSelectedImeiIds(Map<String, List<String>> selectedImeiIds) {
        this.selectedImeiIds = selectedImeiIds;
    }

    public int getSelectedImeiCount(OrderDetails detail) {
        if (detail == null) {
            return 0;
        }

        List<String> ids = selectedImeiIds.get(detail.getOrderDetailId());

        return ids == null ? 0 : ids.size();
    }

    // =========================================================
    // VALIDATION
    // =========================================================
    private boolean validateOrder(List<OrderDetails> details) {

        if (details.isEmpty()) {
            addMessage(FacesMessage.SEVERITY_ERROR,
                    "Error", "This order has no products.");
            return false;
        }

        for (OrderDetails detail : details) {

            Products product = detail.getProductId();

            if (product == null || detail.getQuantity() <= 0) {
                addMessage(FacesMessage.SEVERITY_ERROR,
                        "Error", "Invalid order detail.");
                return false;
            }

            Inventory inventory = getInventory(product);

            if (inventory == null) {
                addMessage(FacesMessage.SEVERITY_ERROR,
                        "Error", "Inventory not found for "
                        + product.getProductName());
                return false;
            }

            if (!product.getIsSerialized()
                    && inventory.getInStock() < detail.getQuantity()) {
                addMessage(FacesMessage.SEVERITY_ERROR,
                        "Insufficient stock",
                        product.getProductName() + " does not have enough stock.");
                return false;
            }

            if (product.getIsSerialized()) {

                List<String> selected = getSelectedImeiIdsForDetail(
                        detail.getOrderDetailId());

                if (selected.size() != detail.getQuantity()) {

                    addMessage(FacesMessage.SEVERITY_ERROR,
                            "Invalid IMEI",
                            "Select exactly " + detail.getQuantity()
                            + " IMEI(s) for " + product.getProductName());

                    return false;
                }

                List<ProductIMEI> available = getAvailableImeis(detail);

                for (String id : selected) {

                    boolean found = false;

                    for (ProductIMEI imei : available) {

                        if (imei.getImeiId().equals(id)) {
                            found = true;
                            break;
                        }
                    }

                    if (!found) {

                        addMessage(FacesMessage.SEVERITY_ERROR,
                                "Invalid IMEI",
                                "An IMEI is no longer available.");

                        return false;
                    }
                }
            } else {

                if (getAvailableStock(product) < detail.getQuantity()) {
                    addMessage(FacesMessage.SEVERITY_ERROR,
                            "Insufficient stock",
                            product.getProductName()
                            + " has insufficient unreserved stock.");
                    return false;
                }
            }
        }

        return true;
    }

    // =========================================================
    // CONFIRM GOODS ISSUE
    // =========================================================
    @Transactional(rollbackOn = Exception.class)
    public void confirmGoodsIssue() {

        try {
            if (selectedOrderId == null) {
                throw new IllegalStateException("Please select an order.");
            }

            // Reload fresh data before processing.
            allOrders = ordersFacade.findAll();
            allOrderDetails = orderDetailsFacade.findAll();
            allInventories = inventoryFacade.findAll();
            allImeis = imeiFacade.findAll();

            selectedOrder = findOrder(selectedOrderId);

            if (selectedOrder == null
                    || !"Awaiting Dispatch".equals(
                            selectedOrder.getOrderStatus())) {

                throw new IllegalStateException(
                        "This order has already been processed.");
            }

            List<OrderDetails> details = getSelectedOrderDetails();

            if (!validateOrder(details)) {
                return;
            }

            // Validate every line before making any changes.
            for (OrderDetails detail : details) {

                Products product = detail.getProductId();
                Inventory inventory = getInventory(product);

                int quantity = detail.getQuantity();
                int reservedQuantity = 0;

                if (product.getIsSerialized()) {

                    List<String> selected = getSelectedImeiIdsForDetail(
                            detail.getOrderDetailId());

                    for (String id : selected) {
                        ProductIMEI imei = findImeIById(id);

                        if (imei == null) {
                            throw new IllegalStateException(
                                    "Selected IMEI no longer exists.");
                        }

                        if ("Reserved".equals(imei.getImeiStatus())
                                && imei.getOrderDetailId() != null
                                && detail.getOrderDetailId().equals(
                                        imei.getOrderDetailId().getOrderDetailId())) {
                            reservedQuantity++;
                        }
                    }
                }

                if (inventory.getReservedStock() < reservedQuantity) {
                    throw new IllegalStateException(
                            "Reserved stock is inconsistent for "
                            + product.getProductName());
                }
            }

            // Update inventory and IMEI.
            for (OrderDetails detail : details) {

                Products product = detail.getProductId();
                Inventory inventory = getInventory(product);

                int quantity = detail.getQuantity();
                int reservedQuantity = 0;

                if (product.getIsSerialized()) {

                    List<String> selected = getSelectedImeiIdsForDetail(
                            detail.getOrderDetailId());

                    for (String id : selected) {

                        ProductIMEI imei = findImeIById(id);

                        if (imei == null) {
                            throw new IllegalStateException(
                                    "IMEI not found: " + id);
                        }

                        if ("Reserved".equals(imei.getImeiStatus())
                                && imei.getOrderDetailId() != null
                                && detail.getOrderDetailId().equals(
                                        imei.getOrderDetailId().getOrderDetailId())) {
                            reservedQuantity++;
                        }

                        imei.setImeiStatus("Sold");
                        imei.setOrderDetailId(detail);

                        imeiFacade.edit(imei);
                    }

                    // Không trừ inStock ở đây vì dữ liệu Inventory
                    // hiện tại không đồng bộ với số IMEI In_Stock.
                    inventory.setReservedStock(
                            inventory.getReservedStock() - reservedQuantity);

                } else {

                    // Non-serialized products.
                    inventory.setInStock(
                            inventory.getInStock() - quantity);
                }

                inventory.setUpdatedAt(new Date());
                inventoryFacade.edit(inventory);
            }

            // Update order status.
            selectedOrder.setOrderStatus("Ready to Ship");
            ordersFacade.edit(selectedOrder);

            loadData();

            selectedOrder = null;
            selectedOrderId = null;
            selectedImeiIds.clear();
            imeiOptions.clear();

            addMessage(FacesMessage.SEVERITY_INFO,
                    "Success",
                    "Goods issue completed successfully.");

        } catch (Exception e) {

            // Re-throw to ensure transaction rollback.
            throw new IllegalStateException(
                    "Goods issue failed: " + e.getMessage(), e);
        }
    }

    private ProductIMEI findImeIById(String id) {
        if (id == null) {
            return null;
        }

        for (ProductIMEI imei : allImeis) {
            if (id.equals(imei.getImeiId())) {
                return imei;
            }
        }

        return null;
    }

    // =========================================================
    // SUMMARY
    // =========================================================
    public int getTotalOrders() {
        return filteredOrders.size();
    }

    public int getTotalAwaitingDispatch() {
        int count = 0;

        for (Orders order : allOrders) {
            if ("Awaiting Dispatch".equals(order.getOrderStatus())) {
                count++;
            }
        }

        return count;
    }

    public int getTotalProductsToIssue() {
        int total = 0;

        for (OrderDetails detail : allOrderDetails) {
            if (detail.getOrderId() != null
                    && "Awaiting Dispatch".equals(
                            detail.getOrderId().getOrderStatus())) {
                total += detail.getQuantity();
            }
        }

        return total;
    }

    // =========================================================
    // PAGINATION
    // =========================================================
    public List<Orders> getPagedOrders() {
        int start = (currentPage - 1) * PAGE_SIZE;
        int end = Math.min(start + PAGE_SIZE, filteredOrders.size());

        if (start >= filteredOrders.size() && currentPage > 1) {
            currentPage = getTotalPages();
            start = (currentPage - 1) * PAGE_SIZE;
            end = Math.min(start + PAGE_SIZE, filteredOrders.size());
        }

        if (filteredOrders.isEmpty()) {
            return new ArrayList<>();
        }

        return new ArrayList<>(filteredOrders.subList(start, end));
    }

    public int getTotalPages() {
        return Math.max(1,
                (int) Math.ceil((double) filteredOrders.size() / PAGE_SIZE));
    }

    public void nextPage() {
        if (currentPage < getTotalPages()) {
            currentPage++;
        }
    }

    public void previousPage() {
        if (currentPage > 1) {
            currentPage--;
        }
    }

    public boolean isFirstPage() {
        return currentPage <= 1;
    }

    public boolean isLastPage() {
        return currentPage >= getTotalPages();
    }

    public int getFirstRecord() {
        return filteredOrders.isEmpty()
                ? 0
                : (currentPage - 1) * PAGE_SIZE + 1;
    }

    public int getLastRecord() {
        return Math.min(currentPage * PAGE_SIZE, filteredOrders.size());
    }

    // =========================================================
    // HELPERS
    // =========================================================
    private void addMessage(FacesMessage.Severity severity,
            String title, String message) {

        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(severity, title, message));
    }

    public String formatStatus(String status) {
        if (status == null) {
            return "Unknown";
        }

        return status.replace("_", " ");
    }

    public String getStatusStyle(String status) {
        if (status == null) {
            return "unknown";
        }

        switch (status) {
            case "Pending":
                return "pending";
            case "Awaiting Dispatch":
                return "awaiting";
            case "Ready to Ship":
                return "ready";
            case "Delivering":
                return "delivering";
            case "Completed":
                return "completed";
            case "Cancelled":
                return "cancelled";
            default:
                return "unknown";
        }
    }

    // =========================================================
    // GETTERS / SETTERS
    // =========================================================
    public List<Orders> getFilteredOrders() {
        return filteredOrders;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public String getSelectedOrderId() {
        return selectedOrderId;
    }

    public void setSelectedOrderId(String selectedOrderId) {
        this.selectedOrderId = selectedOrderId;
    }

    public Orders getSelectedOrder() {
        return selectedOrder;
    }

    public List<ImeiOption> getImeiOptions(String orderDetailId) {

        List<ImeiOption> options = imeiOptions.get(orderDetailId);

        return options == null
                ? Collections.emptyList()
                : options;
    }

    private List<String> getSelectedImeiIdsForDetail(String orderDetailId) {

        List<String> selected = new ArrayList<>();

        List<ImeiOption> options = imeiOptions.get(orderDetailId);

        if (options == null) {
            return selected;
        }

        for (ImeiOption option : options) {

            if (option.isSelected()) {
                selected.add(option.getImeiId());
            }
        }

        return selected;
    }

    public int getSelectedImeiCountForDisplay(String orderDetailId) {

        return getSelectedImeiIdsForDetail(orderDetailId).size();
    }

    public int getCurrentPage() {
        return currentPage;
    }

    public boolean getFirstPage() {
        return isFirstPage();
    }

    public boolean getLastPage() {
        return isLastPage();
    }
}
