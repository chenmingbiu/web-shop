package com.chenmingbiu.shop.servlet;

import com.chenmingbiu.shop.exception.BusinessException;
import com.chenmingbiu.shop.model.Category;
import com.chenmingbiu.shop.service.CategoryService;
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
 * 管理后台 · 分类管理（/admin/categories）：
 * 列表 + 新增、编辑表单、保存（新增/修改）、删除。
 */
@WebServlet(name = "AdminCategoryServlet", urlPatterns = {"/admin/categories", "/admin/categories/*"})
public class AdminCategoryServlet extends HttpServlet {

    private CategoryService categoryService;

    /** 从 Spring 容器取分类业务 Bean */
    @Override
    public void init() {
        categoryService = Beans.get(getServletContext(), CategoryService.class);
    }

    /** /admin/categories 列表；/admin/categories/edit?id= 编辑表单 */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getPathInfo();
        if (path == null || "/".equals(path)) {
            req.setAttribute("categories", categoryService.listAll());
            WebUtil.forward(req, resp, "admin/category/list.jsp");
        } else if ("/edit".equals(path)) {
            Long id = ParamUtil.toLongOrNull(req.getParameter("id"));
            if (id == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            try {
                req.setAttribute("category", categoryService.getById(id));
                WebUtil.forward(req, resp, "admin/category/form.jsp");
            } catch (BusinessException e) {
                req.getSession().setAttribute("flashError", e.getMessage());
                resp.sendRedirect(req.getContextPath() + "/admin/categories");
            }
        } else {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    /** /save 保存（新增或修改），/delete 删除 */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getPathInfo();
        if ("/save".equals(path)) {
            save(req, resp);
        } else if ("/delete".equals(path)) {
            delete(req, resp);
        } else {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    /** 保存分类：失败时回到对应页面回显错误 */
    private void save(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Long id = ParamUtil.toLongOrNull(req.getParameter("id"));
        String name = ParamUtil.trim(req.getParameter("name"));
        int sortOrder = ParamUtil.toIntOr(req.getParameter("sortOrder"), 0);
        try {
            if (id == null) {
                categoryService.create(name, sortOrder);
                req.getSession().setAttribute("flash", "分类「" + name + "」已新增");
            } else {
                categoryService.update(id, name, sortOrder);
                req.getSession().setAttribute("flash", "分类已更新");
            }
            resp.sendRedirect(req.getContextPath() + "/admin/categories");
        } catch (BusinessException e) {
            req.setAttribute("error", e.getMessage());
            if (id == null) {
                // 新增失败：回到列表页（保留列表页上的新增表单输入）
                req.setAttribute("formName", name);
                req.setAttribute("formSortOrder", sortOrder);
                req.setAttribute("categories", categoryService.listAll());
                WebUtil.forward(req, resp, "admin/category/list.jsp");
            } else {
                // 修改失败：回到编辑表单
                Category c = new Category();
                c.setId(id);
                c.setName(name);
                c.setSortOrder(sortOrder);
                req.setAttribute("category", c);
                WebUtil.forward(req, resp, "admin/category/form.jsp");
            }
        }
    }

    /** 删除分类：有商品时以 flashError 提示 */
    private void delete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Long id = ParamUtil.toLongOrNull(req.getParameter("id"));
        try {
            if (id == null) {
                throw new BusinessException("参数错误");
            }
            categoryService.delete(id);
            req.getSession().setAttribute("flash", "分类已删除");
        } catch (BusinessException e) {
            req.getSession().setAttribute("flashError", e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/admin/categories");
    }

}
