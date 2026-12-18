package com.chenmingbiu.shop.filter;

import com.chenmingbiu.shop.model.User;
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

/**
 * 管理员权限过滤器：在 AuthFilter 之后执行（web.xml 中声明顺序决定），
 * 此时登录态已保证；这里只校验角色，非管理员返回 403。
 */
public class AdminFilter implements Filter {

    /** 无初始化参数 */
    @Override
    public void init(FilterConfig filterConfig) {
    }

    /** 校验登录用户为管理员，否则返回 403 */
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        HttpSession session = req.getSession(false);
        Object loginUser = session == null ? null : session.getAttribute("loginUser");

        if (!(loginUser instanceof User user) || !user.isAdmin()) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "仅管理员可访问管理后台");
            return;
        }
        chain.doFilter(request, response);
    }

    /** 无资源需释放 */
    @Override
    public void destroy() {
    }
}
