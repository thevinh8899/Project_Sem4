package com.TechZoneStore.mbeans;

import com.TechZoneStore.ebeans.*;
import com.TechZoneStore.sbeans.*;
import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpSession;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Nghiệp vụ Nhập kho hàng cho Nhân viên kho (Warehouse Staff) và Admin:
 * Nhập số lượng + giá nhập (unit_cost) -> tạo Goods_Receipts & Goods_Receipt_Details
 * -> cộng tồn kho Inventory.in_stock để Admin định giá bán và đưa sản phẩm lên trang bán.
 */
@Named("adminInventoryMB")
@ViewScoped
public class AdminInventoryMB implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB private ProductsFacadeLocal productsFacade;
    @EJB private InventoryFacadeLocal inventoryFacade;
    @EJB private SuppliersFacadeLocal suppliersFacade;
    @EJB private EmployeesFacadeLocal employeesFacade;
    @EJB private GoodsReceiptsFacadeLocal goodsReceiptsFacade;
    @EJB private GoodsReceiptDetailsFacadeLocal goodsReceiptDetailsFacade;

    private String selectedProductId;
    private String selectedSupplierId;
    private String supplierDeliveryNote;
    private Integer quantityReceived = 10;
    private BigDecimal unitCost;
    private String inspectionNote;

    @PostConstruct
    public void init() {
        List<Products> waiting = getProductsWaitingStock();
        if (!waiting.isEmpty()) {
            selectProductForImport(waiting.get(0));
        }
    }

    public List<Products> getAllProductsOrdered() {
        // Sắp xếp sản phẩm tồn = 0 lên đầu để Nhân viên kho dễ nhập hàng
        return productsFacade.findAll().stream()
                .sorted(Comparator.comparingInt(this::getProductStock)
                        .thenComparing(p -> p.getProductName() != null ? p.getProductName() : ""))
                .collect(Collectors.toList());
    }

    public List<Products> getProductsWaitingStock() {
        return productsFacade.findAll().stream()
                .filter(p -> getProductStock(p) <= 0)
                .sorted(Comparator.comparing(p -> p.getProductName() != null ? p.getProductName() : ""))
                .collect(Collectors.toList());
    }

    public List<Suppliers> getAllSuppliers() {
        return suppliersFacade.findAll();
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

    public String getProductOptionLabel(Products p) {
        if (p == null) return "";
        int stock = getProductStock(p);
        String tag = stock <= 0 ? " [Tồn: 0 - Chờ nhập kho]" : " [Tồn hiện tại: " + stock + "]";
        return p.getProductId() + " — " + p.getProductName() + tag;
    }

    public void selectProductForImport(Products p) {
        if (p == null) return;
        this.selectedProductId = p.getProductId();
        if (p.getSupplierId() != null) {
            this.selectedSupplierId = p.getSupplierId().getSupplierId();
        }
        if (this.quantityReceived == null || this.quantityReceived <= 0) {
            this.quantityReceived = 10;
        }
    }

    public void onProductChanged() {
        if (selectedProductId == null || selectedProductId.isBlank()) return;
        Products p = productsFacade.find(selectedProductId);
        if (p != null && p.getSupplierId() != null) {
            this.selectedSupplierId = p.getSupplierId().getSupplierId();
        }
    }

    public void submitStockIn() {
        try {
            if (selectedProductId == null || selectedProductId.isBlank()) {
                addMsg(FacesMessage.SEVERITY_ERROR, "Vui lòng chọn sản phẩm cần nhập kho.");
                return;
            }
            Products prod = productsFacade.find(selectedProductId);
            if (prod == null) {
                addMsg(FacesMessage.SEVERITY_ERROR, "Không tìm thấy sản phẩm trong CSDL.");
                return;
            }
            if (quantityReceived == null || quantityReceived <= 0) {
                addMsg(FacesMessage.SEVERITY_ERROR, "Số lượng nhập kho phải lớn hơn 0.");
                return;
            }
            if (unitCost == null || unitCost.compareTo(BigDecimal.ZERO) <= 0) {
                addMsg(FacesMessage.SEVERITY_ERROR, "Vui lòng nhập đơn giá nhập (VNĐ) lớn hơn 0.");
                return;
            }

            Suppliers sup = (selectedSupplierId != null && !selectedSupplierId.isBlank())
                    ? suppliersFacade.find(selectedSupplierId)
                    : prod.getSupplierId();
            if (sup == null) {
                List<Suppliers> allSup = suppliersFacade.findAll();
                if (allSup.isEmpty()) {
                    addMsg(FacesMessage.SEVERITY_ERROR, "Chưa có nhà cung cấp trong hệ thống.");
                    return;
                }
                sup = allSup.get(0);
            }

            Employees emp = resolveWarehouseEmployee();
            if (emp == null) {
                addMsg(FacesMessage.SEVERITY_ERROR, "Không tìm thấy hồ sơ nhân viên kho để lập phiếu nhập.");
                return;
            }

            Date now = new Date();
            String suffix = String.format("%06d", System.currentTimeMillis() % 1000000L);
            String receiptId = "REC" + suffix;

            GoodsReceipts gr = new GoodsReceipts();
            gr.setReceiptId(receiptId);
            gr.setSupplierId(sup);
            gr.setEmployeeId(emp);
            gr.setSupplierDeliveryNote(supplierDeliveryNote != null && !supplierDeliveryNote.isBlank()
                    ? supplierDeliveryNote.trim() : "NK-" + suffix);
            gr.setReceiptDate(now);
            gr.setReceiptStatus("Confirmed");
            gr.setConfirmedAt(now);
            gr.setNote(inspectionNote != null && !inspectionNote.isBlank()
                    ? inspectionNote.trim() : "Nhập kho hàng mới");
            goodsReceiptsFacade.create(gr);

            GoodsReceiptDetails grd = new GoodsReceiptDetails();
            grd.setReceiptDetailId("RD" + suffix + "01");
            grd.setReceiptId(gr);
            grd.setProductId(prod);
            grd.setQuantityReceived(quantityReceived);
            grd.setQuantityAccepted(quantityReceived);
            grd.setQuantityRejected(0);
            grd.setUnitCost(unitCost);
            grd.setInspectionNote(inspectionNote != null && !inspectionNote.isBlank()
                    ? inspectionNote.trim() : "Đạt chuẩn nhập kho");
            goodsReceiptDetailsFacade.create(grd);

            // Cộng tồn kho thực tế trong bảng Inventory
            Inventory inv = null;
            for (Inventory cand : inventoryFacade.findAll()) {
                if (cand.getProductId() != null && prod.getProductId().equals(cand.getProductId().getProductId())) {
                    inv = cand;
                    break;
                }
            }
            int newStock;
            if (inv == null) {
                inv = new Inventory();
                inv.setInventoryId("IN" + suffix);
                inv.setProductId(prod);
                inv.setInStock(quantityReceived);
                inv.setReservedStock(0);
                inv.setUpdatedAt(now);
                inventoryFacade.create(inv);
                newStock = quantityReceived;
            } else {
                newStock = inv.getInStock() + quantityReceived;
                inv.setInStock(newStock);
                inv.setUpdatedAt(now);
                inventoryFacade.edit(inv);
            }

            String nextHint = (!prod.getActive() || !"Approved".equalsIgnoreCase(prod.getApprovalStatus())
                    || prod.getSellingPrice() == null || prod.getSellingPrice().compareTo(BigDecimal.ZERO) <= 0)
                    ? " Admin đã có thể nhập giá bán và duyệt đưa lên trang bán!"
                    : " Tồn kho trên trang bán đã tự động cập nhật.";

            addMsg(FacesMessage.SEVERITY_INFO, "Phiếu nhập " + receiptId + ": đã nhập +" + quantityReceived
                    + " '" + prod.getProductName() + "' (tồn kho mới: " + newStock + ")." + nextHint);

            // Reset input
            this.supplierDeliveryNote = "";
            this.inspectionNote = "";
            this.quantityReceived = 10;
            this.unitCost = null;
        } catch (Exception e) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Lỗi lập phiếu nhập kho: " + e.getMessage());
        }
    }

    public List<GoodsReceiptDetails> getRecentReceiptDetails() {
        return goodsReceiptDetailsFacade.findAll().stream()
                .sorted((a, b) -> {
                    Date da = a.getReceiptId() != null ? a.getReceiptId().getReceiptDate() : null;
                    Date db = b.getReceiptId() != null ? b.getReceiptId().getReceiptDate() : null;
                    if (da == null && db == null) return 0;
                    if (da == null) return 1;
                    if (db == null) return -1;
                    return db.compareTo(da);
                })
                .collect(Collectors.toList());
    }

    private Employees resolveWarehouseEmployee() {
        HttpSession session = (HttpSession) FacesContext.getCurrentInstance().getExternalContext().getSession(false);
        Accounts logged = session != null ? (Accounts) session.getAttribute("loggedUser") : null;
        if (logged != null && logged.getEmployeeId() != null) {
            return logged.getEmployeeId();
        }
        List<Employees> all = employeesFacade.findAll();
        for (Employees e : all) {
            if (e.getPosition() != null && (e.getPosition().toLowerCase().contains("kho")
                    || e.getPosition().toLowerCase().contains("warehouse"))) {
                return e;
            }
        }
        return all.isEmpty() ? null : all.get(0);
    }

    private void addMsg(FacesMessage.Severity sev, String text) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(sev, text, null));
    }

    // ==================== GETTERS & SETTERS ====================

    public String getSelectedProductId() { return selectedProductId; }
    public void setSelectedProductId(String selectedProductId) { this.selectedProductId = selectedProductId; }
    public String getSelectedSupplierId() { return selectedSupplierId; }
    public void setSelectedSupplierId(String selectedSupplierId) { this.selectedSupplierId = selectedSupplierId; }
    public String getSupplierDeliveryNote() { return supplierDeliveryNote; }
    public void setSupplierDeliveryNote(String supplierDeliveryNote) { this.supplierDeliveryNote = supplierDeliveryNote; }
    public Integer getQuantityReceived() { return quantityReceived; }
    public void setQuantityReceived(Integer quantityReceived) { this.quantityReceived = quantityReceived; }
    public BigDecimal getUnitCost() { return unitCost; }
    public void setUnitCost(BigDecimal unitCost) { this.unitCost = unitCost; }
    public String getInspectionNote() { return inspectionNote; }
    public void setInspectionNote(String inspectionNote) { this.inspectionNote = inspectionNote; }
}
