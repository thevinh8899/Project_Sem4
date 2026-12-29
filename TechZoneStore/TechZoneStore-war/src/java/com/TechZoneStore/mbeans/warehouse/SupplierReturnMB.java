package com.TechZoneStore.mbeans.warehouse;

import com.TechZoneStore.ebeans.*;
import com.TechZoneStore.sbeans.*;

import jakarta.ejb.EJB;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.transaction.Transactional;

import java.io.Serializable;
import java.sql.Date;
import java.time.LocalDate;
import java.time.Instant;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Named("supplierReturnMB")
@ViewScoped
public class SupplierReturnMB implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB
    private SuppliersFacadeLocal suppliersFacade;

    @EJB
    private GoodsReceiptsFacadeLocal goodsReceiptsFacade;

    @EJB
    private GoodsReceiptDetailsFacadeLocal receiptDetailsFacade;

    @EJB
    private SupplierReturnsFacadeLocal supplierReturnsFacade;

    @EJB
    private SupplierReturnDetailsFacadeLocal returnDetailsFacade;

    @EJB
    private ProductIMEIFacadeLocal productIMEIFacade;

    @EJB
    private InventoryFacadeLocal inventoryFacade;

    @Inject
    private com.TechZoneStore.mbeans.AuthMB authMB;

    private List<Suppliers> suppliers;
    private List<GoodsReceipts> receipts;
    private List<SupplierReturns> returnHistory;

    private String selectedSupplierId;
    private String selectedReceiptId;
    private String selectedReason;
    private String description;

    private LocalDate returnDate = LocalDate.now();

    private List<ReturnLine> returnLines = new ArrayList<>();

    private String keyword;
    private String statusFilter;
    private LocalDate dateFilter;

    private int page = 1;
    private final int pageSize = 10;

    private boolean initialized;

    // =========================================================
    // EDIT MODE
    // =========================================================
    private String selectedReturnId;
    private boolean editMode;

    public boolean isEditMode() {
        return editMode;
    }

    public String getSelectedReturnId() {
        return selectedReturnId;
    }

    // =========================================================
    // INITIALIZATION
    // =========================================================
    public void init() {
        if (initialized) {
            return;
        }

        initialized = true;

        suppliers = suppliersFacade.findAll()
                .stream()
                .filter(s -> Boolean.TRUE.equals(s.getActive()))
                .sorted(Comparator.comparing(
                        Suppliers::getSupplierName,
                        Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                .collect(Collectors.toList());

        receipts = goodsReceiptsFacade.findAll();

        refreshHistory();

        addProductLine();
    }

    // =========================================================
    // SUPPLIER / RECEIPT
    // =========================================================
    public void onSupplierChange() {
        selectedReceiptId = null;
        returnLines.clear();
        addProductLine();
    }

    public void onReceiptChange() {
        returnLines.clear();
        addProductLine();
    }

    public List<GoodsReceipts> getFilteredReceipts() {
        if (!initialized) {
            init();
        }

        if (selectedSupplierId == null || selectedSupplierId.isBlank()) {
            return new ArrayList<>();
        }

        return receipts.stream()
                .filter(r -> r.getSupplierId() != null)
                .filter(r -> selectedSupplierId.equals(
                r.getSupplierId().getSupplierId()))
                .filter(r -> !"Cancelled".equalsIgnoreCase(
                r.getReceiptStatus()))
                .sorted(Comparator.comparing(
                        GoodsReceipts::getReceiptDate,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .collect(Collectors.toList());
    }

    public List<GoodsReceiptDetails> getReceiptDetails() {
        if (!initialized) {
            init();
        }

        if (selectedReceiptId == null || selectedReceiptId.isBlank()) {
            return new ArrayList<>();
        }

        return receiptDetailsFacade.findAll().stream()
                .filter(d -> d.getReceiptId() != null)
                .filter(d -> selectedReceiptId.equals(
                d.getReceiptId().getReceiptId()))
                .filter(d -> d.getQuantityAccepted() > 0)
                .collect(Collectors.toList());
    }

    // =========================================================
    // RETURN LINES
    // =========================================================
    public void addProductLine() {
        returnLines.add(new ReturnLine());
    }

    public void removeProductLine(int index) {
        if (index >= 0 && index < returnLines.size()) {
            returnLines.remove(index);
        }
    }

    public void onProductChange(ReturnLine line) {
        if (line != null) {
            line.setSelectedImeiIds(new ArrayList<>());
        }
    }

    public List<ProductIMEI> getAvailableImeis(ReturnLine line) {
        if (line == null
                || line.getReceiptDetailId() == null
                || line.getReceiptDetailId().isBlank()) {
            return new ArrayList<>();
        }

        GoodsReceiptDetails detail = findReceiptDetail(
                line.getReceiptDetailId());

        if (detail == null
                || detail.getProductId() == null
                || !Boolean.TRUE.equals(
                        detail.getProductId().getIsSerialized())) {
            return new ArrayList<>();
        }

        return productIMEIFacade.findAll().stream()
                .filter(i -> i.getReceiptDetailId() != null)
                .filter(i -> line.getReceiptDetailId().equals(
                i.getReceiptDetailId().getReceiptDetailId()))
                .filter(i -> "Defective".equalsIgnoreCase(
                i.getImeiStatus()))
                .collect(Collectors.toList());
    }

    private GoodsReceiptDetails findReceiptDetail(String id) {
        if (id == null) {
            return null;
        }

        return receiptDetailsFacade.findAll().stream()
                .filter(d -> id.equals(d.getReceiptDetailId()))
                .findFirst()
                .orElse(null);
    }

    public String getProductName(ReturnLine line) {
        if (line == null) {
            return "";
        }

        GoodsReceiptDetails detail = findReceiptDetail(
                line.getReceiptDetailId());

        return detail != null && detail.getProductId() != null
                ? detail.getProductId().getProductName()
                : "";
    }

    public String getProductId(ReturnLine line) {
        if (line == null) {
            return "";
        }

        GoodsReceiptDetails detail = findReceiptDetail(
                line.getReceiptDetailId());

        return detail != null && detail.getProductId() != null
                ? detail.getProductId().getProductId()
                : "";
    }

    public int getRemainingQuantity(ReturnLine line) {
        if (line == null) {
            return 0;
        }

        GoodsReceiptDetails detail = findReceiptDetail(line.getReceiptDetailId());

        if (detail == null) {
            return 0;
        }

        return getRemainingReturnableQuantity(detail.getReceiptDetailId());
    }

    public boolean isSerialized(ReturnLine line) {
        if (line == null) {
            return false;
        }

        GoodsReceiptDetails detail = findReceiptDetail(
                line.getReceiptDetailId());

        return detail != null
                && detail.getProductId() != null
                && Boolean.TRUE.equals(
                        detail.getProductId().getIsSerialized());
    }

    // =========================================================
    // CREATE / UPDATE
    // =========================================================
    public void saveDraft() {
        saveReturn("Draft");
    }

    public void submitReturn() {
        saveReturn("Pending");
    }

    private void saveReturn(String status) {

        boolean validateImeis = "Pending".equalsIgnoreCase(status);

        if (!validateReturn(validateImeis)) {
            return;
        }

        try {
            Accounts account = authMB.getCurrentAccount();

            if (account == null || account.getEmployeeId() == null) {
                addMessage(FacesMessage.SEVERITY_ERROR,
                        "Unable to identify the currently logged-in employee.");
                return;
            }

            Suppliers supplier = findSupplier(selectedSupplierId);
            GoodsReceipts receipt = findReceipt(selectedReceiptId);

            if (supplier == null || receipt == null) {
                addMessage(FacesMessage.SEVERITY_ERROR,
                        "Invalid supplier or goods receipt.");
                return;
            }

            SupplierReturns entity;

            if (editMode) {
                entity = supplierReturnsFacade.find(selectedReturnId);

                if (entity == null
                        || !"Draft".equalsIgnoreCase(
                                entity.getReturnStatus())) {
                    addMessage(FacesMessage.SEVERITY_ERROR,
                            "This return is no longer in Draft status.");
                    return;
                }

                entity.setReturnDate(Date.valueOf(returnDate));
                entity.setReturnStatus(status);
                entity.setReason(buildReasonText());
                entity.setSupplierId(supplier);
                entity.setReceiptId(receipt);

                supplierReturnsFacade.edit(entity);

                deleteReturnDetails(selectedReturnId);

            } else {
                String returnId = generateReturnId();

                entity = new SupplierReturns();

                entity.setReturnId(returnId);
                entity.setReturnDate(Date.valueOf(returnDate));
                entity.setReturnStatus(status);
                entity.setReason(buildReasonText());
                entity.setSupplierId(supplier);
                entity.setReceiptId(receipt);
                entity.setEmployeeId(account.getEmployeeId());

                supplierReturnsFacade.create(entity);

                selectedReturnId = returnId;
            }

            saveReturnDetails(entity);

            // Update IMEI statuses only after submitting the return.
            if (validateImeis) {
                updateReturnedImeis();
            }

            refreshHistory();
            clearForm();

            addMessage(FacesMessage.SEVERITY_INFO,
                    status.equals("Draft")
                    ? "Supplier return saved as draft successfully."
                    : "Supplier return submitted successfully.");

        } catch (Exception e) {
            e.printStackTrace();

            addMessage(FacesMessage.SEVERITY_ERROR,
                    "Unable to save supplier return: " + e.getMessage());
        }
    }

    private void saveReturnDetails(SupplierReturns parent) {

        int index = 1;

        for (ReturnLine line : returnLines) {

            if (line.getReceiptDetailId() == null
                    || line.getReceiptDetailId().isBlank()) {
                continue;
            }

            GoodsReceiptDetails receiptDetail
                    = findReceiptDetail(line.getReceiptDetailId());

            if (receiptDetail == null) {
                throw new IllegalStateException(
                        "Goods receipt detail not found.");
            }

            SupplierReturnDetails detail
                    = new SupplierReturnDetails();

            detail.setReturnDetailId(
                    generateDetailId(parent.getReturnId(), index++));

            detail.setReturnId(parent);
            detail.setReceiptDetailId(receiptDetail);
            detail.setProductId(receiptDetail.getProductId());
            detail.setQuantityReturned(line.getQuantityReturned());
            detail.setReturnNote(line.getReturnNote());

            returnDetailsFacade.create(detail);
        }
    }

    private void updateReturnedImeis() {

        for (ReturnLine line : returnLines) {

            if (!isSerialized(line)
                    || line.getSelectedImeiIds() == null) {
                continue;
            }

            for (String imeiId : line.getSelectedImeiIds()) {

                ProductIMEI imei = productIMEIFacade.find(imeiId);

                if (imei == null
                        || imei.getReceiptDetailId() == null
                        || !line.getReceiptDetailId().equals(
                                imei.getReceiptDetailId().getReceiptDetailId())
                        || !"Defective".equalsIgnoreCase(
                                imei.getImeiStatus())) {
                    throw new IllegalStateException(
                            "A selected IMEI is no longer available for this return.");
                }

                imei.setImeiStatus("ReturnedToSupplier");
                productIMEIFacade.edit(imei);
            }
        }
    }

    private String buildReasonText() {
        String reasonText = selectedReason == null
                ? ""
                : selectedReason.trim();

        if (description != null && !description.isBlank()) {
            reasonText += " - " + description.trim();
        }

        if (reasonText.length() > 255) {
            reasonText = reasonText.substring(0, 255);
        }

        return reasonText;
    }

    // =========================================================
    // LOAD DRAFT FOR EDIT
    // =========================================================
    public void loadDraftForEdit(String returnId) {

        try {
            SupplierReturns entity = supplierReturnsFacade.find(returnId);

            if (entity == null) {
                addMessage(FacesMessage.SEVERITY_ERROR,
                        "Supplier return not found.");
                return;
            }

            if (!"Draft".equalsIgnoreCase(entity.getReturnStatus())) {
                addMessage(FacesMessage.SEVERITY_ERROR,
                        "Only Draft returns can be edited.");
                return;
            }

            selectedReturnId = entity.getReturnId();
            editMode = true;

            selectedSupplierId = entity.getSupplierId() != null
                    ? entity.getSupplierId().getSupplierId()
                    : null;

            selectedReceiptId = entity.getReceiptId() != null
                    ? entity.getReceiptId().getReceiptId()
                    : null;

            if (entity.getReturnDate() != null) {
                returnDate = Instant.ofEpochMilli(entity.getReturnDate().getTime())
                        .atZone(ZoneId.systemDefault())
                        .toLocalDate();
            } else {
                returnDate = LocalDate.now();
            }

            restoreReason(entity.getReason());

            returnLines.clear();

            List<SupplierReturnDetails> details
                    = getDetailsByReturnId(returnId);

            for (SupplierReturnDetails detail : details) {

                ReturnLine line = new ReturnLine();

                line.setReceiptDetailId(
                        detail.getReceiptDetailId() != null
                        ? detail.getReceiptDetailId().getReceiptDetailId()
                        : null);

                line.setQuantityReturned(detail.getQuantityReturned());
                line.setReturnNote(detail.getReturnNote());

                // IMEI selections are not persisted and must be selected again.
                line.setSelectedImeiIds(new ArrayList<>());

                returnLines.add(line);
            }

            if (returnLines.isEmpty()) {
                addProductLine();
            }

            addMessage(FacesMessage.SEVERITY_INFO,
                    "Draft " + returnId + " loaded into the form.");

        } catch (Exception e) {
            e.printStackTrace();

            addMessage(FacesMessage.SEVERITY_ERROR,
                    "Unable to load Draft return: " + e.getMessage());
        }
    }

    private void restoreReason(String reasonText) {

        selectedReason = null;
        description = null;

        if (reasonText == null || reasonText.isBlank()) {
            return;
        }

        String[] reasons = {
            "Defective",
            "Damaged",
            "Incorrect",
            "Other"
        };

        for (String reason : reasons) {

            if (reasonText.equals(reason)) {
                selectedReason = reason;
                return;
            }

            String prefix = reason + " - ";

            if (reasonText.startsWith(prefix)) {
                selectedReason = reason;
                description = reasonText.substring(prefix.length());
                return;
            }
        }

        selectedReason = "Other";
        description = reasonText;
    }

    // =========================================================
    // CONFIRM DRAFT
    // =========================================================
    public void confirmDraft(String returnId) {

        try {
            SupplierReturns entity = supplierReturnsFacade.find(returnId);

            if (entity == null) {
                addMessage(FacesMessage.SEVERITY_ERROR,
                        "Supplier return not found.");
                return;
            }

            if (!"Draft".equalsIgnoreCase(entity.getReturnStatus())) {
                addMessage(FacesMessage.SEVERITY_ERROR,
                        "Only Draft returns can be confirmed.");
                return;
            }

            List<SupplierReturnDetails> details
                    = getDetailsByReturnId(returnId);

            if (details.isEmpty()) {
                addMessage(FacesMessage.SEVERITY_ERROR,
                        "Draft return has no products.");
                return;
            }

            if (entity.getReceiptId() == null
                    || entity.getSupplierId() == null) {
                addMessage(FacesMessage.SEVERITY_ERROR,
                        "Invalid supplier or goods receipt information.");
                return;
            }

            // Validate the quantity and source of each product.
            for (SupplierReturnDetails detail : details) {

                GoodsReceiptDetails receiptDetail
                        = detail.getReceiptDetailId();

                if (receiptDetail == null
                        || receiptDetail.getReceiptId() == null
                        || !entity.getReceiptId().getReceiptId().equals(
                                receiptDetail.getReceiptId().getReceiptId())) {
                    addMessage(FacesMessage.SEVERITY_ERROR,
                            "Some products do not belong to the selected goods receipt.");
                    return;
                }

                if (detail.getQuantityReturned() <= 0) {
                    addMessage(FacesMessage.SEVERITY_ERROR,
                            "Invalid return quantity.");
                    return;
                }

                int remaining = getRemainingReturnableQuantity(
                        receiptDetail.getReceiptDetailId());

                if (detail.getQuantityReturned() > remaining) {
                    addMessage(FacesMessage.SEVERITY_ERROR,
                            "Return quantity exceeds the remaining returnable quantity. "
                            + "Remaining quantity: " + remaining);
                    return;
                }

                if (detail.getProductId() != null
                        && Boolean.TRUE.equals(
                                detail.getProductId().getIsSerialized())) {
                    addMessage(FacesMessage.SEVERITY_ERROR,
                            "This Draft contains serialized products. "
                            + "Edit the Draft, select the required IMEIs, "
                            + "and submit it from the form.");
                    return;
                }
            }

            entity.setReturnStatus("Pending");
            supplierReturnsFacade.edit(entity);

            refreshHistory();

            addMessage(FacesMessage.SEVERITY_INFO,
                    "Return " + returnId + " successfully confirmed as Pending.");

        } catch (Exception e) {
            e.printStackTrace();

            addMessage(FacesMessage.SEVERITY_ERROR,
                    "Unable to confirm return: " + e.getMessage());
        }
    }

    // =========================================================
    // DELETE DRAFT
    // =========================================================
    public void deleteDraft(String returnId) {

        try {
            SupplierReturns entity = supplierReturnsFacade.find(returnId);

            if (entity == null) {
                addMessage(FacesMessage.SEVERITY_ERROR,
                        "Supplier return not found.");
                return;
            }

            if (!"Draft".equalsIgnoreCase(entity.getReturnStatus())) {
                addMessage(FacesMessage.SEVERITY_ERROR,
                        "Only Draft returns can be deleted.");
                return;
            }

            deleteReturnDetails(returnId);

            supplierReturnsFacade.remove(entity);

            if (returnId.equals(selectedReturnId)) {
                clearForm();
            }

            refreshHistory();

            addMessage(FacesMessage.SEVERITY_INFO,
                    "Draft return " + returnId + " deleted successfully.");

        } catch (Exception e) {
            e.printStackTrace();

            addMessage(FacesMessage.SEVERITY_ERROR,
                    "Unable to delete Draft return: " + e.getMessage());
        }
    }

    private void deleteReturnDetails(String returnId) {

        List<SupplierReturnDetails> details
                = getDetailsByReturnId(returnId);

        for (SupplierReturnDetails detail : details) {
            returnDetailsFacade.remove(detail);
        }
    }

    private List<SupplierReturnDetails> getDetailsByReturnId(
            String returnId) {

        return returnDetailsFacade.findAll().stream()
                .filter(d -> d.getReturnId() != null)
                .filter(d -> returnId.equals(
                d.getReturnId().getReturnId()))
                .collect(Collectors.toList());
    }

    // =========================================================
    // RETURN STATUS WORKFLOW
    // =========================================================
    public void startProcessing(String returnId) {
        changeReturnStatus(
                returnId,
                "Pending",
                "Processing",
                "Return has been moved to Processing.");
    }

    public void markAsDelivering(String returnId) {
        changeReturnStatus(
                returnId,
                "Processing",
                "Delivering",
                "Return has been marked as Delivering.");
    }

    @Transactional(rollbackOn = Exception.class)
    public void markAsCompleted(String returnId) {

        SupplierReturns entity = supplierReturnsFacade.find(returnId);

        if (entity == null) {
            error("Supplier return not found.");
            return;
        }

        if (!"Delivering".equalsIgnoreCase(entity.getReturnStatus())) {
            error("Only Delivering returns can be completed.");
            return;
        }

        try {
            List<SupplierReturnDetails> details
                    = getDetailsByReturnId(returnId);

            if (details.isEmpty()) {
                error("Cannot complete a return without products.");
                return;
            }

            // Aggregate returned quantities by product.
            Map<String, Integer> returnedQuantities = new HashMap<>();

            for (SupplierReturnDetails detail : details) {

                if (detail.getProductId() == null) {
                    throw new IllegalStateException(
                            "A return detail has no associated product.");
                }

                String productId = detail.getProductId().getProductId();

                if (detail.getQuantityReturned() <= 0) {
                    throw new IllegalStateException(
                            "Invalid returned quantity.");
                }

                returnedQuantities.merge(
                        productId,
                        detail.getQuantityReturned(),
                        Integer::sum);
            }

            // Find inventory records.
            Map<String, Inventory> inventories = new HashMap<>();

            for (Inventory inventory : inventoryFacade.findAll()) {

                if (inventory.getProductId() != null) {
                    inventories.put(
                            inventory.getProductId().getProductId(),
                            inventory);
                }
            }

            // Validate all inventory records before updating any.
            for (Map.Entry<String, Integer> entry
                    : returnedQuantities.entrySet()) {

                Inventory inventory = inventories.get(entry.getKey());

                if (inventory == null) {
                    throw new IllegalStateException(
                            "Inventory record not found for product: "
                            + entry.getKey());
                }

                int newStock = inventory.getInStock() - entry.getValue();

                if (newStock < 0) {
                    throw new IllegalStateException(
                            "Insufficient inventory for product: "
                            + entry.getKey()
                            + ". Current stock: "
                            + inventory.getInStock()
                            + ", return quantity: "
                            + entry.getValue());
                }
            }

            // Deduct inventory.
            for (Map.Entry<String, Integer> entry
                    : returnedQuantities.entrySet()) {

                Inventory inventory = inventories.get(entry.getKey());

                inventory.setInStock(
                        inventory.getInStock() - entry.getValue());

                inventory.setUpdatedAt(new java.util.Date());

                inventoryFacade.edit(inventory);
            }

            // Update return status after inventory deduction.
            entity.setReturnStatus("Completed");
            supplierReturnsFacade.edit(entity);

            refreshHistory();

            addMessage(
                    FacesMessage.SEVERITY_INFO,
                    "Return " + returnId
                    + " completed successfully. Inventory has been updated.");

        } catch (Exception e) {

            e.printStackTrace();

            // Propagate the exception so the transaction can roll back.
            throw new IllegalStateException(
                    "Unable to complete supplier return: " + e.getMessage(),
                    e);
        }
    }

    public void cancelReturn(String returnId) {
        try {
            SupplierReturns entity = supplierReturnsFacade.find(returnId);

            if (entity == null) {
                error("Supplier return not found.");
                return;
            }

            String currentStatus = entity.getReturnStatus();

            if (!"Pending".equalsIgnoreCase(currentStatus)
                    && !"Processing".equalsIgnoreCase(currentStatus)) {
                error("Only Pending or Processing returns can be cancelled.");
                return;
            }

            entity.setReturnStatus("Cancelled");
            supplierReturnsFacade.edit(entity);

            refreshHistory();

            addMessage(FacesMessage.SEVERITY_INFO,
                    "Return " + returnId + " has been cancelled.");

        } catch (Exception e) {
            e.printStackTrace();
            error("Unable to cancel return: " + e.getMessage());
        }
    }

    private void changeReturnStatus(
            String returnId,
            String expectedStatus,
            String newStatus,
            String successMessage) {

        try {
            SupplierReturns entity = supplierReturnsFacade.find(returnId);

            if (entity == null) {
                error("Supplier return not found.");
                return;
            }

            if (!expectedStatus.equalsIgnoreCase(entity.getReturnStatus())) {
                error("Invalid status transition. Current status: "
                        + entity.getReturnStatus());
                return;
            }

            entity.setReturnStatus(newStatus);
            supplierReturnsFacade.edit(entity);

            refreshHistory();

            addMessage(FacesMessage.SEVERITY_INFO,
                    successMessage);

        } catch (Exception e) {
            e.printStackTrace();
            error("Unable to update return status: " + e.getMessage());
        }
    }

    // =========================================================
    // VALIDATION
    // =========================================================
    private boolean validateReturn(boolean validateImeis) {

        if (selectedSupplierId == null
                || selectedSupplierId.isBlank()) {
            return error("Please select a supplier.");
        }

        if (selectedReceiptId == null
                || selectedReceiptId.isBlank()) {
            return error("Please select a goods receipt.");
        }

        if (returnDate == null) {
            return error("Please select a return date.");
        }

        if (returnDate.isAfter(LocalDate.now())) {
            return error("Return date cannot be in the future.");
        }

        if (selectedReason == null || selectedReason.isBlank()) {
            return error("Please select a return reason.");
        }

        Suppliers supplier = findSupplier(selectedSupplierId);
        GoodsReceipts receipt = findReceipt(selectedReceiptId);

        if (supplier == null || receipt == null) {
            return error("Invalid supplier or goods receipt.");
        }

        if (receipt.getSupplierId() == null
                || !selectedSupplierId.equals(
                        receipt.getSupplierId().getSupplierId())) {
            return error("The selected goods receipt does not belong to the selected supplier.");
        }

        List<ReturnLine> validLines = returnLines.stream()
                .filter(l -> l.getReceiptDetailId() != null
                && !l.getReceiptDetailId().isBlank())
                .collect(Collectors.toList());

        if (validLines.isEmpty()) {
            return error("Please add at least one product.");
        }

        List<String> selectedDetailIds = validLines.stream()
                .map(ReturnLine::getReceiptDetailId)
                .collect(Collectors.toList());

        if (selectedDetailIds.size()
                != selectedDetailIds.stream().distinct().count()) {
            return error("Duplicate products are not allowed in a return.");
        }

        for (ReturnLine line : validLines) {

            GoodsReceiptDetails detail
                    = findReceiptDetail(line.getReceiptDetailId());

            if (detail == null) {
                return error("Invalid goods receipt detail.");
            }

            if (detail.getReceiptId() == null
                    || !selectedReceiptId.equals(
                            detail.getReceiptId().getReceiptId())) {
                return error("The selected product does not belong to the selected goods receipt.");
            }

            if (line.getQuantityReturned() <= 0) {
                return error("Return quantity must be greater than zero.");
            }

            int remaining = getRemainingReturnableQuantity(
                    line.getReceiptDetailId());

            if (line.getQuantityReturned() > remaining) {
                return error(
                        "Return quantity exceeds the remaining returnable quantity. "
                        + "Remaining quantity: " + remaining);
            }

            if (validateImeis && isSerialized(line)) {

                if (line.getSelectedImeiIds() == null
                        || line.getSelectedImeiIds().size()
                        != line.getQuantityReturned()) {
                    return error(
                            "The number of selected IMEIs must match the return quantity.");
                }

                if (line.getSelectedImeiIds().stream().distinct().count()
                        != line.getSelectedImeiIds().size()) {
                    return error("Duplicate IMEIs are not allowed.");
                }

                List<String> availableIds = getAvailableImeis(line)
                        .stream()
                        .map(ProductIMEI::getImeiId)
                        .collect(Collectors.toList());

                for (String imeiId : line.getSelectedImeiIds()) {
                    if (!availableIds.contains(imeiId)) {
                        return error(
                                "The selected IMEI is no longer in Defective status.");
                    }
                }
            }
        }

        return true;
    }

    private boolean error(String message) {
        addMessage(FacesMessage.SEVERITY_ERROR, message);
        return false;
    }

    // =========================================================
    // ID GENERATION
    // =========================================================
    private String generateReturnId() {

        long sequence = System.currentTimeMillis()
                % 1_000_000_000_000L;

        String id;

        do {
            id = "RET" + String.format("%012d", sequence);
            sequence = (sequence + 1)
                    % 1_000_000_000_000L;
        } while (supplierReturnsFacade.find(id) != null);

        return id;
    }

    private String generateDetailId(String returnId, int index) {
        return returnId + String.format("%04d", index);
    }

    // =========================================================
    // FIND
    // =========================================================
    private Suppliers findSupplier(String id) {
        return id == null ? null : suppliersFacade.find(id);
    }

    private GoodsReceipts findReceipt(String id) {
        return id == null ? null : goodsReceiptsFacade.find(id);
    }

    // =========================================================
    // HISTORY
    // =========================================================
    private void refreshHistory() {
        returnHistory = new ArrayList<>(supplierReturnsFacade.findAll());

        returnHistory.sort(
                Comparator.comparing(
                        SupplierReturns::getReturnDate,
                        Comparator.nullsLast(Comparator.reverseOrder()))
        );

        page = 1;
    }

    public List<SupplierReturns> getFilteredHistory() {
        if (!initialized) {
            init();
        }

        if (returnHistory == null) {
            return new ArrayList<>();
        }

        return returnHistory.stream()
                .filter(r -> statusFilter == null
                || statusFilter.isBlank()
                || statusFilter.equalsIgnoreCase(
                        r.getReturnStatus()))
                .filter(r -> dateFilter == null
                || r.getReturnDate() == null
                || dateFilter.equals(
                        Instant.ofEpochMilli(r.getReturnDate().getTime())
                                .atZone(ZoneId.systemDefault())
                                .toLocalDate()))
                .filter(r -> {
                    if (keyword == null || keyword.isBlank()) {
                        return true;
                    }

                    String key = keyword.trim().toLowerCase();

                    return (r.getReturnId() != null
                            && r.getReturnId().toLowerCase().contains(key))
                            || (r.getSupplierId() != null
                            && r.getSupplierId().getSupplierName() != null
                            && r.getSupplierId().getSupplierName()
                                    .toLowerCase().contains(key));
                })
                .collect(Collectors.toList());
    }

    // =========================================================
    // STATISTICS
    // =========================================================
    public long getTotalReturns() {
        if (!initialized) {
            init();
        }

        return returnHistory == null ? 0 : returnHistory.size();
    }

    public long getPendingReturns() {
        return countStatus("Pending");
    }

    public long getProcessingReturns() {
        return countStatus("Processing");
    }

    public long getCompletedReturns() {
        return countStatus("Completed");
    }

    public long getCancelledReturns() {
        return countStatus("Cancelled");
    }

    private long countStatus(String status) {
        if (!initialized) {
            init();
        }

        if (returnHistory == null) {
            return 0;
        }

        return returnHistory.stream()
                .filter(r -> status.equalsIgnoreCase(
                r.getReturnStatus()))
                .count();
    }

    public int getTotalProductTypes() {
        return (int) returnLines.stream()
                .filter(l -> l.getReceiptDetailId() != null
                && !l.getReceiptDetailId().isBlank())
                .count();
    }

    public int getTotalReturnQuantity() {
        return returnLines.stream()
                .filter(l -> l.getReceiptDetailId() != null
                && !l.getReceiptDetailId().isBlank())
                .mapToInt(ReturnLine::getQuantityReturned)
                .sum();
    }

    // =========================================================
    // PAGINATION
    // =========================================================
    public List<SupplierReturns> getPaginatedHistory() {

        List<SupplierReturns> filtered = getFilteredHistory();

        int totalPages = getTotalPages();

        if (totalPages == 0) {
            page = 1;
            return new ArrayList<>();
        }

        if (page > totalPages) {
            page = totalPages;
        }

        if (page < 1) {
            page = 1;
        }

        int fromIndex = (page - 1) * pageSize;
        int toIndex = Math.min(fromIndex + pageSize, filtered.size());

        return filtered.subList(fromIndex, toIndex);
    }

    public int getTotalPages() {
        int total = getFilteredHistory().size();
        return (int) Math.ceil((double) total / pageSize);
    }

    public void nextPage() {
        if (page < getTotalPages()) {
            page++;
        }
    }

    public void previousPage() {
        if (page > 1) {
            page--;
        }
    }

    public void goToPage(int targetPage) {
        if (targetPage >= 1 && targetPage <= getTotalPages()) {
            page = targetPage;
        }
    }

    public int getFirstRecord() {
        return getFilteredHistory().isEmpty()
                ? 0
                : (page - 1) * pageSize + 1;
    }

    public int getLastRecord() {
        return Math.min(
                page * pageSize,
                getFilteredHistory().size());
    }

    // =========================================================
    // FORM
    // =========================================================
    public void clearForm() {

        selectedReturnId = null;
        editMode = false;

        selectedSupplierId = null;
        selectedReceiptId = null;
        selectedReason = null;
        description = null;

        returnDate = LocalDate.now();

        returnLines.clear();
        addProductLine();
    }

    private void addMessage(
            FacesMessage.Severity severity,
            String message) {

        FacesContext.getCurrentInstance().addMessage(
                null,
                new FacesMessage(severity, message, null));
    }

    // =========================================================
    // INNER CLASS
    // =========================================================
    public static class ReturnLine implements Serializable {

        private static final long serialVersionUID = 1L;

        private String receiptDetailId;
        private int quantityReturned = 1;
        private String returnNote;
        private List<String> selectedImeiIds = new ArrayList<>();

        public String getReceiptDetailId() {
            return receiptDetailId;
        }

        public void setReceiptDetailId(String receiptDetailId) {
            this.receiptDetailId = receiptDetailId;
        }

        public int getQuantityReturned() {
            return quantityReturned;
        }

        public void setQuantityReturned(int quantityReturned) {
            this.quantityReturned = quantityReturned;
        }

        public String getReturnNote() {
            return returnNote;
        }

        public void setReturnNote(String returnNote) {
            this.returnNote = returnNote;
        }

        public List<String> getSelectedImeiIds() {
            return selectedImeiIds;
        }

        public void setSelectedImeiIds(List<String> selectedImeiIds) {
            this.selectedImeiIds = selectedImeiIds;
        }
    }

    // =========================================================
    // GETTERS / SETTERS
    // =========================================================
    public List<Suppliers> getSuppliers() {
        if (!initialized) {
            init();
        }
        return suppliers;
    }

    public List<GoodsReceipts> getReceipts() {
        if (!initialized) {
            init();
        }
        return receipts;
    }

    public List<SupplierReturns> getReturnHistory() {
        if (!initialized) {
            init();
        }
        return returnHistory;
    }

    public List<ReturnLine> getReturnLines() {
        if (!initialized) {
            init();
        }
        return returnLines;
    }

    public String getSelectedSupplierId() {
        return selectedSupplierId;
    }

    public void setSelectedSupplierId(String selectedSupplierId) {
        this.selectedSupplierId = selectedSupplierId;
    }

    public String getSelectedReceiptId() {
        return selectedReceiptId;
    }

    public void setSelectedReceiptId(String selectedReceiptId) {
        this.selectedReceiptId = selectedReceiptId;
    }

    public String getSelectedReason() {
        return selectedReason;
    }

    public void setSelectedReason(String selectedReason) {
        this.selectedReason = selectedReason;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
        page = 1;
    }

    public void setStatusFilter(String statusFilter) {
        this.statusFilter = statusFilter;
        page = 1;
    }

    public void setDateFilter(LocalDate dateFilter) {
        this.dateFilter = dateFilter;
        page = 1;
    }

    public String getKeyword() {
        return keyword;
    }

    public String getStatusFilter() {
        return statusFilter;
    }

    public LocalDate getDateFilter() {
        return dateFilter;
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public int getPageSize() {
        return pageSize;
    }

    // =========================================================
    // RETURNABLE QUANTITY
    // =========================================================
    private int getAlreadyReturnedQuantity(String receiptDetailId) {

        int total = 0;

        List<SupplierReturnDetails> details
                = returnDetailsFacade.findAll();

        for (SupplierReturnDetails detail : details) {

            if (detail.getReceiptDetailId() == null
                    || !receiptDetailId.equals(
                            detail.getReceiptDetailId().getReceiptDetailId())) {
                continue;
            }

            SupplierReturns parent = detail.getReturnId();

            if (parent == null) {
                continue;
            }

            String status = parent.getReturnStatus();

            if ("Draft".equalsIgnoreCase(status)
                    || "Cancelled".equalsIgnoreCase(status)) {
                continue;
            }

            total += detail.getQuantityReturned();
        }

        return total;
    }

    private int getRemainingReturnableQuantity(String receiptDetailId) {

        GoodsReceiptDetails detail = findReceiptDetail(receiptDetailId);

        if (detail == null) {
            return 0;
        }

        return Math.max(
                0,
                detail.getQuantityAccepted()
                - getAlreadyReturnedQuantity(receiptDetailId));
    }

    public long getDeliveringReturns() {
        return countStatus("Delivering");
    }
}
