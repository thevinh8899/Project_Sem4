package com.TechZoneStore.mbeans;

import com.TechZoneStore.ebeans.*;
import com.TechZoneStore.sbeans.*;
import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;

import java.io.Serializable;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Quản lý Quy trình 1 (Danh mục, Thương hiệu, Sản phẩm, Cấu hình giá bán)
 * và Quy trình 2 (Chương trình khuyến mãi / Voucher).
 */
@Named("adminCatalogMB")
@ViewScoped
public class AdminCatalogMB implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB private CategoriesFacadeLocal categoriesFacade;
    @EJB private SuppliersFacadeLocal suppliersFacade;
    @EJB private ProductsFacadeLocal productsFacade;
    @EJB private InventoryFacadeLocal inventoryFacade;
    @EJB private PriceHistoryFacadeLocal priceHistoryFacade;
    @EJB private GoodsReceiptDetailsFacadeLocal goodsReceiptDetailsFacade;
    @EJB private DiscountsFacadeLocal discountsFacade;

    // --- Category ---
    private Categories categoryForm = new Categories();
    private boolean editingCategory;
    private String categorySearch;
    private String categoryStatusFilter = "ALL";

    // --- Product ---
    private String editProductId;
    private Products productForm = new Products();
    private boolean editingProduct;
    private String selectedCategoryId;
    private String selectedSupplierId;
    private String searchKeyword;
    private String filterCategoryId = "ALL";
    private String filterBrand = "ALL";
    private String filterProductStatus = "ALL";

    // Additional structured spec fields merged cleanly with productDescription
    private String specVariant; // RAM / ROM / Màu sắc
    private String specDetails; // Thông số kỹ thuật

    // --- Quick Publish & Pricing Panel (after warehouse stock-in) ---
    private Products pricingProduct;
    private BigDecimal publishSellingPrice;

    // --- Discount / Voucher ---
    private Discounts discountForm = new Discounts();
    private boolean editingDiscount;
    private String startDateStr;
    private String endDateStr;
    private String voucherSearch;
    private String voucherStatusFilter = "ALL";
    private String voucherTypeFilter = "ALL";
    private String conflictWarning;

    @PostConstruct
    public void init() {
        productForm.setActive(false);
        productForm.setSellingPrice(BigDecimal.ZERO);
        productForm.setIsSerialized(true);
        discountForm.setDiscountType("PERCENT");
        discountForm.setMinOrderAmount(BigDecimal.ZERO);
        discountForm.setUsageLimit(100);
        discountForm.setActive(true);
    }

    // ==================== CATEGORIES ====================

    public List<Categories> getAllCategories() {
        return categoriesFacade.findAll();
    }

    public List<Categories> getFilteredCategories() {
        String kw = categorySearch != null ? categorySearch.trim().toLowerCase() : "";
        return categoriesFacade.findAll().stream()
                .filter(c -> kw.isEmpty()
                        || (c.getCategoryName() != null && c.getCategoryName().toLowerCase().contains(kw))
                        || (c.getCategoryId() != null && c.getCategoryId().toLowerCase().contains(kw)))
                .filter(c -> "ALL".equals(categoryStatusFilter)
                        || ("ACTIVE".equals(categoryStatusFilter) && c.getActive())
                        || ("INACTIVE".equals(categoryStatusFilter) && !c.getActive()))
                .collect(Collectors.toList());
    }

    public List<Suppliers> getAllSuppliers() {
        return suppliersFacade.findAll();
    }

    public long countProductsInCategory(String categoryId) {
        if (categoryId == null) return 0;
        return productsFacade.findAll().stream()
                .filter(p -> p.getCategoryId() != null && categoryId.equals(p.getCategoryId().getCategoryId()))
                .count();
    }

    public void saveCategory() {
        try {
            if (categoryForm.getCategoryName() == null || categoryForm.getCategoryName().isBlank()) {
                addMsg(FacesMessage.SEVERITY_ERROR, "Please enter a category name.");
                return;
            }
            String cleanName = categoryForm.getCategoryName().trim();
            categoryForm.setCategoryName(cleanName);

            if (!editingCategory) {
                String catId = categoryForm.getCategoryId();
                if (catId == null || catId.isBlank()) {
                    catId = "CT" + String.format("%05d", System.currentTimeMillis() % 100000L);
                } else {
                    catId = catId.trim().toUpperCase();
                }
                if (catId.length() > 10) {
                    addMsg(FacesMessage.SEVERITY_ERROR, "Category ID cannot exceed 10 characters.");
                    return;
                }
                if (categoriesFacade.find(catId) != null) {
                    addMsg(FacesMessage.SEVERITY_ERROR, "Category ID '" + catId + "' already exists. Please choose another ID.");
                    return;
                }
                for (Categories existing : categoriesFacade.findAll()) {
                    if (existing.getCategoryName() != null && existing.getCategoryName().equalsIgnoreCase(cleanName)) {
                        addMsg(FacesMessage.SEVERITY_ERROR, "Category name '" + cleanName + "' already exists.");
                        return;
                    }
                }
                categoryForm.setCategoryId(catId);
                categoryForm.setActive(true);
                categoriesFacade.create(categoryForm);
                addMsg(FacesMessage.SEVERITY_INFO, "Created new category: " + cleanName + " (" + catId + ").");
            } else {
                categoriesFacade.edit(categoryForm);
                addMsg(FacesMessage.SEVERITY_INFO, "Updated category: " + cleanName + ".");
            }
            cancelCategoryEdit();
        } catch (Exception e) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Failed to save category: " + e.getMessage());
        }
    }

    public void editCategory(Categories c) {
        this.categoryForm = c;
        this.editingCategory = true;
    }

    public void cancelCategoryEdit() {
        this.categoryForm = new Categories();
        this.categoryForm.setActive(true);
        this.editingCategory = false;
    }

    public void toggleCategory(Categories c) {
        c.setActive(!c.getActive());
        categoriesFacade.edit(c);
        addMsg(FacesMessage.SEVERITY_INFO, c.getActive()
                ? "Activated category: " + c.getCategoryName()
                : "Hidden category: " + c.getCategoryName());
    }

    public void deleteCategory(Categories c) {
        long used = countProductsInCategory(c.getCategoryId());
        if (used > 0) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Cannot delete category '" + c.getCategoryName()
                    + "' because " + used + " product(s) belong to it. Hide the category instead.");
            return;
        }
        try {
            categoriesFacade.remove(c);
            addMsg(FacesMessage.SEVERITY_INFO, "Deleted category: " + c.getCategoryName());
        } catch (Exception e) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Failed to delete category: " + e.getMessage());
        }
    }

    // ==================== PRODUCTS & PRICING ====================

    public List<String> getDistinctBrands() {
        return productsFacade.findAll().stream()
                .map(Products::getBrandName)
                .filter(b -> b != null && !b.isBlank())
                .map(String::trim)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    public long countProductsByBrand(String brand) {
        if (brand == null) return 0;
        return productsFacade.findAll().stream()
                .filter(p -> p.getBrandName() != null && p.getBrandName().equalsIgnoreCase(brand))
                .count();
    }

    public List<Products> getAdminProducts() {
        String kw = searchKeyword != null ? searchKeyword.trim().toLowerCase() : "";
        return productsFacade.findAll().stream()
                .filter(p -> kw.isEmpty()
                        || (p.getProductName() != null && p.getProductName().toLowerCase().contains(kw))
                        || (p.getBrandName() != null && p.getBrandName().toLowerCase().contains(kw))
                        || (p.getProductId() != null && p.getProductId().toLowerCase().contains(kw)))
                .filter(p -> filterCategoryId == null || "ALL".equals(filterCategoryId)
                        || (p.getCategoryId() != null && filterCategoryId.equals(p.getCategoryId().getCategoryId())))
                .filter(p -> filterBrand == null || "ALL".equals(filterBrand)
                        || (p.getBrandName() != null && filterBrand.equalsIgnoreCase(p.getBrandName())))
                .filter(p -> "ALL".equals(filterProductStatus)
                        || ("ACTIVE".equals(filterProductStatus) && "SELLING".equals(getProductLifecycleStatus(p)))
                        || ("READY_TO_PRICE".equals(filterProductStatus) && "READY_TO_PRICE".equals(getProductLifecycleStatus(p)))
                        || ("WAITING_STOCK".equals(filterProductStatus) && "WAITING_STOCK".equals(getProductLifecycleStatus(p)))
                        || ("INACTIVE".equals(filterProductStatus) && !p.getActive()))
                .collect(Collectors.toList());
    }

    public String getProductLifecycleStatus(Products p) {
        if (p == null) return "WAITING_STOCK";
        int stock = getProductStock(p);
        boolean approved = "Approved".equalsIgnoreCase(p.getApprovalStatus());
        boolean hasPrice = p.getSellingPrice() != null && p.getSellingPrice().compareTo(BigDecimal.ZERO) > 0;
        if (p.getActive() && approved && hasPrice) {
            return "SELLING";
        }
        if (stock <= 0 && (!approved || !hasPrice)) {
            return "WAITING_STOCK";
        }
        if (stock > 0 && (!approved || !hasPrice)) {
            return "READY_TO_PRICE";
        }
        return "HIDDEN";
    }

    public long getWaitingStockCount() {
        return productsFacade.findAll().stream()
                .filter(p -> "WAITING_STOCK".equals(getProductLifecycleStatus(p)))
                .count();
    }

    public long getReadyToPriceCount() {
        return productsFacade.findAll().stream()
                .filter(p -> "READY_TO_PRICE".equals(getProductLifecycleStatus(p)))
                .count();
    }

    public BigDecimal getLatestImportCost(Products p) {
        if (p == null || p.getProductId() == null) return null;
        return goodsReceiptDetailsFacade.findAll().stream()
                .filter(d -> d.getProductId() != null && p.getProductId().equals(d.getProductId().getProductId()))
                .sorted((a, b) -> {
                    Date da = a.getReceiptId() != null ? a.getReceiptId().getReceiptDate() : null;
                    Date db = b.getReceiptId() != null ? b.getReceiptId().getReceiptDate() : null;
                    if (da == null && db == null) return 0;
                    if (da == null) return 1;
                    if (db == null) return -1;
                    return db.compareTo(da);
                })
                .map(GoodsReceiptDetails::getUnitCost)
                .findFirst()
                .orElse(null);
    }

    public void openPublishPricing(Products p) {
        if (p == null) return;
        int stock = getProductStock(p);
        if (stock <= 0) {
            addMsg(FacesMessage.SEVERITY_WARN, "Product '" + p.getProductName()
                    + "' currently has 0 stock. Please wait for Warehouse Staff to receive inventory before pricing and publishing.");
            return;
        }
        this.pricingProduct = productsFacade.find(p.getProductId());
        if (this.pricingProduct != null) {
            BigDecimal curPrice = this.pricingProduct.getSellingPrice();
            if (curPrice != null && curPrice.compareTo(BigDecimal.ZERO) > 0) {
                this.publishSellingPrice = curPrice;
            } else {
                BigDecimal cost = getLatestImportCost(this.pricingProduct);
                this.publishSellingPrice = cost != null ? cost.multiply(new BigDecimal("1.15")).setScale(0, java.math.RoundingMode.HALF_UP) : null;
            }
        }
    }

    public void cancelPublishPricing() {
        this.pricingProduct = null;
        this.publishSellingPrice = null;
    }

    public void confirmPublishProduct() {
        if (pricingProduct == null) return;
        try {
            Products live = productsFacade.find(pricingProduct.getProductId());
            if (live == null) {
                addMsg(FacesMessage.SEVERITY_ERROR, "Product not found in the system.");
                return;
            }
            int stock = getProductStock(live);
            if (stock <= 0) {
                addMsg(FacesMessage.SEVERITY_ERROR, "Cannot publish to storefront because current stock is 0. Warehouse stock-in is required first.");
                return;
            }
            if (publishSellingPrice == null || publishSellingPrice.compareTo(BigDecimal.ZERO) <= 0) {
                addMsg(FacesMessage.SEVERITY_ERROR, "Selling price must be greater than 0 VND.");
                return;
            }
            BigDecimal importCost = getLatestImportCost(live);
            if (importCost != null && importCost.compareTo(BigDecimal.ZERO) > 0
                    && publishSellingPrice.compareTo(importCost) < 0) {
                addMsg(FacesMessage.SEVERITY_WARN, "Margin Warning: Selling price ("
                        + String.format("%,d", publishSellingPrice.longValue())
                        + " VND) is lower than latest import cost ("
                        + String.format("%,d", importCost.longValue()) + " VND).");
            }

            BigDecimal oldPrice = live.getSellingPrice() != null ? live.getSellingPrice() : BigDecimal.ZERO;
            if (oldPrice.compareTo(publishSellingPrice) != 0) {
                PriceHistory ph = new PriceHistory();
                ph.setHistoryId("PH" + String.format("%06d", System.currentTimeMillis() % 1000000L));
                ph.setProductId(live);
                ph.setOldPrice(oldPrice);
                ph.setNewPrice(publishSellingPrice);
                ph.setDayApply(new Date());
                ph.setApprovalStatus("Approved");
                priceHistoryFacade.create(ph);
            }

            live.setSellingPrice(publishSellingPrice);
            live.setApprovalStatus("Approved");
            live.setApprovalAt(new Date());
            live.setActive(true);
            productsFacade.edit(live);

            addMsg(FacesMessage.SEVERITY_INFO, "Approved selling price of "
                    + String.format("%,d", publishSellingPrice.longValue())
                    + " VND and published '" + live.getProductName() + "' (stock: " + stock + ") to storefront.");
            cancelPublishPricing();
        } catch (Exception e) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Failed to publish product: " + e.getMessage());
        }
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

    /**
     * Chuẩn hóa đường dẫn ảnh sản phẩm, tự động dùng chung bộ 16 ảnh sản phẩm trong /store/assets/images/
     * khi sản phẩm trong CSDL lưu tên ảnh ngắn hoặc trùng dòng máy.
     */
    public String resolveProductImage(Products p) {
        if (p == null) return "";
        String ctx = FacesContext.getCurrentInstance().getExternalContext().getRequestContextPath();
        String raw = p.getImageUrl() != null ? p.getImageUrl().trim() : "";
        if (raw.startsWith("http://") || raw.startsWith("https://")) {
            return raw;
        }
        if (raw.startsWith("/")) {
            return ctx + raw;
        }
        String key = (raw + " " + (p.getProductName() != null ? p.getProductName() : "")).toLowerCase();
        String mapped = null;
        if (key.contains("16 pro") || key.contains("17 pro")) mapped = "Apple_iPhone_16_Pro_Max.jpg";
        else if (key.contains("15 pro")) mapped = "Apple_iPhone_15_Pro.jpg";
        else if (key.contains("14 pro")) mapped = "Apple_iPhone_14_Pro.jpg";
        else if (key.contains("iphone 15") || key.contains("iphone")) mapped = "Apple_iPhone_15.jpg";
        else if (key.contains("s24")) mapped = "Samsung_Galaxy_S24_Ultra.jpg";
        else if (key.contains("s23")) mapped = "Samsung_Galaxy_S23_Ultra.jpg";
        else if (key.contains("flip")) mapped = "Samsung_Galaxy_Z_Flip6.jpg";
        else if (key.contains("fold")) mapped = "Samsung_Galaxy_Z_Fold6.jpg";
        else if (key.contains("14 ultra")) mapped = "Xiaomi_14_Ultra.jpg";
        else if (key.contains("14t") || key.contains("xiaomi 14")) mapped = "Xiaomi_14.jpg";
        else if (key.contains("13 pro")) mapped = "Xiaomi_13_Pro.jpg";
        else if (key.contains("redmi") || key.contains("xiaomi")) mapped = "Xiaomi_Redmi_Note_13_Pro.jpg";
        else if (key.contains("anker") || key.contains("sạc") || key.contains("airpods") || key.contains("tai nghe") || key.contains("phụ kiện")) mapped = "Accessories_Catalog.png";
        return mapped != null ? (ctx + "/store/assets/images/" + mapped) : "";
    }

    public void loadProductForEdit() {
        if (editProductId != null && !editProductId.isBlank()) {
            Products found = productsFacade.find(editProductId);
            if (found != null) {
                this.productForm = found;
                this.editingProduct = true;
                this.selectedCategoryId = found.getCategoryId() != null ? found.getCategoryId().getCategoryId() : null;
                this.selectedSupplierId = found.getSupplierId() != null ? found.getSupplierId().getSupplierId() : null;
                parseStructuredDescription(found.getProductDescription());
            }
        } else if (!editingProduct) {
            if (productForm.getProductId() == null) {
                productForm.setActive(false);
                productForm.setSellingPrice(BigDecimal.ZERO);
                productForm.setIsSerialized(true);
            }
        }
    }

    private void parseStructuredDescription(String desc) {
        if (desc == null) {
            specVariant = "";
            specDetails = "";
            return;
        }
        if (desc.startsWith("[Phiên bản:")) {
            int closeIdx = desc.indexOf("]");
            if (closeIdx > 0) {
                specVariant = desc.substring("[Phiên bản:".length(), closeIdx).trim();
                specDetails = desc.substring(closeIdx + 1).trim();
                return;
            }
        }
        specVariant = "";
        specDetails = desc;
    }

    public String saveProduct() {
        try {
            // 1. Validate required fields (Quy trình 1)
            if (productForm.getProductName() == null || productForm.getProductName().isBlank()) {
                addMsg(FacesMessage.SEVERITY_ERROR, "Please enter the product name.");
                return null;
            }
            if (productForm.getBrandName() == null || productForm.getBrandName().isBlank()) {
                addMsg(FacesMessage.SEVERITY_ERROR, "Please enter the product brand.");
                return null;
            }
            if (editingProduct) {
                int currentStock = getProductStock(productForm);
                if (productForm.getActive()) {
                    if (currentStock <= 0) {
                        addMsg(FacesMessage.SEVERITY_ERROR, "Cannot publish to storefront while stock is 0. Wait for Warehouse stock-in first.");
                        return null;
                    }
                    if (productForm.getSellingPrice() == null || productForm.getSellingPrice().compareTo(BigDecimal.ZERO) <= 0) {
                        addMsg(FacesMessage.SEVERITY_ERROR, "Please enter a selling price greater than 0 VND before publishing.");
                        return null;
                    }
                } else if (productForm.getSellingPrice() == null || productForm.getSellingPrice().compareTo(BigDecimal.ZERO) < 0) {
                    productForm.setSellingPrice(BigDecimal.ZERO);
                }
            } else {
                productForm.setSellingPrice(BigDecimal.ZERO);
                productForm.setActive(false);
            }

            Categories cat = (selectedCategoryId != null && !selectedCategoryId.isBlank())
                    ? categoriesFacade.find(selectedCategoryId) : null;
            if (cat == null) {
                addMsg(FacesMessage.SEVERITY_ERROR, "Please select a product category.");
                return null;
            }
            Suppliers sup = (selectedSupplierId != null && !selectedSupplierId.isBlank())
                    ? suppliersFacade.find(selectedSupplierId) : null;
            if (sup == null) {
                List<Suppliers> allSup = suppliersFacade.findAll();
                if (!allSup.isEmpty()) {
                    sup = allSup.get(0);
                } else {
                    addMsg(FacesMessage.SEVERITY_ERROR, "Please select a supplier for this product.");
                    return null;
                }
            }

            // Combine structured variant + spec description cleanly
            StringBuilder fullDesc = new StringBuilder();
            if (specVariant != null && !specVariant.isBlank()) {
                fullDesc.append("[Phiên bản: ").append(specVariant.trim()).append("] ");
            }
            if (specDetails != null && !specDetails.isBlank()) {
                fullDesc.append(specDetails.trim());
            } else if (productForm.getProductDescription() != null) {
                fullDesc.append(productForm.getProductDescription().trim());
            }
            productForm.setProductDescription(fullDesc.toString().trim());
            productForm.setProductName(productForm.getProductName().trim());
            productForm.setBrandName(productForm.getBrandName().trim());
            productForm.setCategoryId(cat);
            productForm.setSupplierId(sup);

            if (!editingProduct) {
                String pid = productForm.getProductId();
                if (pid == null || pid.isBlank()) {
                    pid = "PR" + String.format("%06d", System.currentTimeMillis() % 1000000L);
                } else {
                    pid = pid.trim().toUpperCase();
                }
                if (pid.length() > 15) {
                    addMsg(FacesMessage.SEVERITY_ERROR, "Product ID cannot exceed 15 characters.");
                    return null;
                }
                if (productsFacade.find(pid) != null) {
                    addMsg(FacesMessage.SEVERITY_ERROR, "Product ID '" + pid + "' already exists. Please use a different ID.");
                    return null;
                }
                productForm.setProductId(pid);
                productForm.setSellingPrice(BigDecimal.ZERO);
                productForm.setActive(false);
                productForm.setApprovalStatus("Pending");
                productForm.setApprovalAt(null);
                productsFacade.create(productForm);

                Inventory inv = new Inventory();
                inv.setInventoryId("IN" + String.format("%06d", System.currentTimeMillis() % 1000000L));
                inv.setProductId(productForm);
                inv.setInStock(0);
                inv.setReservedStock(0);
                inv.setUpdatedAt(new Date());
                inventoryFacade.create(inv);

                FacesContext.getCurrentInstance().getExternalContext().getFlash().setKeepMessages(true);
                addMsg(FacesMessage.SEVERITY_INFO, "Created new product '" + productForm.getProductName()
                        + "' (" + pid + ") with stock = 0 (Awaiting warehouse stock-in).");
            } else {
                Products old = productsFacade.find(productForm.getProductId());
                if (old != null && old.getSellingPrice() != null && productForm.getSellingPrice() != null
                        && old.getSellingPrice().compareTo(productForm.getSellingPrice()) != 0
                        && productForm.getSellingPrice().compareTo(BigDecimal.ZERO) > 0) {
                    PriceHistory ph = new PriceHistory();
                    ph.setHistoryId("PH" + String.format("%06d", System.currentTimeMillis() % 1000000L));
                    ph.setProductId(productForm);
                    ph.setOldPrice(old.getSellingPrice());
                    ph.setNewPrice(productForm.getSellingPrice());
                    ph.setDayApply(new Date());
                    ph.setApprovalStatus("Approved");
                    priceHistoryFacade.create(ph);
                }
                if (productForm.getActive() && productForm.getSellingPrice() != null
                        && productForm.getSellingPrice().compareTo(BigDecimal.ZERO) > 0) {
                    productForm.setApprovalStatus("Approved");
                    productForm.setApprovalAt(new Date());
                } else if (productForm.getApprovalStatus() == null || productForm.getApprovalStatus().isBlank()) {
                    productForm.setApprovalStatus("Pending");
                }
                productsFacade.edit(productForm);

                FacesContext.getCurrentInstance().getExternalContext().getFlash().setKeepMessages(true);
                addMsg(FacesMessage.SEVERITY_INFO, productForm.getActive()
                        ? "Updated selling price and published '" + productForm.getProductName() + "' to storefront."
                        : "Updated product details for '" + productForm.getProductName() + "'.");
            }
            return "/admin/products.xhtml?faces-redirect=true";
        } catch (Exception e) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Failed to save product: " + e.getMessage());
            return null;
        }
    }

    public void toggleProduct(Products p) {
        if (!p.getActive()) {
            int stock = getProductStock(p);
            if (stock <= 0) {
                addMsg(FacesMessage.SEVERITY_WARN, "Cannot publish '" + p.getProductName()
                        + "' because stock is 0. Wait for Warehouse stock-in first.");
                return;
            }
            if (p.getSellingPrice() == null || p.getSellingPrice().compareTo(BigDecimal.ZERO) <= 0
                    || !"Approved".equalsIgnoreCase(p.getApprovalStatus())) {
                openPublishPricing(p);
                addMsg(FacesMessage.SEVERITY_INFO, "Please enter a selling price to publish '" + p.getProductName() + "' to the storefront.");
                return;
            }
        }
        p.setActive(!p.getActive());
        productsFacade.edit(p);
        addMsg(FacesMessage.SEVERITY_INFO, p.getActive()
                ? "Product '" + p.getProductName() + "' is now On Sale."
                : "Product '" + p.getProductName() + "' has been hidden from the storefront.");
    }

    public List<PriceHistory> getProductPriceHistories() {
        if (!editingProduct || productForm.getProductId() == null) return Collections.emptyList();
        return priceHistoryFacade.findAll().stream()
                .filter(ph -> ph.getProductId() != null && productForm.getProductId().equals(ph.getProductId().getProductId()))
                .sorted(Comparator.comparing(PriceHistory::getDayApply, Comparator.nullsLast(Comparator.reverseOrder())))
                .collect(Collectors.toList());
    }

    // ==================== DISCOUNTS / VOUCHERS (QUY TRÌNH 2) ====================

    public List<Discounts> getAllDiscounts() {
        return discountsFacade.findAll();
    }

    public List<Discounts> getFilteredDiscounts() {
        String kw = voucherSearch != null ? voucherSearch.trim().toLowerCase() : "";
        return discountsFacade.findAll().stream()
                .filter(d -> kw.isEmpty()
                        || (d.getDiscountCode() != null && d.getDiscountCode().toLowerCase().contains(kw))
                        || (d.getDiscountDescription() != null && d.getDiscountDescription().toLowerCase().contains(kw)))
                .filter(d -> "ALL".equals(voucherTypeFilter)
                        || (d.getDiscountType() != null && voucherTypeFilter.equalsIgnoreCase(d.getDiscountType())))
                .filter(d -> "ALL".equals(voucherStatusFilter)
                        || voucherStatusFilter.equals(getDiscountStatusCode(d)))
                .collect(Collectors.toList());
    }

    public String getDiscountStatusCode(Discounts d) {
        if (d == null) return "PAUSED";
        Date now = new Date();
        if (!d.getActive()) return "PAUSED";
        if (d.getEndDate() != null && now.after(d.getEndDate())) return "ENDED";
        if (d.getStartDate() != null && now.before(d.getStartDate())) return "UPCOMING";
        return "RUNNING";
    }

    public String getDiscountStatusLabel(Discounts d) {
        switch (getDiscountStatusCode(d)) {
            case "RUNNING": return "Active";
            case "UPCOMING": return "Upcoming";
            case "ENDED": return "Ended";
            default: return "Paused / Draft";
        }
    }

    public String getDiscountTypeLabel(String type) {
        if (type == null) return "Other";
        switch (type.toUpperCase()) {
            case "PERCENT": return "Percentage (%)";
            case "FIXED": return "Fixed Amount";
            case "ACCESSORY_BUNDLE": return "Accessory Bundle";
            default: return type;
        }
    }

    public void checkVoucherConflict() {
        conflictWarning = detectConflictMessage(discountForm, startDateStr, endDateStr);
        if (conflictWarning == null) {
            addMsg(FacesMessage.SEVERITY_INFO, "No conflicts detected with currently active promotions.");
        } else {
            addMsg(FacesMessage.SEVERITY_WARN, conflictWarning);
        }
    }

    private String detectConflictMessage(Discounts candidate, String startStr, String endStr) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Date start = (startStr != null && !startStr.isBlank()) ? sdf.parse(startStr) : candidate.getStartDate();
            Date end = (endStr != null && !endStr.isBlank()) ? sdf.parse(endStr) : candidate.getEndDate();
            if (start == null || end == null) return null;

            String candCode = candidate.getDiscountCode() != null ? candidate.getDiscountCode().trim().toUpperCase() : "";
            String candType = candidate.getDiscountType() != null ? candidate.getDiscountType().trim().toUpperCase() : "";

            for (Discounts existing : discountsFacade.findAll()) {
                if (editingDiscount && existing.getDiscountId().equals(candidate.getDiscountId())) continue;
                if (!candCode.isEmpty() && existing.getDiscountCode() != null
                        && existing.getDiscountCode().equalsIgnoreCase(candCode)) {
                    return "Duplicate voucher code '" + candCode + "' already exists in the system.";
                }
                if (existing.getActive() && existing.getStartDate() != null && existing.getEndDate() != null) {
                    boolean overlaps = !end.before(existing.getStartDate()) && !start.after(existing.getEndDate());
                    if (overlaps && existing.getDiscountType() != null
                            && existing.getDiscountType().equalsIgnoreCase(candType)) {
                        return "Schedule conflict warning: Campaign '" + existing.getDiscountCode()
                                + "' with the same discount type (" + getDiscountTypeLabel(candType)
                                + ") is active during an overlapping date range.";
                    }
                }
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    public void saveDiscountAsDraft() {
        saveDiscountInternal(false);
    }

    public void saveDiscount() {
        saveDiscountInternal(true);
    }

    private void saveDiscountInternal(boolean publishNow) {
        try {
            conflictWarning = null;
            if (discountForm.getDiscountCode() == null || discountForm.getDiscountCode().isBlank()) {
                addMsg(FacesMessage.SEVERITY_ERROR, "Please enter a voucher code.");
                return;
            }
            if (discountForm.getDiscountDescription() == null || discountForm.getDiscountDescription().isBlank()) {
                addMsg(FacesMessage.SEVERITY_ERROR, "Please enter the campaign name / description.");
                return;
            }

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Date start = (startDateStr != null && !startDateStr.isBlank())
                    ? sdf.parse(startDateStr)
                    : (discountForm.getStartDate() != null ? discountForm.getStartDate() : new Date());
            Date end = (endDateStr != null && !endDateStr.isBlank())
                    ? sdf.parse(endDateStr)
                    : (discountForm.getEndDate() != null ? discountForm.getEndDate()
                        : new Date(System.currentTimeMillis() + 30L * 86400000L));

            if (end.before(start)) {
                addMsg(FacesMessage.SEVERITY_ERROR, "End date must be on or after the start date.");
                return;
            }

            String type = discountForm.getDiscountType() != null ? discountForm.getDiscountType().trim().toUpperCase() : "PERCENT";
            if ("PERCENT".equals(type) || "ACCESSORY_BUNDLE".equals(type)) {
                if (discountForm.getDiscountPercent() == null
                        || discountForm.getDiscountPercent().compareTo(BigDecimal.ZERO) <= 0
                        || discountForm.getDiscountPercent().compareTo(BigDecimal.valueOf(100)) > 0) {
                    addMsg(FacesMessage.SEVERITY_ERROR, "Percentage discount must be between 1% and 100%.");
                    return;
                }
                discountForm.setDiscountAmount(null);
            } else {
                if (discountForm.getDiscountAmount() == null || discountForm.getDiscountAmount().compareTo(BigDecimal.ZERO) <= 0) {
                    addMsg(FacesMessage.SEVERITY_ERROR, "Fixed discount amount must be greater than 0 VND.");
                    return;
                }
                discountForm.setDiscountPercent(null);
            }

            if (discountForm.getMinOrderAmount() == null) discountForm.setMinOrderAmount(BigDecimal.ZERO);
            if (discountForm.getUsageLimit() <= 0) discountForm.setUsageLimit(100);

            discountForm.setDiscountCode(discountForm.getDiscountCode().trim().toUpperCase());
            discountForm.setDiscountDescription(discountForm.getDiscountDescription().trim());
            discountForm.setDiscountType(type);
            discountForm.setStartDate(start);
            discountForm.setEndDate(end);

            // Check duplicate code strictly
            for (Discounts existing : discountsFacade.findAll()) {
                if (editingDiscount && existing.getDiscountId().equals(discountForm.getDiscountId())) continue;
                if (existing.getDiscountCode() != null
                        && existing.getDiscountCode().equalsIgnoreCase(discountForm.getDiscountCode())) {
                    addMsg(FacesMessage.SEVERITY_ERROR, "Voucher code '" + discountForm.getDiscountCode() + "' already exists.");
                    return;
                }
            }

            // Warn if overlapping active campaign when publishing
            if (publishNow) {
                String overlap = detectConflictMessage(discountForm, startDateStr, endDateStr);
                if (overlap != null) {
                    conflictWarning = overlap;
                    addMsg(FacesMessage.SEVERITY_WARN, overlap + " (Campaign saved; please review discount priority.)");
                }
            }

            discountForm.setActive(publishNow);
            if (!editingDiscount) {
                discountForm.setDiscountId("DC" + String.format("%06d", System.currentTimeMillis() % 1000000L));
                discountForm.setUsedCount(0);
                discountsFacade.create(discountForm);
                addMsg(FacesMessage.SEVERITY_INFO, publishNow
                        ? "Published promotion campaign: " + discountForm.getDiscountCode()
                        : "Saved promotion campaign as draft: " + discountForm.getDiscountCode());
            } else {
                discountsFacade.edit(discountForm);
                addMsg(FacesMessage.SEVERITY_INFO, "Updated promotion campaign: " + discountForm.getDiscountCode());
            }
            cancelDiscountEdit();
        } catch (Exception e) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Failed to save promotion campaign: " + e.getMessage());
        }
    }

    public void editDiscount(Discounts d) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        this.discountForm = d;
        this.editingDiscount = true;
        this.startDateStr = d.getStartDate() != null ? sdf.format(d.getStartDate()) : "";
        this.endDateStr = d.getEndDate() != null ? sdf.format(d.getEndDate()) : "";
        this.conflictWarning = null;
    }

    public void cancelDiscountEdit() {
        this.discountForm = new Discounts();
        this.discountForm.setDiscountType("PERCENT");
        this.discountForm.setMinOrderAmount(BigDecimal.ZERO);
        this.discountForm.setUsageLimit(100);
        this.discountForm.setActive(true);
        this.editingDiscount = false;
        this.startDateStr = null;
        this.endDateStr = null;
        this.conflictWarning = null;
    }

    public void toggleDiscount(Discounts d) {
        d.setActive(!d.getActive());
        discountsFacade.edit(d);
        addMsg(FacesMessage.SEVERITY_INFO, d.getActive()
                ? "Published / activated voucher: " + d.getDiscountCode()
                : "Paused voucher campaign: " + d.getDiscountCode());
    }

    public void deleteDiscount(Discounts d) {
        if (d.getUsedCount() > 0) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Cannot delete voucher '" + d.getDiscountCode()
                    + "' because it has already been used " + d.getUsedCount() + " time(s). Pause it instead.");
            return;
        }
        try {
            discountsFacade.remove(d);
            addMsg(FacesMessage.SEVERITY_INFO, "Deleted promotion campaign: " + d.getDiscountCode());
        } catch (Exception e) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Failed to delete voucher: " + e.getMessage());
        }
    }

    private void addMsg(FacesMessage.Severity sev, String text) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(sev, text, null));
    }

    // ==================== GETTERS & SETTERS ====================

    public Categories getCategoryForm() { return categoryForm; }
    public void setCategoryForm(Categories categoryForm) { this.categoryForm = categoryForm; }
    public boolean isEditingCategory() { return editingCategory; }
    public String getCategorySearch() { return categorySearch; }
    public void setCategorySearch(String categorySearch) { this.categorySearch = categorySearch; }
    public String getCategoryStatusFilter() { return categoryStatusFilter; }
    public void setCategoryStatusFilter(String categoryStatusFilter) { this.categoryStatusFilter = categoryStatusFilter; }

    public String getEditProductId() { return editProductId; }
    public void setEditProductId(String editProductId) { this.editProductId = editProductId; }
    public Products getProductForm() { return productForm; }
    public void setProductForm(Products productForm) { this.productForm = productForm; }
    public boolean isEditingProduct() { return editingProduct; }
    public String getSelectedCategoryId() { return selectedCategoryId; }
    public void setSelectedCategoryId(String selectedCategoryId) { this.selectedCategoryId = selectedCategoryId; }
    public String getSelectedSupplierId() { return selectedSupplierId; }
    public void setSelectedSupplierId(String selectedSupplierId) { this.selectedSupplierId = selectedSupplierId; }
    public String getSearchKeyword() { return searchKeyword; }
    public void setSearchKeyword(String searchKeyword) { this.searchKeyword = searchKeyword; }
    public String getFilterCategoryId() { return filterCategoryId; }
    public void setFilterCategoryId(String filterCategoryId) { this.filterCategoryId = filterCategoryId; }
    public String getFilterBrand() { return filterBrand; }
    public void setFilterBrand(String filterBrand) { this.filterBrand = filterBrand; }
    public String getFilterProductStatus() { return filterProductStatus; }
    public void setFilterProductStatus(String filterProductStatus) { this.filterProductStatus = filterProductStatus; }
    public String getSpecVariant() { return specVariant; }
    public void setSpecVariant(String specVariant) { this.specVariant = specVariant; }
    public String getSpecDetails() { return specDetails; }
    public void setSpecDetails(String specDetails) { this.specDetails = specDetails; }
    public Products getPricingProduct() { return pricingProduct; }
    public BigDecimal getPublishSellingPrice() { return publishSellingPrice; }
    public void setPublishSellingPrice(BigDecimal publishSellingPrice) { this.publishSellingPrice = publishSellingPrice; }

    public Discounts getDiscountForm() { return discountForm; }
    public void setDiscountForm(Discounts discountForm) { this.discountForm = discountForm; }
    public boolean isEditingDiscount() { return editingDiscount; }
    public String getStartDateStr() { return startDateStr; }
    public void setStartDateStr(String startDateStr) { this.startDateStr = startDateStr; }
    public String getEndDateStr() { return endDateStr; }
    public void setEndDateStr(String endDateStr) { this.endDateStr = endDateStr; }
    public String getVoucherSearch() { return voucherSearch; }
    public void setVoucherSearch(String voucherSearch) { this.voucherSearch = voucherSearch; }
    public String getVoucherStatusFilter() { return voucherStatusFilter; }
    public void setVoucherStatusFilter(String voucherStatusFilter) { this.voucherStatusFilter = voucherStatusFilter; }
    public String getVoucherTypeFilter() { return voucherTypeFilter; }
    public void setVoucherTypeFilter(String voucherTypeFilter) { this.voucherTypeFilter = voucherTypeFilter; }
    public String getConflictWarning() { return conflictWarning; }
}
