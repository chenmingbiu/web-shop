package com.chenmingbiu.shop.service;

import com.chenmingbiu.shop.dao.UserDao;
import com.chenmingbiu.shop.exception.BusinessException;
import com.chenmingbiu.shop.model.User;
import com.chenmingbiu.shop.util.PasswordUtil;
import org.springframework.stereotype.Service;

import java.util.regex.Pattern;

/**
 * 用户业务：注册校验 + 登录认证。密码只以 BCrypt 哈希落库。
 */
@Service
public class UserService {

    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[A-Za-z0-9_]{3,20}$");
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private final UserDao userDao;

    public UserService(UserDao userDao) {
        this.userDao = userDao;
    }

    /**
     * 顾客注册。校验格式与唯一性后写入数据库。
     */
    public User register(String username, String email, String password) {
        String uname = username == null ? "" : username.trim();
        String mail = email == null ? "" : email.trim();
        validateRegistration(uname, mail, password);

        if (userDao.existsByUsername(uname)) {
            throw new BusinessException("用户名已被占用，请换一个");
        }
        if (userDao.existsByEmail(mail)) {
            throw new BusinessException("该邮箱已被注册");
        }

        User user = new User();
        user.setUsername(uname);
        user.setEmail(mail);
        user.setPasswordHash(PasswordUtil.hash(password));
        user.setRole("customer");
        user.setActive(true);
        userDao.insert(user);
        return user;
    }

    /**
     * 登录认证：账号可以是用户名或邮箱；失败统一提示“账号或密码错误”，不泄露账号是否存在。
     */
    public User login(String account, String password) {
        if (account == null || account.isBlank() || password == null || password.isEmpty()) {
            throw new BusinessException("请输入账号和密码");
        }
        User user = userDao.findByUsernameOrEmail(account.trim())
                .orElseThrow(() -> new BusinessException("账号或密码错误"));
        if (!user.isActive()) {
            throw new BusinessException("该账号已被停用，请联系管理员");
        }
        if (!PasswordUtil.matches(password, user.getPasswordHash())) {
            throw new BusinessException("账号或密码错误");
        }
        return user;
    }

    /** 注册字段格式校验（用户名、邮箱、密码规则） */
    private void validateRegistration(String username, String email, String password) {
        if (username.isEmpty()) {
            throw new BusinessException("请输入用户名");
        }
        if (!USERNAME_PATTERN.matcher(username).matches()) {
            throw new BusinessException("用户名须为 3–20 位字母、数字或下划线");
        }
        if (email.isEmpty()) {
            throw new BusinessException("请输入邮箱");
        }
        if (email.length() > 120 || !EMAIL_PATTERN.matcher(email).matches()) {
            throw new BusinessException("邮箱格式不正确");
        }
        if (password == null || password.isEmpty()) {
            throw new BusinessException("请输入密码");
        }
        if (password.length() < 6 || password.length() > 32) {
            throw new BusinessException("密码长度须为 6–32 位");
        }
        if (!password.matches(".*[A-Za-z].*") || !password.matches(".*[0-9].*")) {
            throw new BusinessException("密码须同时包含字母和数字");
        }
    }
}
