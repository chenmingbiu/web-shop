package com.chenmingbiu.shop.filter;

import com.chenmingbiu.shop.model.User;
import com.chenmingbiu.shop.service.RememberMeService;
import com.chenmingbiu.shop.util.Beans;
import com.chenmingbiu.shop.util.CookieUtil;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * 登录校验过滤器：保护顾客相关路径（/account/*、/cart/*、/checkout、/orders/*）与管理后台（/admin/*）。
 * <ul>
 *   <li>Session 里有 loginUser → 放行</li>
 *   <li>否则尝试“记住我”Cookie 自动登录</li>
 *   <li>仍未登录 → 302 跳转登录页，并把原访问地址带在 redirect 参数里</li>
 * </ul>
 */
public class AuthFilter implements Filter {

    /** 无初始化参数 */
    @Override
    public void init(FilterConfig filterConfig) {
    }

    /** 登录校验：Session → 记住我自动登录 → 跳转登录页 */
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        HttpSession session = req.getSession(false);
        boolean loggedIn = session != null && session.getAttribute("loginUser") != null;

        if (!loggedIn) {
            loggedIn = tryRememberMeLogin(req);
        }

        if (loggedIn) {
            chain.doFilter(request, response);
            return;
        }

        // 记录原访问地址（路径 + 查询串），登录成功后跳回
        String target = req.getRequestURI().substring(req.getContextPath().length());
        String query = req.getQueryString();
        if (query != null && !query.isEmpty()) {
            target += "?" + query;
        }
        String redirect = URLEncoder.encode(target, StandardCharsets.UTF_8);
        resp.sendRedirect(req.getContextPath() + "/auth/login?redirect=" + redirect);
    }

    /** 用“记住我”Cookie 尝试自动登录；成功则写入 Session 并返回 true */
    private boolean tryRememberMeLogin(HttpServletRequest req) {
        String cookieValue = CookieUtil.get(req, RememberMeService.COOKIE_NAME);
        if (cookieValue == null) {
            return false;
        }
        RememberMeService rememberMeService = Beans.get(req.getServletContext(), RememberMeService.class);
        User user = rememberMeService.verify(cookieValue);
        if (user == null) {
            return false;
        }
        req.getSession(true).setAttribute("loginUser", user);
        return true;
    }

    /** 无资源需释放 */
    @Override
    public void destroy() {
    }
}
