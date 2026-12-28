# Linux 服务器部署与升级手册

> 本项目前端构建产物、后端 jar 均由 Docker 在服务器上现场构建，服务器上**无需安装** JDK/Maven/Node。
> 数据库首次启动自动建表（官方 SQL + OA 业务 SQL + 演示数据），数据存放在 Docker 数据卷中，升级不丢失。

---

## 一、服务器要求

| 项 | 要求 |
|---|---|
| 系统 | Linux x86_64（Ubuntu / Debian / CentOS 均可） |
| 配置 | 最低 2核4G，推荐 2核8G（构建时编译较吃内存） |
| 网络 | 能访问外网（拉取镜像与依赖；已内置阿里云/npmmirror 国内加速） |
| 端口 | 80（必开）；443（启用 HTTPS 时） |

## 二、安装 Docker（已装可跳过）

```bash
# 国内服务器（阿里云源，一条命令）
curl -fsSL https://get.docker.com | bash -s docker --mirror Aliyun
systemctl enable --now docker
docker compose version   # 确认 compose 插件可用（v2.x）
```

## 三、代码上服务器（两种方式选一）

### 方式 A：Gitee 私有仓库（推荐，之后可 git pull 升级）

> 代码含业务信息，请使用**私有**仓库，不要公开。

1. 本地（Windows）注册 [gitee.com](https://gitee.com) → 新建仓库（如 `oa-system`），勾选**私有**
2. 本地推送（首次）：
```bash
cd D:\work\大数据产品组\办公OA
git remote add origin https://gitee.com/你的账号/oa-system.git
git push -u origin main
```
3. 服务器首次拉取：
```bash
mkdir -p /opt/oa && cd /opt/oa
git clone https://gitee.com/你的账号/oa-system.git app && cd app
# 私有仓库需输入 Gitee 账号密码；免密可配置 deploy key
```

**回答“git pull 从哪里 pull”**：从上面这个 Gitee 远程仓库 pull。本地每次改完代码 `git push`，服务器 `git pull` 拿到最新——pull 的就是**你自己建的私有仓库**，与 GitHub 无关。

### 方式 B：直接上传（不建 git）

```bash
# 本地打包（在 D:\work\大数据产品组\办公OA 目录，排除依赖目录）
# 上传整个项目目录到服务器 /opt/oa 即可，例如用 scp/WinSCP/xftp
scp -r ./* root@服务器IP:/opt/oa/app/
```

## 四、首次部署

```bash
cd /opt/oa/app
cp .env.example .env
vi .env                 # 修改 MySQL/Redis 密码、对外端口（默认80）
docker compose up -d --build
```

构建耗时约 10~20 分钟（首次需下载依赖，已配国内镜像加速）。观察后端启动：

```bash
docker compose logs -f oa-server
# 出现 "Started RuoYiApplication" 即启动完成，Ctrl+C 退出
```

验证（本机或浏览器）：

```bash
curl http://127.0.0.1/                 # PC 管理端
curl http://127.0.0.1/h5/              # 员工 H5
curl http://127.0.0.1/prod-api/mobile/company   # 后端接口
```

浏览器访问 `http://服务器IP/`：
- 管理端 `admin / admin123`
- 员工端 `http://服务器IP/h5/`（employee1 / admin123）

> **上线前必改**：管理端 → 系统管理 → 参数设置 → `oa.company.name` 改为真实公司名；修改 admin 与各员工初始密码。

## 五、升级方案（发布新版本）

日常流程：**本地改完 → 实测通过 → git 提交推送 → 服务器拉取重建**。

```bash
# ---- 本地（Windows）----
git add -A && git commit -m "本次改动说明" && git push

# ---- 服务器 ----
cd /opt/oa/app
git pull
docker compose up -d --build     # 只重建有变化的镜像，通常 3~8 分钟
```

- 数据（MySQL/Redis/上传文件）在 Docker 数据卷中，**升级不丢失**。
- 前端改动约 3 分钟；后端改动约 5~8 分钟；两者都有时一次 `--build` 即可。
- 回滚：`git checkout 上一个commit` + `docker compose up -d --build`。

### 涉及数据库结构变更的升级

初始化 SQL（`docker-entrypoint-initdb.d`）**只在数据卷为空的首次启动执行**。后续版本若新增了 SQL 变更（如新表/新字段），需手动执行：

```bash
# 把变更 SQL 放进服务器项目目录后：
# --default-character-set=utf8mb4 必须带：容器内 LANG=POSIX 时客户端默认 latin1，
# 中文 SQL 会以双重编码写库（首页/菜单全乱码的事故根因之一）
docker exec -i oa-mysql mysql --default-character-set=utf8mb4 -uroot -p"你的root密码" ry-vue < sql/xxx_upgrade.sql
docker compose restart oa-server
```

> 编码防线（三道）：① 三个 init SQL 头部已加 `SET NAMES utf8mb4`；② compose 给 mysql 挂了 `docker/mysql/charset.cnf`（client 默认 utf8mb4）；③ 手动执行任何 SQL 均需带 `--default-character-set=utf8mb4`。

## 六、日常运维命令

```bash
docker compose ps                     # 各容器状态
docker compose logs -f oa-server      # 后端日志（最常用）
docker compose restart oa-server      # 只重启后端（改配置后）
docker compose down                   # 全部停止（数据卷保留）
docker compose up -d                  # 启动

# 数据库备份（建议 crontab 每日一次）
docker exec oa-mysql sh -c 'mysqldump -uroot -p"$MYSQL_ROOT_PASSWORD" ry-vue' > /opt/backup/oa_$(date +%F).sql

# 上传文件备份（员工提交的附件/反馈图片）
docker run --rm -v oa-oa-upload:/data -v /opt/backup:/backup alpine tar czf /backup/upload_$(date +%F).tar.gz /data
```

crontab 示例（每天凌晨2点备库）：

```
0 2 * * * docker exec oa-mysql sh -c 'mysqldump -uroot -p"$MYSQL_ROOT_PASSWORD" ry-vue' > /opt/backup/oa_$(date +\%F).sql
```

## 七、启用 HTTPS（可选，建议）

1. 有域名并备案后申请证书（阿里云可免费申请），得到 `fullchain.pem` + `privkey.pem`
2. 放到服务器 `docker/nginx/certs/` 目录
3. 编辑 `docker/nginx/nginx.conf`，取消文件末尾 HTTPS 段落注释并填入域名
4. 编辑 `docker-compose.yml`，放开 oa-web 的 `443:443` 端口与证书目录挂载
5. `docker compose up -d` 重启 oa-web
6. 启用 HTTPS 后，员工打卡定位在浏览器原生定位和高德定位下精度更佳

## 八、常见问题

| 现象 | 处理 |
| --- | --- |
| `docker compose up` 报端口占用 | 改 `.env` 里 `HTTP_PORT`（如 8080），访问 `http://IP:8080` |
| 构建中 Maven/npm 超时 | 重跑 `docker compose up -d --build`（层缓存会续上） |
| 后端起不来连不上数据库 | 等 mysql 健康检查通过后自动重试；查 `docker compose logs mysql` |
| 忘记 admin 密码 | `docker exec -it oa-mysql mysql -uroot -p ry-vue` 重置 sys_user.password，或删数据卷重新初始化（会清数据） |
| 手机访问空白 | 确认访问的是 `http://IP/h5/`（带 /h5/ 路径）；防火墙放行 80 端口 |
