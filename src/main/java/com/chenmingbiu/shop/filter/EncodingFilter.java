package com.chenmingbiu.shop.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;

import java.io.IOException;

/**
 * 编码过滤器（/* 最先执行）：统一请求与响应编码为 UTF-8，避免 POST 中文参数乱码。
 */
public class EncodingFilter implements Filter {

    private static final String ENCODING = "UTF-8";

    /** 无初始化参数 */
    @Override
    public void init(FilterConfig filterConfig) {
    }

    /** 设置请求/响应编码为 UTF-8 后放行 */
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        request.setCharacterEncoding(ENCODING);
        response.setCharacterEncoding(ENCODING);
        chain.doFilter(request, response);
    }

    /** 无资源需释放 */
    @Override
    public void destroy() {
    }
}
