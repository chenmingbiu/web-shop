package com.chenmingbiu.shop.listener;

import com.chenmingbiu.shop.config.AppConfig;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * 监听器：应用启动时创建 Spring 容器（顺带初始化 HikariCP 连接池），
 * 关闭时销毁容器释放连接池。容器存到 ServletContext 属性中，供 Servlet / Filter 取 Bean。
 */
public class AppContextListener implements ServletContextListener {

    /** ServletContext 属性名：存放 Spring 应用上下文 */
    public static final String SPRING_CONTEXT = "springContext";

    private static final Logger log = LoggerFactory.getLogger(AppContextListener.class);

    /** 应用启动：创建 Spring 容器、初始化 HikariCP 连接池并自检数据库连接 */
    @Override
    public void contextInitialized(ServletContextEvent sce) {
        log.info("正在启动 Spring 容器并初始化 HikariCP 连接池 ...");
        AnnotationConfigApplicationContext ctx = new AnnotationConfigApplicationContext(AppConfig.class);

        ServletContext servletContext = sce.getServletContext();
        servletContext.setAttribute(SPRING_CONTEXT, ctx);

        // 启动自检：取一次连接，确认数据库可达并打印版本
        DataSource dataSource = ctx.getBean(DataSource.class);
        try (Connection conn = dataSource.getConnection()) {
            log.info("数据库连接正常：MySQL {}", conn.getMetaData().getDatabaseProductVersion());
        } catch (SQLException e) {
            log.error("数据库连接失败，请检查 DB_* 环境变量与网络", e);
            throw new IllegalStateException("数据库连接失败", e);
        }
        log.info("Spring 容器启动完成，共注册 {} 个 Bean", ctx.getBeanDefinitionCount());
    }

    /** 应用关闭：销毁 Spring 容器，释放连接池 */
    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        Object attr = sce.getServletContext().getAttribute(SPRING_CONTEXT);
        if (attr instanceof AnnotationConfigApplicationContext ctx) {
            ctx.close();
            log.info("Spring 容器已关闭，HikariCP 连接池已释放");
        }
        sce.getServletContext().removeAttribute(SPRING_CONTEXT);
    }
}
