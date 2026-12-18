package com.chenmingbiu.shop.servlet;

import com.chenmingbiu.shop.exception.BusinessException;
import com.chenmingbiu.shop.model.EmailLog;
import com.chenmingbiu.shop.model.Order;
import com.chenmingbiu.shop.model.OrderQuery;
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
 * 管理后台 · 订单管理（/admin/orders）：
 * 列表（关键词 + 状态筛选 + 分页）、详情、发货（触发发货邮件）、取消（回补库存）、重发通知邮件。
 */
@WebServlet(name = "AdminOrderServlet", urlPatterns = {"/admin/orders", "/admin/orders/*"})
public class AdminOrderServlet extends HttpServlet {

    private OrderService orderService;
    private MailService mailService;

    /** 从 Spring 容器取订单业务与邮件服务 Bean */
    @Override
    public void init() {
        orderService = Beans.get(getServletContext(), OrderService.class);
        mailService = Beans.get(getServletContext(), MailService.class);
    }

    /** /admin/orders 列表；/admin/orders/detail?id= 详情 */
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

    /** /ship 发货；/cancel 取消；/resend 重发通知邮件 */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getPathInfo();
        if ("/ship".equals(path)) {
            ship(req, resp);
        } else if ("/cancel".equals(path)) {
            cancel(req, resp);
        } else if ("/resend".equals(path)) {
            resend(req, resp);
        } else {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    /** 订单列表：关键词 + 状态筛选 + 分页 */
    private void list(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        OrderQuery query = new OrderQuery();
        query.setKeyword(ParamUtil.trim(req.getParameter("keyword")));
        String status = ParamUtil.trim(req.getParameter("status"));
        query.setStatus(status.isEmpty() ? null : status);
        query.setPage(ParamUtil.toIntOr(req.getParameter("page"), 1));
        req.setAttribute("pageResult", orderService.searchForAdmin(query));
        req.setAttribute("query", query);
        WebUtil.forward(req, resp, "admin/order/list.jsp");
    }

    /** 订单详情：含明细、支付流水与邮件台账 */
    private void detail(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Long id = ParamUtil.toLongOrNull(req.getParameter("id"));
        if (id == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        try {
            Order order = orderService.getOrder(id);
            req.setAttribute("order", order);
            req.setAttribute("items", orderService.listItems(order.getId()));
            req.setAttribute("payment", orderService.latestPayment(order.getId()).orElse(null));
            req.setAttribute("emailLogs", mailService.listByOrder(order.getId()));
            WebUtil.forward(req, resp, "admin/order/detail.jsp");
        } catch (BusinessException e) {
            req.getSession().setAttribute("flashError", e.getMessage());
            resp.sendRedirect(req.getContextPath() + "/admin/orders");
        }
    }

    /** 发货：已付款 → 已发货，并发出发货通知邮件 */
    private void ship(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Long id = ParamUtil.toLongOrNull(req.getParameter("id"));
        try {
            if (id == null) {
                throw new BusinessException("参数错误");
            }
            orderService.ship(id);
            EmailLog mail = mailService.sendShipNotify(id);
            if (mail != null && "sent".equals(mail.getStatus())) {
                req.getSession().setAttribute("flash", "订单已发货，发货通知邮件已发送至 " + mail.getRecipient());
            } else {
                req.getSession().setAttribute("flash", "订单已发货（发货通知邮件发送失败，可在本页重发）");
            }
        } catch (BusinessException e) {
            req.getSession().setAttribute("flashError", e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/admin/orders/detail?id=" + id);
    }

    /** 取消订单（待付款 / 已付款）并回补库存 */
    private void cancel(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Long id = ParamUtil.toLongOrNull(req.getParameter("id"));
        try {
            if (id == null) {
                throw new BusinessException("参数错误");
            }
            orderService.cancelByAdmin(id);
            req.getSession().setAttribute("flash", "订单已取消，库存已回补（已付款订单按模拟退款处理）");
        } catch (BusinessException e) {
            req.getSession().setAttribute("flashError", e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/admin/orders/detail?id=" + id);
    }

    /** 重发通知邮件：type = order_confirm / ship_notify */
    private void resend(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Long id = ParamUtil.toLongOrNull(req.getParameter("orderId"));
        String type = ParamUtil.trim(req.getParameter("type"));
        if (id == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        try {
            orderService.getOrder(id);
            EmailLog mail = EmailLog.TYPE_SHIP_NOTIFY.equals(type)
                    ? mailService.sendShipNotify(id)
                    : mailService.sendOrderConfirm(id);
            if (mail != null && "sent".equals(mail.getStatus())) {
                req.getSession().setAttribute("flash", "邮件已重新发送至 " + mail.getRecipient());
            } else {
                req.getSession().setAttribute("flashError",
                        "邮件重发失败：" + (mail == null ? "订单不存在" : mail.getErrorMsg()));
            }
        } catch (BusinessException e) {
            req.getSession().setAttribute("flashError", e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/admin/orders/detail?id=" + id);
    }

}
