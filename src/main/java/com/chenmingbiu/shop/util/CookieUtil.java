package com.chenmingbiu.shop.util;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Cookie 读写工具：统一设置 HttpOnly、路径与有效期。
 */
public final class CookieUtil {

    private CookieUtil() {
    }

    /** 读取指定名称的 Cookie，不存在返回 null */
    public static String get(HttpServletRequest req, String name) {
        Cookie[] cookies = req.getCookies();
        if (cookies == null) {
            return null;
        }
        for (Cookie c : cookies) {
            if (name.equals(c.getName())) {
                return c.getValue();
            }
        }
        return null;
    }

    /** Cookie 有效路径：应用上下文路径；部署在根路径时取 "/" */
    public static String cookiePath(HttpServletRequest req) {
        String ctx = req.getContextPath();
        return (ctx == null || ctx.isEmpty()) ? "/" : ctx;
    }

    /** 写一个 HttpOnly Cookie（指定有效期与路径） */
    public static void add(HttpServletResponse resp, String name, String value, int maxAgeSeconds, String path) {
        Cookie cookie = new Cookie(name, value);
        cookie.setPath(path);
        cookie.setMaxAge(maxAgeSeconds);
        cookie.setHttpOnly(true);
        resp.addCookie(cookie);
    }

    /** 删除 Cookie：同名、同路径、Max-Age=0 */
    public static void remove(HttpServletResponse resp, String name, String path) {
        Cookie cookie = new Cookie(name, "");
        cookie.setPath(path);
        cookie.setMaxAge(0);
        cookie.setHttpOnly(true);
        resp.addCookie(cookie);
    }
}
