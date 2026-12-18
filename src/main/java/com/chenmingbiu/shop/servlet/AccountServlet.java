package com.chenmingbiu.shop.servlet;

import com.chenmingbiu.shop.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * 个人中心控制器（/account/*，受 AuthFilter 保护）：目前提供 /account/profile 资料页。
 */
@WebServlet(name = "AccountServlet", urlPatterns = "/account/*")
public class AccountServlet extends HttpServlet {

    /** 只支持 /account/profile，其余 404 */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getPathInfo() == null ? "/profile" : req.getPathInfo();
        if ("/profile".equals(path)) {
            WebUtil.forward(req, resp, "account/profile.jsp");
        } else {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }
}
