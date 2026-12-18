package com.chenmingbiu.shop.util;

/**
 * 请求参数解析小工具：空值 / 非法数字统一兜底，避免 Servlet 里满屏 try-catch。
 */
public final class ParamUtil {

    private ParamUtil() {
    }

    /** null 安全地去除首尾空白 */
    public static String trim(String value) {
        return value == null ? "" : value.trim();
    }

    /** 解析为 Long，空白或非法格式返回 null */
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

    /** 解析为 int，空白或非法格式返回默认值 */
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
