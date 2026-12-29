package com.TechZoneStore.mbeans;

import com.TechZoneStore.ebeans.*;
import com.TechZoneStore.sbeans.*;
import jakarta.ejb.EJB;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Named;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Named("productMB")
@SessionScoped
public class ProductMB implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB private ProductsFacadeLocal productsFacade;
    @EJB private CategoriesFacadeLocal categoriesFacade;
    @EJB private DiscountsFacadeLocal discountsFacade;
    @EJB private FeedbacksFacadeLocal feedbacksFacade;
    @EJB private InventoryFacadeLocal inventoryFacade;

    private String keyword;
    private String selectedCategoryId;
    private String selectedBrand;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    private String sortBy = "newest";

    private String detailProductId;
    private Products selectedProduct;

    public List<Categories> getActiveCategories() {
        return categoriesFacade.findAll().stream()
                .filter(Categories::getActive)
                .collect(Collectors.toList());
    }

    public List<String> getAvailableBrands() {
        return productsFacade.findAll().stream()
                .filter(Products::getActive)
                .map(Products::getBrandName)
                .filter(Objects::nonNull)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    public List<Discounts> getActiveDiscounts() {
        Date now = new Date();
        return discountsFacade.findAll().stream()
                .filter(Discounts::getActive)
                .filter(d -> d.getUsedCount() < d.getUsageLimit())
                .filter(d -> (d.getStartDate() == null || !now.before(d.getStartDate()))
                        && (d.getEndDate() == null || !now.after(d.getEndDate())))
                .collect(Collectors.toList());
    }

    public List<Products> getFeaturedProducts() {
        List<Products> active = productsFacade.findAll().stream()
                .filter(Products::getActive)
                .collect(Collectors.toList());
        return active.size() > 8 ? active.subList(0, 8) : active;
    }

    public List<Products> getFilteredProducts() {
        String kw = keyword != null ? keyword.trim().toLowerCase() : "";
        List<Products> list = productsFacade.findAll().stream()
                .filter(Products::getActive)
                .filter(p -> kw.isEmpty()
                        || (p.getProductName() != null && p.getProductName().toLowerCase().contains(kw))
                        || (p.getBrandName() != null && p.getBrandName().toLowerCase().contains(kw)))
                .filter(p -> selectedCategoryId == null || selectedCategoryId.isBlank()
                        || (p.getCategoryId() != null && selectedCategoryId.equals(p.getCategoryId().getCategoryId())))
                .filter(p -> selectedBrand == null || selectedBrand.isBlank()
                        || (p.getBrandName() != null && selectedBrand.equalsIgnoreCase(p.getBrandName())))
                .filter(p -> minPrice == null || (p.getSellingPrice() != null && p.getSellingPrice().compareTo(minPrice) >= 0))
                .filter(p -> maxPrice == null || (p.getSellingPrice() != null && p.getSellingPrice().compareTo(maxPrice) <= 0))
                .collect(Collectors.toList());

        if ("price_asc".equalsIgnoreCase(sortBy)) {
            list.sort(Comparator.comparing(Products::getSellingPrice, Comparator.nullsLast(Comparator.naturalOrder())));
        } else if ("price_desc".equalsIgnoreCase(sortBy)) {
            list.sort(Comparator.comparing(Products::getSellingPrice, Comparator.nullsLast(Comparator.reverseOrder())));
        } else if ("name_asc".equalsIgnoreCase(sortBy)) {
            list.sort(Comparator.comparing(Products::getProductName, String.CASE_INSENSITIVE_ORDER));
        }
        return list;
    }

    public int getProductStock(Products p) {
        if (p == null) return 0;
        if (p.getInventory() != null) {
            return Math.max(0, p.getInventory().getInStock() - p.getInventory().getReservedStock());
        }
        for (Inventory inv : inventoryFacade.findAll()) {
            if (inv.getProductId() != null && p.getProductId().equals(inv.getProductId().getProductId())) {
                return Math.max(0, inv.getInStock() - inv.getReservedStock());
            }
        }
        return 0;
    }

    public String searchFromHeader() { return "/products.xhtml?faces-redirect=true"; }

    public String filterByCategory(String categoryId) {
        this.selectedCategoryId = categoryId;
        return "/products.xhtml?faces-redirect=true";
    }

    public String filterByBrand(String brandName) {
        this.selectedBrand = brandName;
        return "/products.xhtml?faces-redirect=true";
    }

    public String resetFilters() {
        keyword = null; selectedCategoryId = null; selectedBrand = null;
        minPrice = null; maxPrice = null; sortBy = "newest";
        return "/products.xhtml?faces-redirect=true";
    }

    public void loadProductDetail() {
        if (detailProductId != null && !detailProductId.isBlank()) {
            this.selectedProduct = productsFacade.find(detailProductId);
        }
    }

    public List<Feedbacks> getProductFeedbacks() {
        if (selectedProduct == null) return Collections.emptyList();
        return feedbacksFacade.findAll().stream()
                .filter(f -> f.getOrderDetailId() != null
                        && f.getOrderDetailId().getProductId() != null
                        && selectedProduct.getProductId().equals(f.getOrderDetailId().getProductId().getProductId()))
                .filter(f -> f.getAllowed() == null || !"Hidden".equalsIgnoreCase(f.getAllowed()))
                .collect(Collectors.toList());
    }

    public String getKeyword() { return keyword; }
    public void setKeyword(String keyword) { this.keyword = keyword; }
    public String getSelectedCategoryId() { return selectedCategoryId; }
    public void setSelectedCategoryId(String selectedCategoryId) { this.selectedCategoryId = selectedCategoryId; }
    public String getSelectedBrand() { return selectedBrand; }
    public void setSelectedBrand(String selectedBrand) { this.selectedBrand = selectedBrand; }
    public BigDecimal getMinPrice() { return minPrice; }
    public void setMinPrice(BigDecimal minPrice) { this.minPrice = minPrice; }
    public BigDecimal getMaxPrice() { return maxPrice; }
    public void setMaxPrice(BigDecimal maxPrice) { this.maxPrice = maxPrice; }
    public String getSortBy() { return sortBy; }
    public void setSortBy(String sortBy) { this.sortBy = sortBy; }
    public String getDetailProductId() { return detailProductId; }
    public void setDetailProductId(String detailProductId) { this.detailProductId = detailProductId; }
    public Products getSelectedProduct() { return selectedProduct; }
}
