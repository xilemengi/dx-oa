# 从源码构建后端（含 ruoyi-oa 业务模块），运行阶段仅使用 JRE
FROM maven:3.9-eclipse-temurin-17 AS build
# 国内服务器构建加速：阿里云 Maven 镜像
COPY docker/maven-settings.xml /root/.m2/settings.xml
WORKDIR /build
# 先拷贝 pom 以利用 Docker 层缓存
COPY backend/pom.xml ./
COPY backend/ruoyi-common/pom.xml ruoyi-common/pom.xml
COPY backend/ruoyi-framework/pom.xml ruoyi-framework/pom.xml
COPY backend/ruoyi-system/pom.xml ruoyi-system/pom.xml
COPY backend/ruoyi-quartz/pom.xml ruoyi-quartz/pom.xml
COPY backend/ruoyi-generator/pom.xml ruoyi-generator/pom.xml
COPY backend/ruoyi-oa/pom.xml ruoyi-oa/pom.xml
COPY backend/ruoyi-admin/pom.xml ruoyi-admin/pom.xml
RUN mvn -B -q -DskipTests dependency:go-offline || true
# 拷贝全部源码并打包
COPY backend/ ./
RUN mvn -B -q -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /app
ENV TZ=Asia/Shanghai \
    JAVA_OPTS="-Xms512m -Xmx1024m -Dserver.port=8080 -Dspring.profiles.active=docker"
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone
# 上传文件持久化目录
RUN mkdir -p /home/ruoyi/uploadPath
COPY --from=build /build/ruoyi-admin/target/ruoyi-admin.jar app.jar
EXPOSE 8080
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
