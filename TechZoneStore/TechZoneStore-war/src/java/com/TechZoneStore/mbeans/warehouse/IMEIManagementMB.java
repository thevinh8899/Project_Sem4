package com.TechZoneStore.mbeans.warehouse;

import com.TechZoneStore.ebeans.ProductIMEI;
import com.TechZoneStore.sbeans.ProductIMEIFacadeLocal;

import jakarta.annotation.PostConstruct;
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

@Named("imeiManagementMB")
@ViewScoped
public class IMEIManagementMB implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB
    private ProductIMEIFacadeLocal imeiFacade;

    private List<ProductIMEI> allImeis = new ArrayList<>();
    private List<ProductIMEI> filteredImeis = new ArrayList<>();

    private String keyword;
    private String statusFilter = "ALL";

    private int currentPage = 1;
    private int pageSize = 10;

    @PostConstruct
    public void init() {
        loadImeis();
    }

    // =========================================================
    // LOAD DATA
    // =========================================================

    public void loadImeis() {
        try {
            List<ProductIMEI> data = imeiFacade.findAll();

            allImeis = data != null
                    ? new ArrayList<>(data)
                    : new ArrayList<>();

            allImeis.sort(
                    Comparator.comparing(
                            ProductIMEI::getImportDate,
                            Comparator.nullsLast(Comparator.reverseOrder())
                    )
            );

            applyFilters();

        } catch (Exception e) {
            allImeis = new ArrayList<>();
            filteredImeis = new ArrayList<>();
            e.printStackTrace();
        }
    }

    // =========================================================
    // FILTER
    // =========================================================

    public void applyFilters() {
        String search = keyword == null
                ? ""
                : keyword.trim().toLowerCase(Locale.ROOT);

        filteredImeis = allImeis.stream()
                .filter(imei -> matchesKeyword(imei, search))
                .filter(imei -> matchesStatus(imei))
                .collect(Collectors.toList());

        currentPage = 1;
    }

    private boolean matchesKeyword(ProductIMEI imei, String search) {
        if (search.isEmpty()) {
            return true;
        }

        String imeiNumber = safe(imei.getImeiNumber());

        String productName = imei.getProductId() != null
                ? safe(imei.getProductId().getProductName())
                : "";

        String brandName = imei.getProductId() != null
                ? safe(imei.getProductId().getBrandName())
                : "";

        return imeiNumber.toLowerCase(Locale.ROOT).contains(search)
                || productName.toLowerCase(Locale.ROOT).contains(search)
                || brandName.toLowerCase(Locale.ROOT).contains(search);
    }

    private boolean matchesStatus(ProductIMEI imei) {
        if (statusFilter == null || "ALL".equals(statusFilter)) {
            return true;
        }

        return statusFilter.equalsIgnoreCase(
                safe(imei.getImeiStatus())
        );
    }

    public void resetFilters() {
        keyword = null;
        statusFilter = "ALL";
        currentPage = 1;

        applyFilters();
    }

    private String safe(Object value) {
        return value == null ? "" : value.toString();
    }

    // =========================================================
    // PAGINATION
    // =========================================================

    public List<ProductIMEI> getPagedImeis() {
        int fromIndex = (currentPage - 1) * pageSize;

        if (fromIndex >= filteredImeis.size()) {
            return new ArrayList<>();
        }

        int toIndex = Math.min(
                fromIndex + pageSize,
                filteredImeis.size()
        );

        return filteredImeis.subList(fromIndex, toIndex);
    }

    public int getTotalPages() {
        if (filteredImeis.isEmpty()) {
            return 1;
        }

        return (int) Math.ceil(
                (double) filteredImeis.size() / pageSize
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
        return filteredImeis.isEmpty()
                ? 0
                : (currentPage - 1) * pageSize + 1;
    }

    public int getLastRecord() {
        return Math.min(
                currentPage * pageSize,
                filteredImeis.size()
        );
    }

    // =========================================================
    // SUMMARY
    // =========================================================

    public int getTotalImeis() {
        return allImeis.size();
    }

    public int getInStockCount() {
        return countByStatus("In_Stock");
    }

    public int getReservedCount() {
        return countByStatus("Reserved");
    }

    public int getSoldCount() {
        return countByStatus("Sold");
    }

    public int getWarrantyCount() {
        return countByStatus("Warranty");
    }

    public int getDefectiveCount() {
        return countByStatus("Defective");
    }

    public int getReturnedCount() {
        return countByStatus("Returned_To_Supplier");
    }

    private int countByStatus(String status) {
        return (int) allImeis.stream()
                .filter(imei -> status.equalsIgnoreCase(
                        safe(imei.getImeiStatus())
                ))
                .count();
    }

    // =========================================================
    // DISPLAY HELPERS
    // =========================================================

    public String getProductName(ProductIMEI imei) {
        if (imei == null || imei.getProductId() == null) {
            return "N/A";
        }

        return safe(imei.getProductId().getProductName());
    }

    public String getBrandName(ProductIMEI imei) {
        if (imei == null || imei.getProductId() == null) {
            return "N/A";
        }

        return safe(imei.getProductId().getBrandName());
    }

    public String formatStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            return "Unknown";
        }

        switch (status) {
            case "In_Stock":
                return "In Stock";

            case "Reserved":
                return "Reserved";

            case "Sold":
                return "Sold";

            case "Warranty":
                return "Warranty";

            case "Defective":
                return "Defective";

            case "Returned_To_Supplier":
                return "Returned to Supplier";

            default:
                return status.replace("_", " ");
        }
    }

    public String getStatusStyle(String status) {
        if (status == null) {
            return "unknown";
        }

        switch (status) {
            case "In_Stock":
                return "in-stock";

            case "Reserved":
                return "reserved";

            case "Sold":
                return "sold";

            case "Warranty":
                return "warranty";

            case "Defective":
                return "defective";

            case "Returned_To_Supplier":
                return "returned";

            default:
                return "unknown";
        }
    }

    public String formatDate(Date date) {
        if (date == null) {
            return "—";
        }

        return new SimpleDateFormat("dd/MM/yyyy").format(date);
    }

    // =========================================================
    // GETTERS / SETTERS
    // =========================================================

    public List<ProductIMEI> getAllImeis() {
        return allImeis;
    }

    public List<ProductIMEI> getFilteredImeis() {
        return filteredImeis;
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

    public int getPageSize() {
        return pageSize;
    }

    public void setPageSize(int pageSize) {
        if (pageSize > 0) {
            this.pageSize = pageSize;
            currentPage = 1;
        }
    }
}