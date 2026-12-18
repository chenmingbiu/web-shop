package com.chenmingbiu.shop.servlet;

import com.chenmingbiu.shop.exception.BusinessException;
import com.chenmingbiu.shop.model.CartItem;
import com.chenmingbiu.shop.service.CartService;
import com.chenmingbiu.shop.util.Beans;
import com.chenmingbiu.shop.util.ParamUtil;
import com.chenmingbiu.shop.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

/**
 * 购物车控制器（/cart，受 AuthFilter 保护）：
 * GET /cart 查看；POST /cart/add 加购、/cart/update 改数量、/cart/remove 删除。
 */
@WebServlet(name = "CartServlet", urlPatterns = {"/cart", "/cart/*"})
public class CartServlet extends HttpServlet {

    private CartService cartService;

    /** 从 Spring 容器取购物车业务 Bean */
    @Override
    public void init() {
        cartService = Beans.get(getServletContext(), CartService.class);
    }

    /** 查看购物车；/cart/add 的 GET 请求兜底跳回购物车页 */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getPathInfo();
        if (path == null || "/".equals(path)) {
            showCart(req, resp);
        } else if ("/add".equals(path)) {
            // 未登录访问 /cart/add 时 AuthFilter 会跳登录；登录后 GET 回来兜底到购物车页
            resp.sendRedirect(req.getContextPath() + "/cart");
        } else {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    /** /add 加购、/update 改数量、/remove 删除 */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getPathInfo();
        if ("/add".equals(path)) {
            add(req, resp);
        } else if ("/update".equals(path)) {
            update(req, resp);
        } else if ("/remove".equals(path)) {
            remove(req, resp);
        } else {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    /** 加载购物车并转发到列表页 */
    private void showCart(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        long userId = WebUtil.currentUserId(req);
        List<CartItem> items = cartService.listCart(userId);
        req.setAttribute("items", items);
        req.setAttribute("total", cartService.totalOf(items));
        WebUtil.forward(req, resp, "cart/list.jsp");
    }

    /** 加入购物车（POST） */
    private void add(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        long userId = WebUtil.currentUserId(req);
        Long productId = ParamUtil.toLongOrNull(req.getParameter("productId"));
        int quantity = ParamUtil.toIntOr(req.getParameter("quantity"), 1);
        try {
            if (productId == null) {
                throw new BusinessException("商品参数错误");
            }
            cartService.addToCart(userId, productId, quantity);
            req.getSession().setAttribute("flash", "已加入购物车");
        } catch (BusinessException e) {
            req.getSession().setAttribute("flashError", e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/cart");
    }

    /** 修改数量（POST） */
    private void update(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        long userId = WebUtil.currentUserId(req);
        Long itemId = ParamUtil.toLongOrNull(req.getParameter("itemId"));
        int quantity = ParamUtil.toIntOr(req.getParameter("quantity"), 1);
        try {
            if (itemId == null) {
                throw new BusinessException("参数错误");
            }
            cartService.updateQuantity(userId, itemId, quantity);
            req.getSession().setAttribute("flash", "数量已更新");
        } catch (BusinessException e) {
            req.getSession().setAttribute("flashError", e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/cart");
    }

    /** 移除条目（POST） */
    private void remove(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        long userId = WebUtil.currentUserId(req);
        Long itemId = ParamUtil.toLongOrNull(req.getParameter("itemId"));
        try {
            if (itemId == null) {
                throw new BusinessException("参数错误");
            }
            cartService.removeItem(userId, itemId);
            req.getSession().setAttribute("flash", "已移出购物车");
        } catch (BusinessException e) {
            req.getSession().setAttribute("flashError", e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/cart");
    }

}
