package com.chenmingbiu.shop.servlet;

import com.chenmingbiu.shop.exception.BusinessException;
import com.chenmingbiu.shop.model.User;
import com.chenmingbiu.shop.service.RememberMeService;
import com.chenmingbiu.shop.service.UserService;
import com.chenmingbiu.shop.util.Beans;
import com.chenmingbiu.shop.util.CookieUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * 认证控制器：注册 / 登录 / 注销。
 * <p>
 * 请求转发（forward）到 /WEB-INF/views/auth/*.jsp 展示表单；
 * 处理成功后用重定向（sendRedirect）走 PRG 模式，避免表单重复提交。
 */
@WebServlet(name = "AuthServlet", urlPatterns = "/auth/*")
public class AuthServlet extends HttpServlet {

    private UserService userService;
    private RememberMeService rememberMeService;

    @Override
    public void init() {
        userService = Beans.get(getServletContext(), UserService.class);
        rememberMeService = Beans.get(getServletContext(), RememberMeService.class);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getPathInfo() == null ? "/login" : req.getPathInfo();
        switch (path) {
            case "/login" -> forward(req, resp, "auth/login");
            case "/register" -> forward(req, resp, "auth/register");
            case "/logout" -> logout(req, resp);
            default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getPathInfo() == null ? "" : req.getPathInfo();
        switch (path) {
            case "/login" -> login(req, resp);
            case "/register" -> register(req, resp);
            case "/logout" -> logout(req, resp);
            default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    /** 登录：认证通过后把用户放进 Session，并更换 Session ID 防会话固定攻击 */
    private void login(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String account = req.getParameter("account");
        String password = req.getParameter("password");
        try {
            User user = userService.login(account, password);
            req.getSession(true);
            req.changeSessionId();
            req.getSession().setAttribute("loginUser", user);

            // 勾选“记住我” → 签发令牌写入 Cookie（HttpOnly，14 天）
            if ("1".equals(req.getParameter("remember"))) {
                String token = rememberMeService.issue(user.getId());
                CookieUtil.add(resp, RememberMeService.COOKIE_NAME, token,
                        RememberMeService.VALID_DAYS * 24 * 3600, CookieUtil.cookiePath(req));
            }

            String target = safeRedirect(req.getParameter("redirect"));
            resp.sendRedirect(req.getContextPath() + (target != null ? target : "/"));
        } catch (BusinessException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("account", account == null ? "" : account.trim());
            forward(req, resp, "auth/login");
        }
    }

    /** 注册：成功后重定向到登录页（PRG），提示信息经 Session 一次性传递 */
    private void register(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String username = req.getParameter("username");
        String email = req.getParameter("email");
        String password = req.getParameter("password");
        String confirmPassword = req.getParameter("confirmPassword");
        try {
            if (password != null && !password.equals(confirmPassword)) {
                throw new BusinessException("两次输入的密码不一致");
            }
            userService.register(username, email, password);
            req.getSession().setAttribute("flash", "注册成功，请登录");
            resp.sendRedirect(req.getContextPath() + "/auth/login");
        } catch (BusinessException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("username", username == null ? "" : username.trim());
            req.setAttribute("email", email == null ? "" : email.trim());
            forward(req, resp, "auth/register");
        }
    }

    /** 注销：撤销“记住我”令牌、清除 Cookie，销毁 Session 后回到首页 */
    private void logout(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String cookieValue = CookieUtil.get(req, RememberMeService.COOKIE_NAME);
        if (cookieValue != null) {
            rememberMeService.revoke(cookieValue);
            CookieUtil.remove(resp, RememberMeService.COOKIE_NAME, CookieUtil.cookiePath(req));
        }
        HttpSession session = req.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        resp.sendRedirect(req.getContextPath() + "/");
    }

    private void forward(HttpServletRequest req, HttpServletResponse resp, String view)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/" + view + ".jsp").forward(req, resp);
    }

    /** 只允许站内相对路径，防止开放重定向（如 //evil.com） */
    static String safeRedirect(String target) {
        if (target == null || target.isBlank()) {
            return null;
        }
        if (!target.startsWith("/") || target.startsWith("//") || target.contains("\\")) {
            return null;
        }
        return target;
    }
}
