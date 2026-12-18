package com.chenmingbiu.shop.util;

/**
 * 请求参数解析小工具：空值 / 非法数字统一兜底，避免 Servlet 里满屏 try-catch。
 */
public final class ParamUtil {

    private ParamUtil() {
    }

    public static String trim(String value) {
        return value == null ? "" : value.trim();
    }

    public static Long toLongOrNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Long.parseLong(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static int toIntOr(String value, int defaultValue) {
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
}
