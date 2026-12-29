package com.TechZoneStore.filters;

import com.TechZoneStore.ebeans.Accounts;
import com.TechZoneStore.mbeans.AdminBannerMB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

/**
 * Phục vụ ảnh banner (GET /banner-images/{file}) và tiếp nhận upload/đổi ảnh banner (POST /banner-images)
 * trực tiếp bằng Servlet @MultipartConfig để đảm bảo hoạt động ổn định 100% trên GlassFish 8.
 */
@WebServlet(urlPatterns = {"/banner-images", "/banner-images/*"})
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,
        maxFileSize = 10 * 1024 * 1024,
        maxRequestSize = 20 * 1024 * 1024
)
public class BannerImageServlet extends HttpServlet {

    public static Path getBannerStorageDir() {
        return Paths.get(System.getProperty("user.home"), ".techzonestore", "banners");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.length() <= 1) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        String fileName = Paths.get(pathInfo.substring(1)).getFileName().toString();
        Path file = getBannerStorageDir().resolve(fileName).normalize();
        if (!file.startsWith(getBannerStorageDir()) || !Files.exists(file) || !Files.isRegularFile(file)) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        String contentType = getServletContext().getMimeType(fileName);
        if (contentType == null) {
            String lower = fileName.toLowerCase();
            if (lower.endsWith(".svg")) contentType = "image/svg+xml";
            else if (lower.endsWith(".png")) contentType = "image/png";
            else if (lower.endsWith(".webp")) contentType = "image/webp";
            else if (lower.endsWith(".gif")) contentType = "image/gif";
            else contentType = "image/jpeg";
        }
        resp.setContentType(contentType);
        resp.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        resp.setContentLengthLong(Files.size(file));
        Files.copy(file, resp.getOutputStream());
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession(false);
        Accounts logged = session != null ? (Accounts) session.getAttribute("loggedUser") : null;
        if (logged == null || !logged.getActive()) {
            resp.sendRedirect(req.getContextPath() + "/faces/login.xhtml");
            return;
        }

        String bannerId = req.getParameter("bannerId");
        String imageUrl = req.getParameter("imageUrl");
        Part filePart = null;
        try {
            filePart = req.getPart("bannerFile");
        } catch (Exception ignored) {
        }

        try {
            String newImagePath = null;

            if (filePart != null && filePart.getSize() > 0) {
                if (filePart.getSize() > 5L * 1024L * 1024L) {
                    redirectWithStatus(req, resp, "error", "Image size exceeds the 5MB limit.");
                    return;
                }
                String ext = extractImageExtension(filePart.getSubmittedFileName());
                if (ext == null) {
                    redirectWithStatus(req, resp, "error", "Only JPG, PNG, WEBP, GIF, or SVG images are supported.");
                    return;
                }
                Files.createDirectories(getBannerStorageDir());
                String storedName = "banner_" + System.currentTimeMillis() + "." + ext;
                Path target = getBannerStorageDir().resolve(storedName);
                try (InputStream in = filePart.getInputStream()) {
                    Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
                }
                newImagePath = "/banner-images/" + storedName;
            } else if (imageUrl != null && !imageUrl.isBlank()) {
                String cleanUrl = imageUrl.trim();
                if (!cleanUrl.startsWith("http://") && !cleanUrl.startsWith("https://")) {
                    redirectWithStatus(req, resp, "error", "Image URL must start with http:// or https://.");
                    return;
                }
                newImagePath = cleanUrl;
            } else {
                redirectWithStatus(req, resp, "error", "Please select an image file or paste an image URL.");
                return;
            }

            if (bannerId != null && !bannerId.isBlank()) {
                boolean updated = AdminBannerMB.replaceBannerImageStatic(bannerId.trim(), newImagePath);
                if (updated) {
                    redirectWithStatus(req, resp, "ok", "Banner image updated successfully.");
                } else {
                    redirectWithStatus(req, resp, "error", "Target banner not found.");
                }
            } else {
                AdminBannerMB.addBannerStatic(newImagePath);
                redirectWithStatus(req, resp, "ok", "Added new banner image successfully.");
            }
        } catch (Exception e) {
            redirectWithStatus(req, resp, "error", "Failed to save banner image: " + e.getMessage());
        }
    }

    private void redirectWithStatus(HttpServletRequest req, HttpServletResponse resp, String type, String message) throws IOException {
        String encoded = URLEncoder.encode(message, StandardCharsets.UTF_8);
        resp.sendRedirect(req.getContextPath() + "/faces/admin/banners.xhtml?" + type + "=" + encoded);
    }

    private String extractImageExtension(String fileName) {
        if (fileName == null) return null;
        int dot = fileName.lastIndexOf('.');
        if (dot < 0) return null;
        String ext = fileName.substring(dot + 1).toLowerCase();
        if (ext.equals("jpg") || ext.equals("jpeg") || ext.equals("png") || ext.equals("webp") || ext.equals("gif") || ext.equals("svg")) {
            return ext;
        }
        return null;
    }
}
