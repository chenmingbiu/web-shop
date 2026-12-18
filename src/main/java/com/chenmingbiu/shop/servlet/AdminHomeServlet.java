package com.chenmingbiu.shop.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * 管理后台首页（/admin/，受 AuthFilter + AdminFilter 双重保护）。
 */
@WebServlet(name = "AdminHomeServlet", urlPatterns = {"/admin", "/admin/"})
public class AdminHomeServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/admin/index.jsp").forward(req, resp);
    }
}
