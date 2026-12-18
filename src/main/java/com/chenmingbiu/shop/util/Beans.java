package com.chenmingbiu.shop.util;

import com.chenmingbiu.shop.listener.AppContextListener;
import jakarta.servlet.ServletContext;
import org.springframework.context.ApplicationContext;

/**
 * 从 ServletContext 中取出 Spring 容器里的 Bean。
 * Servlet / Filter 由容器实例化，无法直接依赖注入，因此在 init()/首次使用时用本工具取 Bean。
 */
public final class Beans {

    private Beans() {
    }

    /** 从 ServletContext 取出 Spring 容器中的指定类型 Bean */
    public static <T> T get(ServletContext servletContext, Class<T> type) {
        Object attr = servletContext.getAttribute(AppContextListener.SPRING_CONTEXT);
        if (attr instanceof ApplicationContext ctx) {
            return ctx.getBean(type);
        }
        throw new IllegalStateException("Spring 容器尚未初始化（AppContextListener 未生效？）");
    }
}
