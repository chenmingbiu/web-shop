package com.chenmingbiu.shop.servlet;

import com.chenmingbiu.shop.model.CartItem;
import com.chenmingbiu.shop.model.User;
import com.chenmingbiu.shop.service.AddressService;
import com.chenmingbiu.shop.service.CartService;
import com.chenmingbiu.shop.util.Beans;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

/**
 * 结算页（/checkout，受 AuthFilter 保护）：确认购物车商品、选择或填写收货地址，提交订单。
 */
@WebServlet(name = "CheckoutServlet", urlPatterns = "/checkout")
public class CheckoutServlet extends HttpServlet {

    private CartService cartService;
    private AddressService addressService;

    @Override
    public void init() {
        cartService = Beans.get(getServletContext(), CartService.class);
        addressService = Beans.get(getServletContext(), AddressService.class);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        long userId = ((User) req.getSession().getAttribute("loginUser")).getId();
        List<CartItem> items = cartService.listCart(userId);
        if (items.isEmpty()) {
            req.getSession().setAttribute("flashError", "购物车是空的，先去挑选商品吧");
            resp.sendRedirect(req.getContextPath() + "/cart");
            return;
        }
        req.setAttribute("items", items);
        req.setAttribute("total", cartService.totalOf(items));
        req.setAttribute("addresses", addressService.listByUser(userId));
        req.getRequestDispatcher("/WEB-INF/views/checkout.jsp").forward(req, resp);
    }
}
