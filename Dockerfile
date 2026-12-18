# ============================================================
# web-shop 应用镜像：Tomcat 11 + JDK 17
# 构建前先执行 mvn package 生成 target/web-shop.war
# 以 ROOT 上下文部署：http://<主机>/ 直接访问
# ============================================================
FROM tomcat:11.0.30-jdk17-temurin

ENV TZ=Asia/Shanghai \
    CATALINA_OPTS="-Duser.timezone=Asia/Shanghai -Dfile.encoding=UTF-8"

# 清掉官方镜像自带的示例应用
RUN rm -rf /usr/local/tomcat/webapps/*

# 应用 WAR（ROOT 上下文）
COPY target/web-shop.war /usr/local/tomcat/webapps/ROOT.war

EXPOSE 8080
