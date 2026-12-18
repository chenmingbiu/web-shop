package com.chenmingbiu.shop.service;

import com.chenmingbiu.shop.dao.RememberTokenDao;
import com.chenmingbiu.shop.dao.UserDao;
import com.chenmingbiu.shop.model.RememberToken;
import com.chenmingbiu.shop.model.User;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Date;
import java.util.HexFormat;
import java.util.Optional;

/**
 * “记住我”业务：
 * <ul>
 *   <li>签发：生成随机 selector + token，Cookie 存 “selector:token”，库中只存 token 的 SHA-256 摘要</li>
 *   <li>校验：按 selector 查库 → 检查过期 → 常量时间比对摘要 → 返回用户</li>
 *   <li>撤销：注销时删除对应令牌</li>
 * </ul>
 */
@Service
public class RememberMeService {

    public static final String COOKIE_NAME = "WS_REMEMBER";
    public static final int VALID_DAYS = 14;

    private static final SecureRandom RANDOM = new SecureRandom();

    private final RememberTokenDao tokenDao;
    private final UserDao userDao;

    public RememberMeService(RememberTokenDao tokenDao, UserDao userDao) {
        this.tokenDao = tokenDao;
        this.userDao = userDao;
    }

    /** 签发令牌，返回应写入 Cookie 的明文值 selector:token */
    public String issue(long userId) {
        String selector = randomHex(16);
        String token = randomHex(32);

        RememberToken rt = new RememberToken();
        rt.setUserId(userId);
        rt.setSelector(selector);
        rt.setTokenHash(sha256Hex(token));
        rt.setExpiresAt(new Date(System.currentTimeMillis() + VALID_DAYS * 24L * 3600 * 1000));
        tokenDao.insert(rt);

        return selector + ":" + token;
    }

    /** 校验 Cookie 值，成功返回用户，失败返回 null */
    public User verify(String cookieValue) {
        if (cookieValue == null) {
            return null;
        }
        int sep = cookieValue.indexOf(':');
        if (sep <= 0 || sep == cookieValue.length() - 1) {
            return null;
        }
        String selector = cookieValue.substring(0, sep);
        String token = cookieValue.substring(sep + 1);

        Optional<RememberToken> opt = tokenDao.findBySelector(selector);
        if (opt.isEmpty()) {
            return null;
        }
        RememberToken rt = opt.get();
        if (rt.getExpiresAt().before(new Date())) {
            tokenDao.deleteBySelector(selector);  // 过期令牌顺手清理
            return null;
        }
        byte[] expected = sha256Hex(token).getBytes(StandardCharsets.UTF_8);
        byte[] actual = rt.getTokenHash().getBytes(StandardCharsets.UTF_8);
        if (!MessageDigest.isEqual(expected, actual)) {
            return null;
        }
        return userDao.findById(rt.getUserId()).filter(User::isActive).orElse(null);
    }

    /** 注销时撤销令牌 */
    public void revoke(String cookieValue) {
        if (cookieValue == null) {
            return;
        }
        int sep = cookieValue.indexOf(':');
        if (sep > 0) {
            tokenDao.deleteBySelector(cookieValue.substring(0, sep));
        }
    }

    /** 生成指定字节数的安全随机十六进制串 */
    private static String randomHex(int bytes) {
        byte[] buf = new byte[bytes];
        RANDOM.nextBytes(buf);
        return HexFormat.of().formatHex(buf);
    }

    /** 计算字符串的 SHA-256 十六进制摘要 */
    private static String sha256Hex(String text) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(md.digest(text.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("JVM 不支持 SHA-256", e);
        }
    }
}
