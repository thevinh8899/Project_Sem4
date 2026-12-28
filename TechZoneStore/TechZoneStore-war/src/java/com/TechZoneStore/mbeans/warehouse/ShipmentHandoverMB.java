package com.TechZoneStore.mbeans.warehouse;

import com.TechZoneStore.ebeans.Orders;
import com.TechZoneStore.sbeans.OrdersFacadeLocal;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;

@Named("shipmentHandoverMB")
@ViewScoped
public class ShipmentHandoverMB implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final int PAGE_SIZE = 8;

    @EJB
    private OrdersFacadeLocal ordersFacade;

    private List<Orders> orders = new ArrayList<>();
    private List<Orders> filteredOrders = new ArrayList<>();

    private String keyword;
    private String statusFilter = "Ready to Ship";
    private int currentPage = 1;

    @PostConstruct
    public void init() {
        loadOrders();
    }

    public void loadOrders() {
        orders = ordersFacade.findAll();

        if (orders == null) {
            orders = new ArrayList<>();
        }

        orders.sort(
            Comparator.comparing(
                Orders::getOrderDate,
                Comparator.nullsLast(Comparator.reverseOrder())
            )
        );

        applyFilters();
    }

    public void applyFilters() {
        filteredOrders = new ArrayList<>();

        String search = keyword == null
                ? ""
                : keyword.trim().toLowerCase(Locale.ROOT);

        for (Orders order : orders) {
            if (order == null) {
                continue;
            }

            String status = order.getOrderStatus();

            boolean matchesStatus =
                    "ALL".equals(statusFilter)
                    || (status != null && status.equals(statusFilter));

            String orderId = order.getOrderId() == null
                    ? ""
                    : order.getOrderId().toLowerCase(Locale.ROOT);

            String address = order.getOrderAddress() == null
                    ? ""
                    : order.getOrderAddress().toLowerCase(Locale.ROOT);

            boolean matchesKeyword =
                    search.isEmpty()
                    || orderId.contains(search)
                    || address.contains(search);

            if (matchesStatus && matchesKeyword) {
                filteredOrders.add(order);
            }
        }

        currentPage = 1;
    }

    public void resetFilters() {
        keyword = "";
        statusFilter = "Ready to Ship";
        applyFilters();
    }

    /**
     * Confirm that an order has actually been handed over
     * to the delivery process.
     *
     * This only updates Orders.orderStatus because the current
     * database has no shipment/handover record.
     */
    public void confirmHandover(Orders order) {
        if (order == null || order.getOrderId() == null) {
            addMessage(FacesMessage.SEVERITY_ERROR,
                    "Unable to process",
                    "Invalid order.");
            return;
        }

        if (!"Ready to Ship".equals(order.getOrderStatus())) {
            addMessage(FacesMessage.SEVERITY_WARN,
                    "Order not eligible",
                    "Only orders with Ready to Ship status can be handed over.");
            return;
        }

        try {
            order.setOrderStatus("Delivering");
            ordersFacade.edit(order);

            addMessage(FacesMessage.SEVERITY_INFO,
                    "Handover confirmed",
                    "Order " + order.getOrderId()
                    + " has been moved to Delivering.");

            loadOrders();

        } catch (Exception e) {
            addMessage(FacesMessage.SEVERITY_ERROR,
                    "Handover failed",
                    "Could not update the order status.");
        }
    }

    private void addMessage(
            FacesMessage.Severity severity,
            String summary,
            String detail) {

        FacesContext.getCurrentInstance().addMessage(
                null,
                new FacesMessage(severity, summary, detail)
        );
    }

    public List<Orders> getPagedOrders() {
        int total = filteredOrders.size();

        if (total == 0) {
            currentPage = 1;
            return new ArrayList<>();
        }

        int totalPages = getTotalPages();

        if (currentPage > totalPages) {
            currentPage = totalPages;
        }

        int start = (currentPage - 1) * PAGE_SIZE;
        int end = Math.min(start + PAGE_SIZE, total);

        return filteredOrders.subList(start, end);
    }

    public int getTotalPages() {
        return Math.max(
                1,
                (int) Math.ceil((double) filteredOrders.size() / PAGE_SIZE)
        );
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

    public int getTotalOrders() {
        return orders.size();
    }

    public int getReadyToShipCount() {
        return countByStatus("Ready to Ship");
    }

    public int getDeliveringCount() {
        return countByStatus("Delivering");
    }

    public int getCompletedCount() {
        return countByStatus("Completed");
    }

    private int countByStatus(String status) {
        int count = 0;

        for (Orders order : orders) {
            if (order != null && status.equals(order.getOrderStatus())) {
                count++;
            }
        }

        return count;
    }

    public String formatDate(Date date) {
        if (date == null) {
            return "-";
        }

        return new SimpleDateFormat("dd/MM/yyyy").format(date);
    }

    public String formatStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            return "Unknown";
        }

        return status;
    }

    public String getStatusStyle(String status) {
        if (status == null) {
            return "unknown";
        }

        switch (status) {
            case "Ready to Ship":
                return "ready";

            case "Delivering":
                return "delivering";

            case "Completed":
                return "completed";

            default:
                return "unknown";
        }
    }

    // Getters and Setters

    public List<Orders> getOrders() {
        return orders;
    }

    public List<Orders> getFilteredOrders() {
        return filteredOrders;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public String getStatusFilter() {
        return statusFilter;
    }

    public void setStatusFilter(String statusFilter) {
        this.statusFilter = statusFilter;
    }

    public int getCurrentPage() {
        return currentPage;
    }

    public void setCurrentPage(int currentPage) {
        this.currentPage = currentPage;
    }
}