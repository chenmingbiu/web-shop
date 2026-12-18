package com.chenmingbiu.shop.servlet;

import com.chenmingbiu.shop.exception.BusinessException;
import com.chenmingbiu.shop.model.Product;
import com.chenmingbiu.shop.model.ProductQuery;
import com.chenmingbiu.shop.service.CategoryService;
import com.chenmingbiu.shop.service.ProductService;
import com.chenmingbiu.shop.util.Beans;
import com.chenmingbiu.shop.util.ParamUtil;
import com.chenmingbiu.shop.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/**
 * 管理后台 · 商品目录管理（/admin/products）：
 * 列表（搜索/筛选/分页）、新增与编辑表单、保存（multipart 图片上传）、删除、上下架。
 */
@WebServlet(name = "AdminProductServlet", urlPatterns = {"/admin/products", "/admin/products/*"})
@MultipartConfig(maxFileSize = 5 * 1024 * 1024, maxRequestSize = 8 * 1024 * 1024, fileSizeThreshold = 1024 * 1024)
public class AdminProductServlet extends HttpServlet {

    private static final Set<String> ALLOWED_IMAGE_EXT = Set.of("jpg", "jpeg", "png", "gif", "webp");
    private static final String UPLOAD_REL_DIR = "static/uploads/products";

    private ProductService productService;
    private CategoryService categoryService;

    /** 从 Spring 容器取商品与分类业务 Bean */
    @Override
    public void init() {
        productService = Beans.get(getServletContext(), ProductService.class);
        categoryService = Beans.get(getServletContext(), CategoryService.class);
    }

    /** /admin/products 列表；/admin/products/edit 新增/编辑表单 */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getPathInfo();
        if (path == null || "/".equals(path)) {
            list(req, resp);
        } else if ("/edit".equals(path)) {
            editForm(req, resp);
        } else {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    /** /save 保存；/delete 删除；/status 上下架 */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getPathInfo();
        if ("/save".equals(path)) {
            save(req, resp);
        } else if ("/delete".equals(path)) {
            delete(req, resp);
        } else if ("/status".equals(path)) {
            changeStatus(req, resp);
        } else {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    /** 后台商品列表：关键词 / 分类 / 状态筛选 + 分页 */
    private void list(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        ProductQuery query = new ProductQuery();
        query.setKeyword(ParamUtil.trim(req.getParameter("keyword")));
        query.setCategoryId(ParamUtil.toLongOrNull(req.getParameter("categoryId")));
        String status = ParamUtil.trim(req.getParameter("status"));
        query.setStatus(status.isEmpty() ? null : status);
        String sort = ParamUtil.trim(req.getParameter("sort"));
        query.setSort(sort.isEmpty() ? "default" : sort);
        query.setPage(ParamUtil.toIntOr(req.getParameter("page"), 1));

        req.setAttribute("pageResult", productService.searchForAdmin(query));
        req.setAttribute("query", query);
        req.setAttribute("categories", categoryService.listAll());
        WebUtil.forward(req, resp, "admin/product/list.jsp");
    }

    /** 新增（无 id）或编辑（?id=）表单 */
    private void editForm(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String idParam = ParamUtil.trim(req.getParameter("id"));
        if (!idParam.isEmpty()) {
            try {
                req.setAttribute("product", productService.getById(Long.parseLong(idParam)));
            } catch (NumberFormatException | BusinessException e) {
                req.getSession().setAttribute("flashError",
                        e instanceof BusinessException ? e.getMessage() : "商品ID非法");
                resp.sendRedirect(req.getContextPath() + "/admin/products");
                return;
            }
        }
        req.setAttribute("categories", categoryService.listAll());
        WebUtil.forward(req, resp, "admin/product/form.jsp");
    }

    /** 保存商品（新增或修改），含图片上传 */
    private void save(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Product product = new Product();
        try {
            fillProduct(product, req);
            String newImage = storeUploadedImage(req);
            if (newImage != null) {
                product.setImageUrl(newImage);
            }
            if (product.getId() == null) {
                productService.create(product);
                req.getSession().setAttribute("flash", "商品「" + product.getName() + "」已新增");
            } else {
                productService.update(product);
                req.getSession().setAttribute("flash", "商品「" + product.getName() + "」已更新");
            }
            resp.sendRedirect(req.getContextPath() + "/admin/products");
        } catch (BusinessException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("product", product);
            req.setAttribute("categories", categoryService.listAll());
            WebUtil.forward(req, resp, "admin/product/form.jsp");
        }
    }

    /** 删除商品，结果以 flash/flashError 提示 */
    private void delete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Long id = ParamUtil.toLongOrNull(req.getParameter("id"));
        try {
            if (id == null) {
                throw new BusinessException("参数错误");
            }
            productService.delete(id);
            req.getSession().setAttribute("flash", "商品已删除");
        } catch (BusinessException e) {
            req.getSession().setAttribute("flashError", e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/admin/products");
    }

    /** 上架 / 下架切换 */
    private void changeStatus(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Long id = ParamUtil.toLongOrNull(req.getParameter("id"));
        String status = ParamUtil.trim(req.getParameter("status"));
        try {
            if (id == null) {
                throw new BusinessException("参数错误");
            }
            productService.updateStatus(id, status);
            req.getSession().setAttribute("flash", "on_sale".equals(status) ? "商品已上架" : "商品已下架");
        } catch (BusinessException e) {
            req.getSession().setAttribute("flashError", e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/admin/products");
    }

    /** 把表单字段读进 Product（数字格式错误抛 BusinessException，由调用方回显到表单） */
    private static void fillProduct(Product p, HttpServletRequest req) {
        String idParam = ParamUtil.trim(req.getParameter("id"));
        if (!idParam.isEmpty()) {
            try {
                p.setId(Long.parseLong(idParam));
            } catch (NumberFormatException e) {
                throw new BusinessException("商品ID非法");
            }
        }
        p.setName(ParamUtil.trim(req.getParameter("name")));
        p.setCategoryId(ParamUtil.toLongOrNull(req.getParameter("categoryId")));
        p.setDescription(ParamUtil.trim(req.getParameter("description")));

        String priceStr = ParamUtil.trim(req.getParameter("price"));
        if (!priceStr.isEmpty()) {
            try {
                p.setPrice(new BigDecimal(priceStr).setScale(2, RoundingMode.HALF_UP));
            } catch (NumberFormatException e) {
                throw new BusinessException("价格格式不正确（示例：99.00）");
            }
        }
        String stockStr = ParamUtil.trim(req.getParameter("stock"));
        if (!stockStr.isEmpty()) {
            try {
                p.setStock(Integer.parseInt(stockStr));
            } catch (NumberFormatException e) {
                throw new BusinessException("库存须为整数");
            }
        }
        String status = ParamUtil.trim(req.getParameter("status"));
        p.setStatus(status.isEmpty() ? "on_sale" : status);
    }

    /**
     * 保存上传的商品图片到 webapp/static/uploads/products/，文件名用 UUID 重新生成；
     * 未选择文件返回 null。校验扩展名、Content-Type 与大小。
     */
    private String storeUploadedImage(HttpServletRequest req) throws IOException, ServletException {
        String requestType = req.getContentType();
        if (requestType == null || !requestType.toLowerCase(Locale.ROOT).startsWith("multipart/")) {
            return null;  // 非 multipart 请求没有文件域
        }
        Part part = req.getPart("image");
        if (part == null || part.getSize() == 0) {
            return null;
        }
        if (part.getSize() > 5L * 1024 * 1024) {
            throw new BusinessException("图片不能超过 5MB");
        }
        String submitted = part.getSubmittedFileName();
        String ext = "";
        if (submitted != null) {
            int dot = submitted.lastIndexOf('.');
            if (dot >= 0) {
                ext = submitted.substring(dot + 1).toLowerCase(Locale.ROOT);
            }
        }
        if (!ALLOWED_IMAGE_EXT.contains(ext)) {
            throw new BusinessException("仅支持 jpg / jpeg / png / gif / webp 格式的图片");
        }
        String contentType = part.getContentType();
        if (contentType == null || !contentType.toLowerCase(Locale.ROOT).startsWith("image/")) {
            throw new BusinessException("上传的文件不是图片");
        }
        Path dir = resolveProductUploadDir();
        Files.createDirectories(dir);
        String filename = UUID.randomUUID() + "." + ext;
        try (InputStream in = part.getInputStream()) {
            Files.copy(in, dir.resolve(filename), StandardCopyOption.REPLACE_EXISTING);
        }
        return productImageUrlPrefix() + filename;
    }

    /**
     * 商品图片存放目录：配置了环境变量 UPLOAD_DIR 时存到 ${UPLOAD_DIR}/products
     * （Docker 部署挂卷，容器重建不丢图）；否则存 webapp 内的 static/uploads/products（本地开发）。
     */
    private Path resolveProductUploadDir() {
        String envDir = envUploadDir();
        if (envDir != null) {
            return Paths.get(envDir, "products");
        }
        String realDir = getServletContext().getRealPath("/" + UPLOAD_REL_DIR);
        if (realDir == null) {
            throw new BusinessException("服务器无法定位上传目录");
        }
        return Paths.get(realDir);
    }

    /** 图片 URL 前缀：与存放位置配套（UPLOAD_DIR 模式由 UploadsServlet 提供 /uploads/* 访问） */
    private static String productImageUrlPrefix() {
        return envUploadDir() != null ? "uploads/products/" : UPLOAD_REL_DIR + "/";
    }

    /** 读 UPLOAD_DIR 环境变量，未配置返回 null（走 webapp 内目录） */
    private static String envUploadDir() {
        String value = System.getenv("UPLOAD_DIR");
        return (value == null || value.isBlank()) ? null : value.trim();
    }

}
