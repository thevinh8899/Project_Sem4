package com.TechZoneStore.mbeans.warehouse;

import com.TechZoneStore.ebeans.Orders;
import com.TechZoneStore.sbeans.OrdersFacadeLocal;
import jakarta.ejb.EJB;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Named("dispatchQueueMB")
@ViewScoped
public class DispatchQueueMB implements Serializable {

    private static final long serialVersionUID = 1L;

    private static final int PAGE_SIZE = 8;

    @EJB
    private OrdersFacadeLocal ordersFacade;

    private List<Orders> allOrders = new ArrayList<>();
    private List<Orders> filteredOrders = new ArrayList<>();

    private String keyword = "";
    private String statusFilter = "Awaiting Dispatch";

    private int currentPage = 1;

    // =========================================================
    // INITIALIZATION
    // =========================================================
    @jakarta.annotation.PostConstruct
    public void init() {
        loadOrders();
    }

    public void loadOrders() {
        List<Orders> result = ordersFacade.findAll();

        if (result == null) {
            allOrders = new ArrayList<>();
        } else {
            allOrders = new ArrayList<>(result);
        }

        allOrders.sort(
                Comparator.comparing(
                        Orders::getOrderDate,
                        Comparator.nullsLast(Comparator.reverseOrder())
                )
        );

        applyFilters();
    }

    // =========================================================
    // FILTER
    // =========================================================
    public void applyFilters() {
        String search = keyword == null
                ? ""
                : keyword.trim().toLowerCase(Locale.ROOT);

        filteredOrders = allOrders.stream()
                .filter(order -> {
                    if (search.isEmpty()) {
                        return true;
                    }

                    return contains(order.getOrderId(), search)
                            || contains(order.getOrderAddress(), search)
                            || contains(order.getOrderType(), search);
                })
                .filter(order -> {
                    if (statusFilter == null
                            || statusFilter.isEmpty()
                            || "ALL".equals(statusFilter)) {
                        return true;
                    }

                    return statusFilter.equalsIgnoreCase(
                            order.getOrderStatus()
                    );
                })
                .collect(Collectors.toList());

        currentPage = 1;
    }

    public void resetFilters() {
        keyword = "";
        statusFilter = "Awaiting Dispatch";
        applyFilters();
    }

    private boolean contains(String value, String search) {
        return value != null
                && value.toLowerCase(Locale.ROOT).contains(search);
    }

    // =========================================================
    // PAGINATION
    // =========================================================
    public List<Orders> getPagedOrders() {
        if (filteredOrders == null || filteredOrders.isEmpty()) {
            return new ArrayList<>();
        }

        int start = (currentPage - 1) * PAGE_SIZE;
        int end = Math.min(start + PAGE_SIZE, filteredOrders.size());

        if (start >= filteredOrders.size()) {
            currentPage = getTotalPages();
            start = (currentPage - 1) * PAGE_SIZE;
            end = Math.min(start + PAGE_SIZE, filteredOrders.size());
        }

        return filteredOrders.subList(start, end);
    }

    public int getTotalPages() {
        if (filteredOrders == null || filteredOrders.isEmpty()) {
            return 1;
        }

        return (int) Math.ceil(
                (double) filteredOrders.size() / PAGE_SIZE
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
        return filteredOrders == null || filteredOrders.isEmpty()
                ? 0
                : (currentPage - 1) * PAGE_SIZE + 1;
    }

    public int getLastRecord() {
        return filteredOrders == null || filteredOrders.isEmpty()
                ? 0
                : Math.min(currentPage * PAGE_SIZE, filteredOrders.size());
    }

    // =========================================================
    // SUMMARY
    // =========================================================
    public int getTotalOrders() {
        return allOrders.size();
    }

    public int getAwaitingDispatchCount() {
        return countByStatus("Awaiting Dispatch");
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
        return (int) allOrders.stream()
                .filter(order -> status.equalsIgnoreCase(
                order.getOrderStatus() == null
                ? ""
                : order.getOrderStatus()
        ))
                .count();
    }

    // =========================================================
    // DISPLAY HELPERS
    // =========================================================
    public String formatDate(Date date) {
        if (date == null) {
            return "-";
        }

        return new SimpleDateFormat(
                "dd/MM/yyyy HH:mm"
        ).format(date);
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
    public List<Orders> getAllOrders() {
        return allOrders;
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
