package com.TechZoneStore.mbeans.warehouse;

import com.TechZoneStore.ebeans.GoodsReceipts;
import com.TechZoneStore.ebeans.GoodsReceiptDetails;
import com.TechZoneStore.sbeans.GoodsReceiptsFacadeLocal;
import com.TechZoneStore.sbeans.GoodsReceiptDetailsFacadeLocal;

import jakarta.ejb.EJB;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import java.util.Collection;

@Named("goodsReceiptHistoryMB")
@ViewScoped
public class GoodsReceiptHistoryMB implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB
    private GoodsReceiptsFacadeLocal goodsReceiptsFacade;

    @EJB
    private GoodsReceiptDetailsFacadeLocal detailsFacade;

    private List<GoodsReceipts> allReceipts = new ArrayList<>();
    private List<GoodsReceipts> filteredReceipts = new ArrayList<>();
    private Map<String, List<GoodsReceiptDetails>> detailsByReceiptId = new HashMap<>();

    private String keyword;
    private String statusFilter = "ALL";
    private String inspectionFilter = "ALL";

    private Date fromDate;
    private Date toDate;

    private int currentPage = 1;
    private int pageSize = 8;

    private boolean initialized;

    // =========================
    // INITIALIZE
    // =========================
    public void init() {
        if (initialized) {
            return;
        }

        loadData();
        initialized = true;
    }

    public void loadData() {
        try {
            allReceipts = goodsReceiptsFacade.findAll();

            if (allReceipts == null) {
                allReceipts = new ArrayList<>();
            }

            detailsByReceiptId = new HashMap<>();
            List<GoodsReceiptDetails> allDetails = detailsFacade.findAll();
            if (allDetails != null) {
                for (GoodsReceiptDetails d : allDetails) {
                    if (d != null && d.getReceiptId() != null && d.getReceiptId().getReceiptId() != null) {
                        detailsByReceiptId
                                .computeIfAbsent(d.getReceiptId().getReceiptId(), k -> new ArrayList<>())
                                .add(d);
                    }
                }
            }

            allReceipts.sort(
                    Comparator.comparing(
                            GoodsReceipts::getReceiptDate,
                            Comparator.nullsLast(Comparator.reverseOrder())
                    )
            );

            applyFilters();

        } catch (Exception e) {
            allReceipts = new ArrayList<>();
            filteredReceipts = new ArrayList<>();
            e.printStackTrace();
        }
    }

    // =========================
    // FILTER
    // =========================
    public void applyFilters() {
        String search = keyword == null
                ? ""
                : keyword.trim().toLowerCase(Locale.ROOT);

        filteredReceipts = allReceipts.stream()
                .filter(receipt -> {
                    if (receipt == null) {
                        return false;
                    }

                    // Search receipt ID, delivery note, supplier
                    if (!search.isEmpty()) {
                        String receiptId = safe(receipt.getReceiptId());
                        String deliveryNote
                                = safe(receipt.getSupplierDeliveryNote());

                        String supplierName = "";

                        if (receipt.getSupplierId() != null) {
                            supplierName = safe(
                                    receipt.getSupplierId().getSupplierName()
                            );
                        }

                        boolean matched
                                = receiptId.toLowerCase(Locale.ROOT).contains(search)
                                || deliveryNote.toLowerCase(Locale.ROOT).contains(search)
                                || supplierName.toLowerCase(Locale.ROOT).contains(search);

                        if (!matched) {
                            return false;
                        }
                    }

                    // Status filter
                    if (!"ALL".equals(statusFilter)) {
                        if (!Objects.equals(
                                normalize(receipt.getReceiptStatus()),
                                normalize(statusFilter))) {
                            return false;
                        }
                    }

                    // Date filter
                    Date receiptDate = receipt.getReceiptDate();

                    if (fromDate != null) {
                        if (receiptDate == null
                                || receiptDate.before(startOfDay(fromDate))) {
                            return false;
                        }
                    }

                    if (toDate != null) {
                        if (receiptDate == null
                                || receiptDate.after(endOfDay(toDate))) {
                            return false;
                        }
                    }

                    // Inspection filter
                    if (!"ALL".equals(inspectionFilter)) {
                        String inspection = getInspectionStatus(receipt);

                        if (!inspectionFilter.equals(inspection)) {
                            return false;
                        }
                    }

                    return true;
                })
                .collect(Collectors.toList());

        currentPage = 1;
    }

    public void resetFilters() {
        keyword = null;
        statusFilter = "ALL";
        inspectionFilter = "ALL";
        fromDate = null;
        toDate = null;

        applyFilters();
    }

    // =========================
    // PAGINATION
    // =========================
    public List<GoodsReceipts> getPagedReceipts() {
        if (filteredReceipts == null || filteredReceipts.isEmpty()) {
            return Collections.emptyList();
        }

        int start = (currentPage - 1) * pageSize;
        int end = Math.min(start + pageSize, filteredReceipts.size());

        if (start >= filteredReceipts.size()) {
            return Collections.emptyList();
        }

        return filteredReceipts.subList(start, end);
    }

    public int getTotalPages() {
        if (filteredReceipts == null || filteredReceipts.isEmpty()) {
            return 1;
        }

        return (int) Math.ceil(
                (double) filteredReceipts.size() / pageSize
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

    public void goToPage(int page) {
        if (page >= 1 && page <= getTotalPages()) {
            currentPage = page;
        }
    }

    public boolean isFirstPage() {
        return currentPage <= 1;
    }

    public boolean isLastPage() {
        return currentPage >= getTotalPages();
    }

    public int getFirstRecord() {
        if (filteredReceipts.isEmpty()) {
            return 0;
        }

        return (currentPage - 1) * pageSize + 1;
    }

    public int getLastRecord() {
        return Math.min(
                currentPage * pageSize,
                filteredReceipts.size()
        );
    }

    // =========================
    // SUMMARY
    // =========================
    public int getTotalReceipts() {
        return allReceipts.size();
    }

    public int getConfirmedReceipts() {
        return (int) allReceipts.stream()
                .filter(r -> "Confirmed".equalsIgnoreCase(
                safe(r.getReceiptStatus())
        ))
                .count();
    }

    public int getInspectingReceipts() {
        return (int) allReceipts.stream()
                .filter(r -> "Inspecting".equalsIgnoreCase(
                safe(r.getReceiptStatus())
        ))
                .count();
    }

    public int getCancelledReceipts() {
        return (int) allReceipts.stream()
                .filter(r -> "Cancelled".equalsIgnoreCase(
                safe(r.getReceiptStatus())
        ))
                .count();
    }

    public int getTodayReceipts() {
        Date todayStart = startOfDay(new Date());
        Date todayEnd = endOfDay(new Date());

        return (int) allReceipts.stream()
                .filter(r -> r.getReceiptDate() != null)
                .filter(r -> !r.getReceiptDate().before(todayStart)
                && !r.getReceiptDate().after(todayEnd))
                .count();
    }

    // =========================
    // RECEIPT DETAILS
    // =========================
    public List<GoodsReceiptDetails> getDetails(GoodsReceipts receipt) {
        if (receipt == null || receipt.getReceiptId() == null) {
            return Collections.emptyList();
        }
        List<GoodsReceiptDetails> list = detailsByReceiptId.get(receipt.getReceiptId());
        if (list != null) {
            return list;
        }
        CollectionHelper helper = new CollectionHelper(
                receipt.getGoodsReceiptDetailsCollection()
        );
        return helper.getDetails();
    }

    public int getTotalQuantity(GoodsReceipts receipt) {
        return getDetails(receipt).stream()
                .mapToInt(GoodsReceiptDetails::getQuantityReceived)
                .sum();
    }

    public int getAcceptedQuantity(GoodsReceipts receipt) {
        return getDetails(receipt).stream()
                .mapToInt(GoodsReceiptDetails::getQuantityAccepted)
                .sum();
    }

    public int getRejectedQuantity(GoodsReceipts receipt) {
        return getDetails(receipt).stream()
                .mapToInt(GoodsReceiptDetails::getQuantityRejected)
                .sum();
    }

    public int getProductCount(GoodsReceipts receipt) {
        return getDetails(receipt).size();
    }

    // =========================
    // INSPECTION STATUS
    // =========================
    public String getInspectionStatus(GoodsReceipts receipt) {
        List<GoodsReceiptDetails> details = getDetails(receipt);

        if (details.isEmpty()) {
            return "NO_DETAILS";
        }

        int totalReceived = 0;
        int totalAccepted = 0;
        int totalRejected = 0;

        for (GoodsReceiptDetails detail : details) {
            totalReceived += detail.getQuantityReceived();
            totalAccepted += detail.getQuantityAccepted();
            totalRejected += detail.getQuantityRejected();
        }

        if (totalRejected > 0) {
            return "ISSUE";
        }

        if (totalAccepted == totalReceived) {
            return "COMPLETED";
        }

        return "PENDING";
    }

    public String getInspectionLabel(GoodsReceipts receipt) {
        switch (getInspectionStatus(receipt)) {
            case "COMPLETED":
                return "Completed";
            case "ISSUE":
                return "Has Issues";
            case "PENDING":
                return "Pending Inspection";
            default:
                return "No Details";
        }
    }

    // =========================
    // FORMAT
    // =========================
    public String formatDate(Date date) {
        if (date == null) {
            return "-";
        }

        return new SimpleDateFormat("dd/MM/yyyy").format(date);
    }

    public String formatDateTime(Date date) {
        if (date == null) {
            return "-";
        }

        return new SimpleDateFormat("dd/MM/yyyy HH:mm").format(date);
    }

    public String formatStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            return "-";
        }

        return status;
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    private String normalize(String value) {
        return value == null
                ? ""
                : value.trim().toLowerCase(Locale.ROOT);
    }

    private Date startOfDay(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTime();
    }

    private Date endOfDay(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        return calendar.getTime();
    }

    // =========================
    // GETTERS / SETTERS
    // =========================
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

    public String getInspectionFilter() {
        return inspectionFilter;
    }

    public void setInspectionFilter(String inspectionFilter) {
        this.inspectionFilter = inspectionFilter;
    }

    public Date getFromDate() {
        return fromDate;
    }

    public void setFromDate(Date fromDate) {
        this.fromDate = fromDate;
    }

    public Date getToDate() {
        return toDate;
    }

    public void setToDate(Date toDate) {
        this.toDate = toDate;
    }

    public int getCurrentPage() {
        return currentPage;
    }

    public void setCurrentPage(int currentPage) {
        this.currentPage = currentPage;
    }

    public int getPageSize() {
        return pageSize;
    }

    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }

    public List<GoodsReceipts> getAllReceipts() {
        return allReceipts;
    }

    public List<GoodsReceipts> getFilteredReceipts() {
        return filteredReceipts;
    }

    // Helper to safely handle entity collection
    private static class CollectionHelper {

        private final java.util.Collection<GoodsReceiptDetails> source;

        CollectionHelper(
                java.util.Collection<GoodsReceiptDetails> source) {
            this.source = source;
        }

        List<GoodsReceiptDetails> getDetails() {
            if (source == null) {
                return Collections.emptyList();
            }

            return new ArrayList<>(source);
        }
    }

    public boolean getFirstPage() {
        return isFirstPage();
    }

    public boolean getLastPage() {
        return isLastPage();
    }
}
