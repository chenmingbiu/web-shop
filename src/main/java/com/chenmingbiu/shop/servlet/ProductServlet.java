package com.chenmingbiu.shop.servlet;

import com.chenmingbiu.shop.exception.BusinessException;
import com.chenmingbiu.shop.model.PageResult;
import com.chenmingbiu.shop.model.Product;
import com.chenmingbiu.shop.model.ProductQuery;
import com.chenmingbiu.shop.service.CategoryService;
import com.chenmingbiu.shop.service.ProductService;
import com.chenmingbiu.shop.util.Beans;
import com.chenmingbiu.shop.util.ParamUtil;
import com.chenmingbiu.shop.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * 前台商品控制器（/products）：
 * <ul>
 *   <li>GET /products —— 商品列表（关键词查询、分类筛选、排序、分页）</li>
 *   <li>GET /products/detail?id= —— 商品详情（仅上架商品可见）</li>
 * </ul>
 */
@WebServlet(name = "ProductServlet", urlPatterns = {"/products", "/products/*"})
public class ProductServlet extends HttpServlet {

    private ProductService productService;
    private CategoryService categoryService;

    /** 从 Spring 容器取商品与分类业务 Bean */
    @Override
    public void init() {
        productService = Beans.get(getServletContext(), ProductService.class);
        categoryService = Beans.get(getServletContext(), CategoryService.class);
    }

    /** /products 列表；/products/detail?id= 详情 */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getPathInfo();
        if (path == null || "/".equals(path) || "/list".equals(path)) {
            list(req, resp);
        } else if ("/detail".equals(path)) {
            detail(req, resp);
        } else {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    /** 解析查询参数并渲染商品列表（支持关键词/分类/排序/分页） */
    private void list(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        ProductQuery query = new ProductQuery();
        query.setKeyword(ParamUtil.trim(req.getParameter("keyword")));
        query.setCategoryId(ParamUtil.toLongOrNull(req.getParameter("categoryId")));
        String sort = ParamUtil.trim(req.getParameter("sort"));
        query.setSort(sort.isEmpty() ? "default" : sort);
        query.setPage(ParamUtil.toIntOr(req.getParameter("page"), 1));

        PageResult<Product> pageResult = productService.searchForShop(query);
        req.setAttribute("pageResult", pageResult);
        req.setAttribute("query", query);
        req.setAttribute("categories", categoryService.listAll());
        WebUtil.forward(req, resp, "product/list.jsp");
    }

    /** 商品详情页（仅上架商品可见） */
    private void detail(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Long id = ParamUtil.toLongOrNull(req.getParameter("id"));
        if (id == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        try {
            Product product = productService.getOnSale(id);
            req.setAttribute("product", product);
            WebUtil.forward(req, resp, "product/detail.jsp");
        } catch (BusinessException e) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        }
    }
}
