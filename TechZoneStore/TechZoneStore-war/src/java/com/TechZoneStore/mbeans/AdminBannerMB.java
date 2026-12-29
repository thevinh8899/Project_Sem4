package com.TechZoneStore.mbeans;

import com.TechZoneStore.filters.BannerImageServlet;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;

import java.io.IOException;
import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Quản lý Banner đơn giản cho Admin: xem danh sách, bật/ẩn và xóa banner.
 * Việc tải ảnh/đổi ảnh được xử lý trực tiếp qua BannerImageServlet (POST /banner-images).
 */
@Named("adminBannerMB")
@ViewScoped
public class AdminBannerMB implements Serializable {

    private static final long serialVersionUID = 1L;

    public static class BannerItem implements Serializable {
        private static final long serialVersionUID = 1L;
        private String id;
        private String label;
        private String imagePath;
        private boolean active;
        private String updatedAt;

        public BannerItem() {}

        public BannerItem(String id, String label, String imagePath, boolean active, String updatedAt) {
            this.id = id;
            this.label = label;
            this.imagePath = imagePath;
            this.active = active;
            this.updatedAt = updatedAt;
        }

        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        public String getLabel() { return label; }
        public void setLabel(String label) { this.label = label; }
        public String getImagePath() { return imagePath; }
        public void setImagePath(String imagePath) { this.imagePath = imagePath; }
        public boolean isActive() { return active; }
        public void setActive(boolean active) { this.active = active; }
        public String getUpdatedAt() { return updatedAt; }
        public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }
    }

    private List<BannerItem> banners = new ArrayList<>();

    @PostConstruct
    public void init() {
        ensureStorageAndDefaults();
        loadBanners();
    }

    private static Path getStorageDir() {
        return BannerImageServlet.getBannerStorageDir();
    }

    private static Path getMetaFile() {
        return getStorageDir().resolve("banners.tsv");
    }

    public static synchronized void ensureStorageAndDefaults() {
        try {
            Path dir = getStorageDir();
            Files.createDirectories(dir);
            if (!Files.exists(getMetaFile())) {
                createDefaultSvg(dir.resolve("default-banner-1.svg"), "TECHZONE STORE", "iPhone 16 Pro Max Chính Hãng VN/A", "#1971C2", "#228BE6");
                createDefaultSvg(dir.resolve("default-banner-2.svg"), "SIÊU ƯU ĐÃI SAMSUNG", "Galaxy S24 Ultra — Giảm trực tiếp & Trả góp 0%", "#1864AB", "#339AF0");
                createDefaultSvg(dir.resolve("default-banner-3.svg"), "PHỤ KIỆN CHÍNH HÃNG", "Sạc nhanh Anker GaN II — Bảo hành 1 đổi 1", "#1C7ED6", "#4DABF7");

                String now = nowStr();
                List<BannerItem> defaults = Arrays.asList(
                        new BannerItem("BN01", "Banner chính #1", "/banner-images/default-banner-1.svg", true, now),
                        new BannerItem("BN02", "Banner nổi bật #2", "/banner-images/default-banner-2.svg", true, now),
                        new BannerItem("BN03", "Banner phụ kiện #3", "/banner-images/default-banner-3.svg", true, now)
                );
                saveMetaListStatic(defaults);
            }
        } catch (IOException ignored) {
        }
    }

    private static void createDefaultSvg(Path target, String title, String subtitle, String c1, String c2) throws IOException {
        if (Files.exists(target)) return;
        String svg = "<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"1200\" height=\"400\" viewBox=\"0 0 1200 400\">"
                + "<rect width=\"1200\" height=\"400\" fill=\"" + c1 + "\"/>"
                + "<rect x=\"760\" y=\"-60\" width=\"520\" height=\"520\" rx=\"260\" fill=\"" + c2 + "\" opacity=\"0.35\"/>"
                + "<rect x=\"920\" y=\"60\" width=\"340\" height=\"340\" rx=\"170\" fill=\"#FFFFFF\" opacity=\"0.10\"/>"
                + "<text x=\"72\" y=\"175\" fill=\"#FFFFFF\" font-family=\"Segoe UI, Arial, sans-serif\" font-size=\"48\" font-weight=\"700\">" + title + "</text>"
                + "<text x=\"72\" y=\"235\" fill=\"#E7F5FF\" font-family=\"Segoe UI, Arial, sans-serif\" font-size=\"26\" font-weight=\"500\">" + subtitle + "</text>"
                + "<rect x=\"72\" y=\"275\" width=\"240\" height=\"44\" rx=\"8\" fill=\"#FFFFFF\"/>"
                + "<text x=\"192\" y=\"303\" text-anchor=\"middle\" fill=\"" + c1 + "\" font-family=\"Segoe UI, Arial, sans-serif\" font-size=\"17\" font-weight=\"700\">Khám phá ngay</text>"
                + "</svg>";
        Files.writeString(target, svg, StandardCharsets.UTF_8);
    }

    public static synchronized List<BannerItem> readMetaListStatic() {
        ensureStorageAndDefaults();
        List<BannerItem> list = new ArrayList<>();
        try {
            if (!Files.exists(getMetaFile())) return list;
            for (String line : Files.readAllLines(getMetaFile(), StandardCharsets.UTF_8)) {
                if (line == null || line.isBlank()) continue;
                String[] parts = line.split("\t", -1);
                if (parts.length >= 5) {
                    list.add(new BannerItem(parts[0], parts[1], parts[2], Boolean.parseBoolean(parts[3]), parts[4]));
                }
            }
        } catch (IOException ignored) {
        }
        return list;
    }

    public static synchronized void saveMetaListStatic(List<BannerItem> list) throws IOException {
        Files.createDirectories(getStorageDir());
        List<String> lines = new ArrayList<>();
        for (BannerItem b : list) {
            lines.add(String.join("\t",
                    safe(b.getId()),
                    safe(b.getLabel()),
                    safe(b.getImagePath()),
                    String.valueOf(b.isActive()),
                    safe(b.getUpdatedAt())));
        }
        Files.write(getMetaFile(), lines, StandardCharsets.UTF_8);
    }

    public static synchronized boolean replaceBannerImageStatic(String bannerId, String newImagePath) throws IOException {
        List<BannerItem> list = readMetaListStatic();
        boolean found = false;
        for (BannerItem item : list) {
            if (bannerId.equals(item.getId())) {
                item.setImagePath(newImagePath);
                item.setUpdatedAt(nowStr());
                found = true;
                break;
            }
        }
        if (found) {
            saveMetaListStatic(list);
        }
        return found;
    }

    public static synchronized void addBannerStatic(String newImagePath) throws IOException {
        List<BannerItem> list = readMetaListStatic();
        int nextNo = list.size() + 1;
        String id = "BN" + String.format("%02d", System.currentTimeMillis() % 100L) + nextNo;
        list.add(new BannerItem(id, "Banner #" + nextNo, newImagePath, true, nowStr()));
        saveMetaListStatic(list);
    }

    private void loadBanners() {
        this.banners = readMetaListStatic();
    }

    private static String safe(String s) {
        return s == null ? "" : s.replace("\t", " ").replace("\r", " ").replace("\n", " ").trim();
    }

    private static String nowStr() {
        return new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date());
    }

    public String resolveImageSrc(BannerItem b) {
        if (b == null || b.getImagePath() == null) return "";
        String p = b.getImagePath().trim();
        if (p.startsWith("http://") || p.startsWith("https://")) {
            return p;
        }
        String ctx = FacesContext.getCurrentInstance().getExternalContext().getRequestContextPath();
        if (!p.startsWith("/")) p = "/" + p;
        return ctx + p;
    }

    public List<BannerItem> getBanners() {
        loadBanners();
        return banners;
    }

    public List<BannerItem> getActiveBanners() {
        return getBanners().stream().filter(BannerItem::isActive).collect(Collectors.toList());
    }

    public void toggleActive(String bannerId) {
        if (bannerId == null) return;
        try {
            List<BannerItem> list = readMetaListStatic();
            for (BannerItem item : list) {
                if (bannerId.equals(item.getId())) {
                    item.setActive(!item.isActive());
                    item.setUpdatedAt(nowStr());
                    saveMetaListStatic(list);
                    addMsg(FacesMessage.SEVERITY_INFO, item.isActive()
                            ? "Shown " + item.getLabel() + " on storefront."
                            : "Hidden " + item.getLabel() + " from storefront.");
                    break;
                }
            }
            loadBanners();
        } catch (IOException e) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Failed to update banner visibility: " + e.getMessage());
        }
    }

    public void deleteBanner(String bannerId) {
        if (bannerId == null) return;
        try {
            List<BannerItem> list = readMetaListStatic();
            list.removeIf(b -> bannerId.equals(b.getId()));
            saveMetaListStatic(list);
            loadBanners();
            addMsg(FacesMessage.SEVERITY_INFO, "Deleted banner successfully.");
        } catch (IOException e) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Failed to delete banner: " + e.getMessage());
        }
    }

    private void addMsg(FacesMessage.Severity sev, String text) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(sev, text, null));
    }
}
