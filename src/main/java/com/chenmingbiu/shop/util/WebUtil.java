package com.chenmingbiu.shop.util;

import com.chenmingbiu.shop.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Web 层小工具：登录用户读取与视图转发。
 * 各 Servlet 原先各自私有的一份 currentUserId / forward 统一收拢到这里，避免重复代码。
 */
public final class WebUtil {

    private WebUtil() {
    }

    /** 取当前登录用户（位于 AuthFilter 保护的路径上时一定非空） */
    public static User currentUser(HttpServletRequest req) {
        return (User) req.getSession().getAttribute("loginUser");
    }

    /** 取当前登录用户 ID */
    public static long currentUserId(HttpServletRequest req) {
        return currentUser(req).getId();
    }

    /** 转发到 /WEB-INF/views/ 下的 JSP 视图（view 形如 "auth/login.jsp"） */
    public static void forward(HttpServletRequest req, HttpServletResponse resp, String view)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/" + view).forward(req, resp);
    }
}
