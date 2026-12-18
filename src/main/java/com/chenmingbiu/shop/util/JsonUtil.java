package com.chenmingbiu.shop.util;

import java.util.List;

/**
 * 极简 JSON 序列化工具：把报表数据拼成 JS 数组字面量嵌入 JSP（不引入额外依赖）。
 */
public final class JsonUtil {

    private JsonUtil() {
    }

    /** 字符串列表 → JSON 数组字面量 */
    public static String stringArray(List<String> items) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(quote(items.get(i)));
        }
        return sb.append(']').toString();
    }

    /** 数字列表 → JSON 数组字面量 */
    public static String numberArray(List<? extends Number> items) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(items.get(i) == null ? "0" : items.get(i).toString());
        }
        return sb.append(']').toString();
    }

    /** 字符串 → JSON 字符串字面量（转义引号、反斜杠与控制字符） */
    private static String quote(String s) {
        if (s == null) {
            return "\"\"";
        }
        StringBuilder sb = new StringBuilder("\"");
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        return sb.append('"').toString();
    }
}
