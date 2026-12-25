# 构建阶段：同时构建 PC 管理端（/）与员工手机端（/h5/）
FROM node:20-alpine AS build
WORKDIR /build

COPY admin-web/package.json admin-web/
RUN cd admin-web && npm install --registry=https://registry.npmmirror.com
COPY admin-web/ admin-web/
RUN cd admin-web && npm run build:prod

COPY mobile-h5/package.json mobile-h5/
RUN cd mobile-h5 && npm install --registry=https://registry.npmmirror.com
COPY mobile-h5/ mobile-h5/
RUN cd mobile-h5 && npm run build

# 运行阶段
FROM nginx:1.27-alpine
ENV TZ=Asia/Shanghai
COPY docker/nginx/nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /build/admin-web/dist /usr/share/nginx/html
COPY --from=build /build/mobile-h5/dist /usr/share/nginx/html/h5
EXPOSE 80
