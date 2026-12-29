package com.TechZoneStore.mbeans;

import com.TechZoneStore.ebeans.*;
import com.TechZoneStore.sbeans.*;
import jakarta.ejb.EJB;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Named("inventoryMB")
@ViewScoped
public class InventoryMB implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB private SuppliersFacadeLocal suppliersFacade;
    @EJB private ProductsFacadeLocal productsFacade;
    @EJB private InventoryFacadeLocal inventoryFacade;
    @EJB private GoodsReceiptsFacadeLocal goodsReceiptsFacade;
    @EJB private GoodsReceiptDetailsFacadeLocal goodsReceiptDetailsFacade;
    @EJB private ProductIMEIFacadeLocal productIMEIFacade;
    @EJB private OrdersFacadeLocal ordersFacade;
    @EJB private OrderDetailsFacadeLocal orderDetailsFacade;
    @EJB private StocktakingFacadeLocal stocktakingFacade;
    @EJB private StocktakingDetailsFacadeLocal stocktakingDetailsFacade;

    @Inject private AuthMB authMB;

    // Supplier form
    private Suppliers supplierForm = new Suppliers();

    // Stock-In form
    private String selectedSupplierId;
    private String selectedProductId;
    private String deliveryNote;
    private BigDecimal unitCost = BigDecimal.ZERO;
    private String imeiLinesInput;
    private String receiptNote;

    // Stock-Out IMEI assignment
    private Orders selectedDispatchOrder;
    private Map<String, String> detailImeiInputs = new HashMap<>();

    // Stocktaking form
    private String imeiStatusFilter = "ALL";
    private String stocktakeProductId;
    private int actualQuantity;
    private String stocktakeReason;

    public List<Suppliers> getSuppliers() { return suppliersFacade.findAll(); }
    public List<Products> getProducts() { return productsFacade.findAll(); }
    public List<GoodsReceipts> getAllReceipts() { return goodsReceiptsFacade.findAll(); }
    public List<Stocktaking> getAllStocktakings() { return stocktakingFacade.findAll(); }

    public List<Orders> getAwaitingStockOutOrders() {
        return ordersFacade.findAll().stream()
                .filter(o -> "Confirmed".equalsIgnoreCase(o.getOrderStatus()))
                .collect(Collectors.toList());
    }

    public List<ProductIMEI> getFilteredIMEIs() {
        List<ProductIMEI> all = productIMEIFacade.findAll();
        if (imeiStatusFilter == null || "ALL".equalsIgnoreCase(imeiStatusFilter)) return all;
        return all.stream()
                .filter(i -> imeiStatusFilter.equalsIgnoreCase(i.getImeiStatus()))
                .collect(Collectors.toList());
    }

    public void saveSupplier() {
        if (supplierForm.getSupplierName() == null || supplierForm.getSupplierName().isBlank()) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Vui lòng nhập tên nhà cung cấp.");
            return;
        }
        supplierForm.setSupplierId("SP" + (System.currentTimeMillis() % 100000L));
        supplierForm.setActive(true);
        suppliersFacade.create(supplierForm);
        addMsg(FacesMessage.SEVERITY_INFO, "Đã thêm nhà cung cấp: " + supplierForm.getSupplierName());
        supplierForm = new Suppliers();
    }

    public void submitStockIn() {
        Suppliers sup = selectedSupplierId != null ? suppliersFacade.find(selectedSupplierId) : null;
        Products prod = selectedProductId != null ? productsFacade.find(selectedProductId) : null;
        if (sup == null || prod == null) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Vui lòng chọn nhà cung cấp và sản phẩm.");
            return;
        }

        Set<String> uniqueImeis = new LinkedHashSet<>();
        if (imeiLinesInput != null) {
            for (String token : imeiLinesInput.split("[\\r\\n,;]+")) {
                String code = token.trim().toUpperCase();
                if (!code.isEmpty() && !uniqueImeis.add(code)) {
                    addMsg(FacesMessage.SEVERITY_ERROR, "Mã IMEI bị trùng trong danh sách nhập: " + code);
                    return;
                }
            }
        }
        if (uniqueImeis.isEmpty()) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Vui lòng nhập ít nhất 1 mã IMEI/Serial.");
            return;
        }

        // Kiểm tra trùng IMEI đã có trong DB
        Set<String> existingCodes = productIMEIFacade.findAll().stream()
                .map(i -> i.getImeiNumber() != null ? i.getImeiNumber().toUpperCase() : "")
                .collect(Collectors.toSet());
        for (String code : uniqueImeis) {
            if (existingCodes.contains(code)) {
                addMsg(FacesMessage.SEVERITY_ERROR, "Mã IMEI đã tồn tại trong hệ thống: " + code);
                return;
            }
        }

        try {
            String suffix = String.valueOf(System.currentTimeMillis() % 1000000L);
            GoodsReceipts gr = new GoodsReceipts();
            gr.setReceiptId("GR" + suffix);
            gr.setSupplierId(sup);
            gr.setEmployeeId(authMB.getCurrentAccount() != null ? authMB.getCurrentAccount().getEmployeeId() : null);
            gr.setSupplierDeliveryNote(deliveryNote != null && !deliveryNote.isBlank() ? deliveryNote.trim() : "DN-" + suffix);
            gr.setReceiptDate(new Date());
            gr.setReceiptStatus("Confirmed");
            gr.setConfirmedAt(new Date());
            gr.setNote(receiptNote);
            goodsReceiptsFacade.create(gr);

            GoodsReceiptDetails grd = new GoodsReceiptDetails();
            grd.setReceiptDetailId("GD" + suffix);
            grd.setReceiptId(gr);
            grd.setProductId(prod);
            grd.setQuantityReceived(uniqueImeis.size());
            grd.setQuantityAccepted(uniqueImeis.size());
            grd.setQuantityRejected(0);
            grd.setUnitCost(unitCost != null ? unitCost : BigDecimal.ZERO);
            goodsReceiptDetailsFacade.create(grd);

            int idx = 1;
            for (String code : uniqueImeis) {
                ProductIMEI imei = new ProductIMEI();
                imei.setImeiId("IM" + suffix + idx++);
                imei.setImeiNumber(code);
                imei.setImeiStatus("In_Stock");
                imei.setImportDate(new Date());
                imei.setProductId(prod);
                imei.setReceiptDetailId(grd);
                productIMEIFacade.create(imei);
            }

            adjustInventoryStock(prod, uniqueImeis.size());
            imeiLinesInput = null;
            receiptNote = null;
            deliveryNote = null;
            addMsg(FacesMessage.SEVERITY_INFO, "Lập phiếu nhập " + gr.getReceiptId() + " thành công (" + uniqueImeis.size() + " IMEI).");
        } catch (Exception e) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Lỗi nhập kho: " + e.getMessage());
        }
    }

    public void selectOrderForDispatch(Orders order) {
        this.selectedDispatchOrder = ordersFacade.find(order.getOrderId());
        this.detailImeiInputs.clear();
        if (this.selectedDispatchOrder != null) {
            for (OrderDetails od : getOrderDetails(this.selectedDispatchOrder)) {
                List<ProductIMEI> available = getInStockIMEIsForProduct(od.getProductId().getProductId());
                List<String> suggested = new ArrayList<>();
                for (int i = 0; i < Math.min(od.getQuantity(), available.size()); i++) {
                    suggested.add(available.get(i).getImeiNumber());
                }
                detailImeiInputs.put(od.getOrderDetailId(), String.join(", ", suggested));
            }
        }
    }

    public List<OrderDetails> getOrderDetails(Orders order) {
        if (order == null) return List.of();
        return orderDetailsFacade.findAll().stream()
                .filter(d -> d.getOrderId() != null && order.getOrderId().equals(d.getOrderId().getOrderId()))
                .collect(Collectors.toList());
    }

    public List<ProductIMEI> getInStockIMEIsForProduct(String productId) {
        return productIMEIFacade.findAll().stream()
                .filter(i -> i.getProductId() != null && productId.equals(i.getProductId().getProductId())
                        && "In_Stock".equalsIgnoreCase(i.getImeiStatus()))
                .collect(Collectors.toList());
    }

    public void confirmStockOut() {
        if (selectedDispatchOrder == null) return;
        try {
            Date now = new Date();
            Calendar cal = Calendar.getInstance();
            cal.setTime(now);
            cal.add(Calendar.MONTH, 12);
            Date warrantyEnd = cal.getTime();

            List<OrderDetails> details = getOrderDetails(selectedDispatchOrder);
            for (OrderDetails od : details) {
                boolean deductedAtCheckout=selectedDispatchOrder.getOrderId()!=null && selectedDispatchOrder.getOrderId().matches("ORD[0-9A-F]{12}");
                if(!od.getProductId().getIsSerialized()){
                    if(!deductedAtCheckout)adjustInventoryStock(od.getProductId(),-od.getQuantity());
                    continue;
                }
                String raw = detailImeiInputs.get(od.getOrderDetailId());
                List<String> codes = new ArrayList<>();
                if (raw != null) {
                    for (String t : raw.split("[\\r\\n,;]+")) {
                        if (!t.trim().isEmpty()) codes.add(t.trim().toUpperCase());
                    }
                }
                if (codes.size() != od.getQuantity()) {
                    addMsg(FacesMessage.SEVERITY_ERROR, "Sản phẩm " + od.getProductId().getProductName() + " cần gán đúng " + od.getQuantity() + " IMEI.");
                    return;
                }
                for (String code : codes) {
                    ProductIMEI imei = findImeiByNumber(code);
                    if (imei == null || !"In_Stock".equalsIgnoreCase(imei.getImeiStatus()) || imei.getProductId()==null || !od.getProductId().getProductId().equals(imei.getProductId().getProductId())) {
                        addMsg(FacesMessage.SEVERITY_ERROR, "IMEI không khả dụng trong kho: " + code);
                        return;
                    }
                    imei.setImeiStatus("Sold");
                    imei.setOrderDetailId(od);
                    imei.setWarrantyStartDate(now);
                    imei.setWarrantyEndDate(warrantyEnd);
                    productIMEIFacade.edit(imei);
                }
                if(!deductedAtCheckout)adjustInventoryStock(od.getProductId(), -od.getQuantity());
            }
            selectedDispatchOrder.setOrderStatus("Delivering");
            ordersFacade.edit(selectedDispatchOrder);
            addMsg(FacesMessage.SEVERITY_INFO, "Đã gán IMEI và xuất kho thành công cho đơn " + selectedDispatchOrder.getOrderId());
            selectedDispatchOrder = null;
            detailImeiInputs.clear();
        } catch (Exception e) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Lỗi xuất kho: " + e.getMessage());
        }
    }

    public void createStocktake() {
        Products prod = stocktakeProductId != null ? productsFacade.find(stocktakeProductId) : null;
        if (prod == null) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Vui lòng chọn sản phẩm cần kiểm kê.");
            return;
        }
        String suffix = String.valueOf(System.currentTimeMillis() % 1000000L);
        Stocktaking st = new Stocktaking();
        st.setStocktakeId("ST" + suffix);
        st.setStocktakeDate(new Date());
        st.setStocktakeStatus("Completed");
        st.setClosedAt(new Date());
        st.setNote(stocktakeReason);
        st.setEmployeeId(authMB.getCurrentAccount() != null ? authMB.getCurrentAccount().getEmployeeId() : null);
        stocktakingFacade.create(st);

        int bookQty = getBookStock(prod);
        StocktakingDetails std = new StocktakingDetails();
        std.setStocktakeDetailId("SD" + suffix);
        std.setStocktakeId(st);
        std.setProductId(prod);
        std.setBookQuantity(bookQty);
        std.setActualQuantity(Math.max(0, actualQuantity));
        std.setReason(stocktakeReason);
        stocktakingDetailsFacade.create(std);

        adjustInventoryStock(prod, Math.max(0, actualQuantity) - bookQty);
        stocktakeReason = null;
        addMsg(FacesMessage.SEVERITY_INFO, "Đã lập biên bản kiểm kê " + st.getStocktakeId() + " (Sổ sách: " + bookQty + " -> Thực tế: " + actualQuantity + ").");
    }

    private void adjustInventoryStock(Products prod, int delta) {
        Inventory inv = findInventoryByProduct(prod.getProductId());
        if (inv == null) {
            inv = new Inventory();
            inv.setInventoryId("IN" + (System.currentTimeMillis() % 1000000L));
            inv.setProductId(prod);
            inv.setInStock(Math.max(0, delta));
            inv.setReservedStock(0);
            inv.setUpdatedAt(new Date());
            inventoryFacade.create(inv);
        } else {
            inv.setInStock(Math.max(0, inv.getInStock() + delta));
            inv.setUpdatedAt(new Date());
            inventoryFacade.edit(inv);
        }
    }

    private int getBookStock(Products prod) {
        Inventory inv = findInventoryByProduct(prod.getProductId());
        return inv != null ? inv.getInStock() : 0;
    }

    private Inventory findInventoryByProduct(String productId) {
        for (Inventory inv : inventoryFacade.findAll()) {
            if (inv.getProductId() != null && productId.equals(inv.getProductId().getProductId())) return inv;
        }
        return null;
    }

    private ProductIMEI findImeiByNumber(String code) {
        for (ProductIMEI i : productIMEIFacade.findAll()) {
            if (i.getImeiNumber() != null && i.getImeiNumber().equalsIgnoreCase(code)) return i;
        }
        return null;
    }

    private void addMsg(FacesMessage.Severity sev, String text) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(sev, text, null));
    }

    public Suppliers getSupplierForm() { return supplierForm; }
    public void setSupplierForm(Suppliers supplierForm) { this.supplierForm = supplierForm; }
    public String getSelectedSupplierId() { return selectedSupplierId; }
    public void setSelectedSupplierId(String selectedSupplierId) { this.selectedSupplierId = selectedSupplierId; }
    public String getSelectedProductId() { return selectedProductId; }
    public void setSelectedProductId(String selectedProductId) { this.selectedProductId = selectedProductId; }
    public String getDeliveryNote() { return deliveryNote; }
    public void setDeliveryNote(String deliveryNote) { this.deliveryNote = deliveryNote; }
    public BigDecimal getUnitCost() { return unitCost; }
    public void setUnitCost(BigDecimal unitCost) { this.unitCost = unitCost; }
    public String getImeiLinesInput() { return imeiLinesInput; }
    public void setImeiLinesInput(String imeiLinesInput) { this.imeiLinesInput = imeiLinesInput; }
    public String getReceiptNote() { return receiptNote; }
    public void setReceiptNote(String receiptNote) { this.receiptNote = receiptNote; }
    public Orders getSelectedDispatchOrder() { return selectedDispatchOrder; }
    public Map<String, String> getDetailImeiInputs() { return detailImeiInputs; }
    public void setDetailImeiInputs(Map<String, String> detailImeiInputs) { this.detailImeiInputs = detailImeiInputs; }
    public String getImeiStatusFilter() { return imeiStatusFilter; }
    public void setImeiStatusFilter(String imeiStatusFilter) { this.imeiStatusFilter = imeiStatusFilter; }
    public String getStocktakeProductId() { return stocktakeProductId; }
    public void setStocktakeProductId(String stocktakeProductId) { this.stocktakeProductId = stocktakeProductId; }
    public int getActualQuantity() { return actualQuantity; }
    public void setActualQuantity(int actualQuantity) { this.actualQuantity = actualQuantity; }
    public String getStocktakeReason() { return stocktakeReason; }
    public void setStocktakeReason(String stocktakeReason) { this.stocktakeReason = stocktakeReason; }
}
