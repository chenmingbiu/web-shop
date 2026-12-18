package com.chenmingbiu.shop.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;

/**
 * 上传文件访问（/uploads/*）：仅在设置了环境变量 UPLOAD_DIR 时生效（Docker 部署），
 * 从卷目录读取商品图片并输出。路径做规范化校验，防目录穿越。
 */
@WebServlet(name = "UploadsServlet", urlPatterns = "/uploads/*")
public class UploadsServlet extends HttpServlet {

    /** 从 UPLOAD_DIR 读取文件输出，含路径穿越校验 */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String root = System.getenv("UPLOAD_DIR");
        if (root == null || root.isBlank()) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.length() <= 1) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        Path base = Paths.get(root.trim()).toAbsolutePath().normalize();
        Path file = base.resolve(pathInfo.substring(1)).normalize();
        if (!file.startsWith(base) || !Files.isRegularFile(file)) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        String name = file.getFileName().toString().toLowerCase(Locale.ROOT);
        String contentType;
        if (name.endsWith(".png")) {
            contentType = "image/png";
        } else if (name.endsWith(".jpg") || name.endsWith(".jpeg")) {
            contentType = "image/jpeg";
        } else if (name.endsWith(".gif")) {
            contentType = "image/gif";
        } else if (name.endsWith(".webp")) {
            contentType = "image/webp";
        } else {
            contentType = "application/octet-stream";
        }
        resp.setContentType(contentType);
        resp.setHeader("Cache-Control", "public, max-age=86400");
        resp.setContentLengthLong(Files.size(file));
        Files.copy(file, resp.getOutputStream());
    }
}
