package com.TechZoneStore.mbeans.warehouse;

import com.TechZoneStore.ebeans.*;
import com.TechZoneStore.sbeans.*;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import jakarta.ejb.EJB;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.transaction.Transactional;
import jakarta.transaction.TransactionSynchronizationRegistry;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

import com.TechZoneStore.mbeans.AuthMB;

@Named("goodsReceiptMB")
@ViewScoped
public class GoodsReceiptMB implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB
    private SuppliersFacadeLocal suppliersFacade;

    @EJB
    private ProductsFacadeLocal productsFacade;

    @EJB
    private GoodsReceiptsFacadeLocal goodsReceiptsFacade;

    @EJB
    private GoodsReceiptDetailsFacadeLocal detailsFacade;

    @EJB
    private ProductIMEIFacadeLocal imeiFacade;

    @EJB
    private InventoryFacadeLocal inventoryFacade;

    @EJB
    private EmployeesFacadeLocal employeesFacade;

    @Inject
    private AuthMB authMB;

    @Resource
    private TransactionSynchronizationRegistry transactionRegistry;

    private List<Suppliers> suppliers;
    private List<Products> products;

    // Receipt form
    private String selectedSupplierId;
    private String selectedProductId;
    private String deliveryNote;
    private String receiptNote;

    // Quantity
    private int quantityReceived;
    private int quantityAccepted;
    private int quantityRejected;

    // Cost
    private BigDecimal unitCost = BigDecimal.ZERO;

    // IMEI lists
    private String acceptedImeiInput;
    private String rejectedImeiInput;

    @PostConstruct
    public void init() {
        loadData();
    }

    private void loadData() {
        suppliers = suppliersFacade.findAll()
                .stream()
                .filter(Suppliers::getActive)
                .collect(Collectors.toList());

        products = productsFacade.findAll()
                .stream()
                .filter(p -> p.getActive() || "Pending".equalsIgnoreCase(p.getApprovalStatus()))
                .sorted(Comparator.comparingInt(this::getProductStock)
                        .thenComparing(p -> p.getProductName() != null ? p.getProductName() : ""))
                .collect(Collectors.toList());
    }

    public int getProductStock(Products p) {
        if (p == null || p.getProductId() == null) return 0;
        for (Inventory inv : inventoryFacade.findAll()) {
            if (inv.getProductId() != null && p.getProductId().equals(inv.getProductId().getProductId())) {
                return inv.getInStock();
            }
        }
        return 0;
    }

    public List<Products> getAwaitingStockProducts() {
        return productsFacade.findAll().stream()
                .filter(p -> getProductStock(p) <= 0
                        && (p.getActive() || "Pending".equalsIgnoreCase(p.getApprovalStatus())))
                .sorted(Comparator.comparing(p -> p.getProductName() != null ? p.getProductName() : ""))
                .collect(Collectors.toList());
    }

    public String getProductDropdownLabel(Products p) {
        if (p == null) return "";
        int stock = getProductStock(p);
        String statusTag = (stock <= 0 && "Pending".equalsIgnoreCase(p.getApprovalStatus()))
                ? " [Stock: 0 · New / Awaiting Stock]"
                : " [Stock: " + stock + "]";
        return p.getProductId() + " — " + p.getProductName() + statusTag;
    }

    public void selectPendingProduct(Products p) {
        if (p == null) return;
        this.selectedProductId = p.getProductId();
        if (p.getSupplierId() != null) {
            this.selectedSupplierId = p.getSupplierId().getSupplierId();
        }
        showMessage(FacesMessage.SEVERITY_INFO,
                "Selected '" + p.getProductName() + "' (" + p.getProductId() + ") for goods receipt.");
    }

    private Employees resolveReceivingEmployee() {
        if (authMB != null && authMB.getCurrentAccount() != null
                && authMB.getCurrentAccount().getEmployeeId() != null) {
            return authMB.getCurrentAccount().getEmployeeId();
        }
        if (authMB != null && authMB.isAdmin() && employeesFacade != null) {
            List<Employees> all = employeesFacade.findAll();
            for (Employees e : all) {
                if (e.getPosition() != null && (e.getPosition().toLowerCase().contains("kho")
                        || e.getPosition().toLowerCase().contains("warehouse"))) {
                    return e;
                }
            }
            if (!all.isEmpty()) return all.get(0);
        }
        return null;
    }

    // =====================================
    // SUBMIT GOODS RECEIPT
    // =====================================
    @Transactional(rollbackOn = Exception.class)
    public void submitReceipt() {

        try {
            // 1. Validate employee
            Employees receivingEmp = resolveReceivingEmployee();
            if (receivingEmp == null) {

                showMessage(FacesMessage.SEVERITY_ERROR,
                        "Unable to identify the current warehouse employee.");
                return;
            }

            // 2. Find supplier and product
            Suppliers supplier = suppliersFacade.find(selectedSupplierId);
            Products product = productsFacade.find(selectedProductId);

            if (supplier == null || !supplier.getActive()) {
                showMessage(FacesMessage.SEVERITY_ERROR,
                        "Please select a valid supplier.");
                return;
            }

            if (product == null || (!product.getActive() && !"Pending".equalsIgnoreCase(product.getApprovalStatus()))) {
                showMessage(FacesMessage.SEVERITY_ERROR,
                        "Please select a valid product.");
                return;
            }

            // 3. Validate quantities
            if (quantityReceived <= 0
                    || quantityAccepted < 0
                    || quantityRejected < 0
                    || quantityAccepted + quantityRejected != quantityReceived) {

                showMessage(FacesMessage.SEVERITY_ERROR,
                        "Received quantity must equal accepted quantity plus rejected quantity.");
                return;
            }

            if (unitCost == null || unitCost.compareTo(BigDecimal.ZERO) < 0) {
                showMessage(FacesMessage.SEVERITY_ERROR,
                        "Unit cost must be zero or greater.");
                return;
            }

            // 4. Parse IMEI lists
            List<String> acceptedImeis = parseImeis(acceptedImeiInput);
            List<String> rejectedImeis = parseImeis(rejectedImeiInput);

            if (product.getIsSerialized()) {

                if (acceptedImeis.size() != quantityAccepted
                        || rejectedImeis.size() != quantityRejected) {

                    showMessage(FacesMessage.SEVERITY_ERROR,
                            "IMEI quantities must match accepted and rejected quantities.");
                    return;
                }

            } else {

                if (!acceptedImeis.isEmpty() || !rejectedImeis.isEmpty()) {
                    showMessage(FacesMessage.SEVERITY_ERROR,
                            "IMEI is not required for this product.");
                    return;
                }
            }

            // 5. Check duplicate IMEI
            Set<String> allInputImeis = new HashSet<>();

            for (String imei : acceptedImeis) {
                if (!allInputImeis.add(imei)) {
                    showMessage(FacesMessage.SEVERITY_ERROR,
                            "Duplicate IMEI: " + imei);
                    return;
                }
            }

            for (String imei : rejectedImeis) {
                if (!allInputImeis.add(imei)) {
                    showMessage(FacesMessage.SEVERITY_ERROR,
                            "Duplicate IMEI: " + imei);
                    return;
                }
            }

            Set<String> existingImeis = imeiFacade.findAll()
                    .stream()
                    .map(ProductIMEI::getImeiNumber)
                    .filter(Objects::nonNull)
                    .map(String::toUpperCase)
                    .collect(Collectors.toSet());

            for (String imei : allInputImeis) {
                if (existingImeis.contains(imei)) {
                    showMessage(FacesMessage.SEVERITY_ERROR,
                            "IMEI already exists: " + imei);
                    return;
                }
            }

            // 6. Generate IDs
            String suffix = UUID.randomUUID()
                    .toString()
                    .replace("-", "")
                    .substring(0, 10)
                    .toUpperCase();

            Date now = new Date();

            // 7. Create Goods Receipt
            GoodsReceipts receipt = new GoodsReceipts();

            receipt.setReceiptId("GR" + suffix);
            receipt.setSupplierId(supplier);
            receipt.setEmployeeId(receivingEmp);
            receipt.setSupplierDeliveryNote(
                    deliveryNote != null ? deliveryNote.trim() : null
            );
            receipt.setReceiptDate(now);
            receipt.setReceiptStatus("Confirmed");
            receipt.setConfirmedAt(now);
            receipt.setNote(receiptNote);

            goodsReceiptsFacade.create(receipt);

            // 8. Create receipt detail
            GoodsReceiptDetails detail = new GoodsReceiptDetails();

            detail.setReceiptDetailId("GD" + suffix);
            detail.setReceiptId(receipt);
            detail.setProductId(product);
            detail.setQuantityReceived(quantityReceived);
            detail.setQuantityAccepted(quantityAccepted);
            detail.setQuantityRejected(quantityRejected);
            detail.setUnitCost(unitCost);
            detail.setInspectionNote(receiptNote);

            detailsFacade.create(detail);

            // 9. Create accepted IMEI records
            int index = 1;

            for (String code : acceptedImeis) {

                ProductIMEI imei = new ProductIMEI();

                imei.setImeiId(
                        "IM" + suffix + String.format("%04d", index++)
                );

                imei.setImeiNumber(code);
                imei.setImeiStatus("In_Stock");
                imei.setImportDate(now);
                imei.setProductId(product);
                imei.setReceiptDetailId(detail);

                imeiFacade.create(imei);
            }

            // 10. Create defective IMEI records
            for (String code : rejectedImeis) {

                ProductIMEI imei = new ProductIMEI();

                imei.setImeiId(
                        "IM" + suffix + String.format("%04d", index++)
                );

                imei.setImeiNumber(code);
                imei.setImeiStatus("Defective");
                imei.setImportDate(now);
                imei.setProductId(product);
                imei.setReceiptDetailId(detail);

                imeiFacade.create(imei);
            }

            // 11. Update inventory with accepted quantity only
            updateInventory(product, quantityAccepted, now);

            String nextStep = (!product.getActive() || "Pending".equalsIgnoreCase(product.getApprovalStatus()))
                    ? " Admin can now set the selling price and publish '" + product.getProductName() + "' to the storefront."
                    : "";
            showMessage(FacesMessage.SEVERITY_INFO,
                    "Goods receipt " + receipt.getReceiptId()
                    + " created (+" + quantityAccepted + " accepted)." + nextStep);

            clearForm();
            loadData();

        } catch (Exception e) {

            if (transactionRegistry != null) {
                transactionRegistry.setRollbackOnly();
            }

            showMessage(FacesMessage.SEVERITY_ERROR,
                    "Unable to create goods receipt: " + e.getMessage());
        }
    }

    // =====================================
    // UPDATE INVENTORY
    // =====================================
    private void updateInventory(
            Products product,
            int acceptedQuantity,
            Date now) {

        Inventory inventory = null;

        for (Inventory item : inventoryFacade.findAll()) {

            if (item.getProductId() != null
                    && product.getProductId().equals(
                            item.getProductId().getProductId())) {

                inventory = item;
                break;
            }
        }

        if (inventory == null) {

            inventory = new Inventory();

            inventory.setInventoryId(
                    "IN" + UUID.randomUUID()
                            .toString()
                            .replace("-", "")
                            .substring(0, 8)
                            .toUpperCase()
            );

            inventory.setProductId(product);
            inventory.setInStock(acceptedQuantity);
            inventory.setReservedStock(0);
            inventory.setUpdatedAt(now);

            inventoryFacade.create(inventory);

        } else {

            inventory.setInStock(
                    inventory.getInStock() + acceptedQuantity
            );

            inventory.setUpdatedAt(now);

            inventoryFacade.edit(inventory);
        }
    }

    // =====================================
    // IMEI PROCESSING
    // =====================================
    private List<String> parseImeis(String input) {

        if (input == null || input.isBlank()) {
            return new ArrayList<>();
        }

        return Arrays.stream(input.split("[\\r\\n,;]+"))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(String::toUpperCase)
                .collect(Collectors.toList());
    }

    // =====================================
    // FORM
    // =====================================
    public void clearForm() {

        selectedSupplierId = null;
        selectedProductId = null;

        deliveryNote = null;
        receiptNote = null;

        quantityReceived = 0;
        quantityAccepted = 0;
        quantityRejected = 0;

        unitCost = BigDecimal.ZERO;

        acceptedImeiInput = null;
        rejectedImeiInput = null;
    }

    private void showMessage(
            FacesMessage.Severity severity,
            String message) {

        FacesContext.getCurrentInstance().addMessage(
                null,
                new FacesMessage(severity, message, null)
        );
    }

    // =====================================
    // GETTERS / SETTERS
    // =====================================
    public List<Suppliers> getSuppliers() {
        return suppliers;
    }

    public List<Products> getProducts() {
        return products;
    }

    public String getSelectedSupplierId() {
        return selectedSupplierId;
    }

    public void setSelectedSupplierId(String selectedSupplierId) {
        this.selectedSupplierId = selectedSupplierId;
    }

    public String getSelectedProductId() {
        return selectedProductId;
    }

    public void setSelectedProductId(String selectedProductId) {
        this.selectedProductId = selectedProductId;
    }

    public String getDeliveryNote() {
        return deliveryNote;
    }

    public void setDeliveryNote(String deliveryNote) {
        this.deliveryNote = deliveryNote;
    }

    public String getReceiptNote() {
        return receiptNote;
    }

    public void setReceiptNote(String receiptNote) {
        this.receiptNote = receiptNote;
    }

    public int getQuantityReceived() {
        return quantityReceived;
    }

    public void setQuantityReceived(int quantityReceived) {
        this.quantityReceived = quantityReceived;
    }

    public int getQuantityAccepted() {
        return quantityAccepted;
    }

    public void setQuantityAccepted(int quantityAccepted) {
        this.quantityAccepted = quantityAccepted;
    }

    public int getQuantityRejected() {
        return quantityRejected;
    }

    public void setQuantityRejected(int quantityRejected) {
        this.quantityRejected = quantityRejected;
    }

    public BigDecimal getUnitCost() {
        return unitCost;
    }

    public void setUnitCost(BigDecimal unitCost) {
        this.unitCost = unitCost;
    }

    public String getAcceptedImeiInput() {
        return acceptedImeiInput;
    }

    public void setAcceptedImeiInput(String acceptedImeiInput) {
        this.acceptedImeiInput = acceptedImeiInput;
    }

    public String getRejectedImeiInput() {
        return rejectedImeiInput;
    }

    public void setRejectedImeiInput(String rejectedImeiInput) {
        this.rejectedImeiInput = rejectedImeiInput;
    }
}
