package com.chenmingbiu.shop.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

import javax.sql.DataSource;

/**
 * Spring 根配置（轻量集成，不引入 Spring Boot / Spring MVC）：
 * 组件扫描 + 注解依赖注入 + AspectJ 自动代理 + HikariCP 数据源。
 * <p>
 * 由 {@code AppContextListener} 在应用启动时创建容器。
 */
@Configuration
@ComponentScan(basePackages = "com.chenmingbiu.shop")
@EnableAspectJAutoProxy(proxyTargetClass = true)
public class AppConfig {

    /**
     * HikariCP 连接池。连接参数全部来自环境变量（部署时由 docker compose 的 env_file 注入），
     * 口令不写进代码与仓库。
     */
    @Bean(destroyMethod = "close")
    public DataSource dataSource() {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(jdbcUrl());
        config.setUsername(env("DB_USER", "webshop"));
        config.setPassword(requiredEnv("DB_PASSWORD"));
        config.setDriverClassName("com.mysql.cj.jdbc.Driver");
        config.setPoolName("WebShopHikariPool");
        config.setMaximumPoolSize(10);
        config.setMinimumIdle(2);
        config.setConnectionTimeout(10_000);
        config.setIdleTimeout(600_000);
        config.setMaxLifetime(1_800_000);
        return new HikariDataSource(config);
    }

    /** 从环境变量拼出 JDBC URL（默认 127.0.0.1:3306/web_shop） */
    private static String jdbcUrl() {
        String host = env("DB_HOST", "127.0.0.1");
        String port = env("DB_PORT", "3306");
        String name = env("DB_NAME", "web_shop");
        return "jdbc:mysql://" + host + ":" + port + "/" + name
                + "?useUnicode=true&characterEncoding=UTF-8"
                + "&connectionTimeZone=Asia/Shanghai"
                + "&useSSL=false&allowPublicKeyRetrieval=true";
    }

    /** 读环境变量，未设置或空白时取默认值 */
    private static String env(String key, String defaultValue) {
        String value = System.getenv(key);
        return (value == null || value.isBlank()) ? defaultValue : value.trim();
    }

    /** 读必填环境变量，缺失时直接报错提示配置方式 */
    private static String requiredEnv(String key) {
        String value = System.getenv(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("缺少环境变量 " + key + "，请参考 .env.example 配置数据库连接");
        }
        return value;
    }
}
