package com.chenmingbiu.shop.servlet;

import com.chenmingbiu.shop.exception.BusinessException;
import com.chenmingbiu.shop.model.Address;
import com.chenmingbiu.shop.model.EmailLog;
import com.chenmingbiu.shop.model.Order;
import com.chenmingbiu.shop.service.MailService;
import com.chenmingbiu.shop.service.OrderService;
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
 * 订单控制器（/orders，受 AuthFilter 保护）：
 * GET /orders 我的订单；GET /orders/detail?id= 订单详情；
 * POST /orders/create 提交订单（PL）；POST /orders/pay 模拟支付。
 */
@WebServlet(name = "OrderServlet", urlPatterns = {"/orders", "/orders/*"})
public class OrderServlet extends HttpServlet {

    private OrderService orderService;
    private MailService mailService;

    /** 从 Spring 容器取订单业务与邮件服务 Bean */
    @Override
    public void init() {
        orderService = Beans.get(getServletContext(), OrderService.class);
        mailService = Beans.get(getServletContext(), MailService.class);
    }

    /** /orders 我的订单；/orders/detail?id= 订单详情 */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getPathInfo();
        if (path == null || "/".equals(path)) {
            list(req, resp);
        } else if ("/detail".equals(path)) {
            detail(req, resp);
        } else {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    /** /create 提交订单、/pay 模拟支付、/cancel 取消、/confirm 确认收货 */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getPathInfo();
        if ("/create".equals(path)) {
            create(req, resp);
        } else if ("/pay".equals(path)) {
            pay(req, resp);
        } else if ("/cancel".equals(path)) {
            cancel(req, resp);
        } else if ("/confirm".equals(path)) {
            confirm(req, resp);
        } else {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    /** 我的订单列表 */
    private void list(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        long userId = WebUtil.currentUserId(req);
        req.setAttribute("orders", orderService.listOrders(userId));
        WebUtil.forward(req, resp, "order/list.jsp");
    }

    /** 订单详情（校验归属） */
    private void detail(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        long userId = WebUtil.currentUserId(req);
        Long id = ParamUtil.toLongOrNull(req.getParameter("id"));
        if (id == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        try {
            Order order = orderService.getOrderOfUser(userId, id);
            req.setAttribute("order", order);
            req.setAttribute("items", orderService.listItems(order.getId()));
            req.setAttribute("payment", orderService.latestPayment(order.getId()).orElse(null));
            req.setAttribute("emailLogs", mailService.listByOrder(order.getId()));
            WebUtil.forward(req, resp, "order/detail.jsp");
        } catch (BusinessException e) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        }
    }

    /** 提交订单：addressId = 已有地址 ID 或 "new"（使用下方新填地址） */
    private void create(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        long userId = WebUtil.currentUserId(req);
        String addressIdParam = ParamUtil.trim(req.getParameter("addressId"));
        try {
            Order order;
            if ("new".equals(addressIdParam)) {
                Address newAddress = new Address();
                newAddress.setReceiver(ParamUtil.trim(req.getParameter("receiver")));
                newAddress.setPhone(ParamUtil.trim(req.getParameter("phone")));
                newAddress.setProvince(ParamUtil.trim(req.getParameter("province")));
                newAddress.setCity(ParamUtil.trim(req.getParameter("city")));
                newAddress.setDetail(ParamUtil.trim(req.getParameter("detail")));
                newAddress.setDefaultAddress("1".equals(req.getParameter("makeDefault")));
                order = orderService.createOrder(userId, null, newAddress);
            } else {
                Long addressId = ParamUtil.toLongOrNull(addressIdParam);
                if (addressId == null) {
                    throw new BusinessException("请选择收货地址");
                }
                order = orderService.createOrder(userId, addressId, null);
            }
            req.getSession().setAttribute("flash", "订单提交成功，请尽快完成支付");
            resp.sendRedirect(req.getContextPath() + "/orders/detail?id=" + order.getId());
        } catch (BusinessException e) {
            req.getSession().setAttribute("flashError", e.getMessage());
            resp.sendRedirect(req.getContextPath() + "/checkout");
        }
    }

    /** 模拟支付 */
    private void pay(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        long userId = WebUtil.currentUserId(req);
        Long orderId = ParamUtil.toLongOrNull(req.getParameter("orderId"));
        if (orderId == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        try {
            orderService.pay(userId, orderId, ParamUtil.trim(req.getParameter("method")));
            // 支付成功后发送订单确认邮件（失败只记台账，不影响支付结果）
            EmailLog mail = mailService.sendOrderConfirm(orderId);
            if (mail != null && "sent".equals(mail.getStatus())) {
                req.getSession().setAttribute("flash", "支付成功！订单确认邮件已发送至 " + mail.getRecipient());
            } else {
                req.getSession().setAttribute("flash", "支付成功！（订单确认邮件发送失败，详见本页下方「通知邮件记录」）");
            }
        } catch (BusinessException e) {
            req.getSession().setAttribute("flashError", e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/orders/detail?id=" + orderId);
    }

    /** 用户取消订单（仅待付款） */
    private void cancel(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        long userId = WebUtil.currentUserId(req);
        Long orderId = ParamUtil.toLongOrNull(req.getParameter("orderId"));
        if (orderId == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        try {
            orderService.cancelByUser(userId, orderId);
            req.getSession().setAttribute("flash", "订单已取消，库存已回补");
        } catch (BusinessException e) {
            req.getSession().setAttribute("flashError", e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/orders/detail?id=" + orderId);
    }

    /** 确认收货（仅已发货订单） */
    private void confirm(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        long userId = WebUtil.currentUserId(req);
        Long orderId = ParamUtil.toLongOrNull(req.getParameter("orderId"));
        if (orderId == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        try {
            orderService.confirmReceipt(userId, orderId);
            req.getSession().setAttribute("flash", "已确认收货，交易完成，感谢您的惠顾！");
        } catch (BusinessException e) {
            req.getSession().setAttribute("flashError", e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/orders/detail?id=" + orderId);
    }

}
