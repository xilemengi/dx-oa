# OA 人事管理系统（外包员工管理 · 白标可配置）

一套覆盖 **考勤管理、请假审批、每月薪酬明细、文件/通知上传下达、员工诉求反馈** 五大功能的 OA 系统：

- **管理员 PC 端**：`http://<服务器IP>/`（Vue3 + Element Plus）
- **员工手机端 H5**：`http://<服务器IP>/h5/`（Vue3 + Vant4，浏览器/微信内直接使用，免安装）
- **后端**：Spring Boot 4 + JDK 17（RuoYi-Vue 3.9.3 底座 + 自研 `ruoyi-oa` 业务模块）
- **部署**：Docker Compose 一键部署（MySQL8 + Redis7 + 后端 + Nginx），本地 Windows 与 Linux 服务器同一套配置

> 界面主体以“外包公司”为唯一管理方呈现（白标）。公司名称在 **系统管理 → 参数设置 → `oa.company.name`** 中配置，登录页、员工端、页脚自动生效；全程不出现任何甲方公司信息。

---

## ⚠️ 部署现状（临时环境，须尽快迁移）

**当前线上跑在客户的服务器上（临时借用），随时可能被收回，需尽快申请自有服务器迁移。**

| 项 | 现状 |
| --- | --- |
| 当前入口 | `http://219.145.133.19:8090/`（管理端 `/`，员工端 `/h5/`） |
| 环境性质 | **客户的服务器（219.145.133.19，CentOS 7，Docker 部署于 `/opt/dx-oa`）——仅临时使用，不是本公司资产** |
| 为何是 8090 | 该云平台对未备案 IP 静默拦截 80/443（实测高位端口均可达），只能用 8090 这类非标端口 |
| 数据归属 | MySQL/Redis/上传文件在 docker named volumes，`/opt/dx-oa/.env` 存随机生成的库密码 |

**待办（按优先级）：**

1. **申请自有云服务器**（尽快）：建议 Linux + 2核4G + 40G 盘起，装 Docker 即可复用本项目 compose 一键部署；
2. **同步申请域名**（个人域名即可，无需公司主体）：不想让员工记 IP:端口 就需要域名；注意国内服务器绑域名走 80/443 需 ICP 备案（约 1-3 周），不备案则继续用 `IP:端口` 或境外/免备案节点；
3. **迁移步骤**（新服务器就绪后）：旧机 `mysqldump` 导出（带 `--default-character-set=utf8mb4`）→ 新机 clone 本仓库 + `cp .env.example .env` 改密 → `docker compose up -d --build` → 手动导入业务数据（切勿只靠 init SQL，含生产数据须手工导）→ 改 DNS/发新地址给员工；
4. **迁移后**：更新高德 Key 的域名白名单（lbs.amap.com）、通知员工新入口、下线客户服务器上的部署与数据；
5. **上线前必做**：管理端修改 admin 初始密码、把 `oa.company.name` 改成真实公司名、在"员工管理"创建真实员工账号（当前库里只有 employee1/employee2 演示号）。

---

## 一、开源调研结论（为什么这么做）

| 调研对象 | 结论 |
| --- | --- |
| YunaiV/ruoyi-vue-pro（41k★，MIT） | 带 Flowable 工作流/多租户/商城/CRM，大而全但裁剪维护成本高 |
| yangzongzhuan/RuoYi-Vue3（6.8k★，MIT）+ RuoYi-Vue（后端） | 国内最普及的管理底座：自带用户/部门/角色权限、文件上传、Excel 导入导出、操作日志、登录认证，**作为本项目底座** |
| dromara/RuoYi-Vue-Plus、dromara/skyeye | 架构较重或生态较小 |
| lock-git/oasys（老牌 OA） | 仓库已失效（404） |
| 各类中小型 OA 项目 | 均无人事薪酬模块或质量参差 |

**结论**：没有现成开源项目完整覆盖本项目 5 项功能，因此采用“成熟底座 + 自研业务模块”：
- 底座（不重复造轮子）：RuoYi-Vue 3.9.3（SpringBoot4/JDK17，MIT）+ RuoYi-Vue3
- 自研：`backend/ruoyi-oa` 业务模块（员工档案/考勤/请假/薪酬/文件通知/反馈）+ 员工手机端 H5

## 二、功能与权限

| 功能 | PC 管理端 | 员工 H5 |
| --- | --- | --- |
| 考勤 | 打卡记录查询/补卡改卡/导出、考勤规则设置（上下班时间/迟到容忍） | 每日打卡（可选记录定位）、月历视图、月度统计 |
| 请假 | 列表/详情/通过/驳回/删除 | 发起申请（附件）、我的申请、撤回；有审批权限的员工可在线审批 |
| 薪酬 | 录入（按工号）、Excel 模板下载/导入、按月或按选中发布/撤回、导出、合计行 | 仅本人已发布月份的工资条与明细 |
| 文件通知 | 发布（正文+附件）、可见范围（全员/指定部门）、撤回、已读名单、下载计数 | 通知列表/详情、附件下载、自动记录已读、未读角标 |
| 反馈 | 列表/图片预览/回复/关闭 | 提交（分类+图片）、我的反馈与回复 |

角色：`超级管理员 admin`（全部功能）、`审批员 approver`（请假菜单+审批权限）、`外包员工`（仅 H5）。

## 三、目录结构

```
办公OA/
├── backend/                # 后端（RuoYi-Vue 克隆 + 自研 ruoyi-oa 模块）
│   └── ruoyi-oa/           # ★ 自研业务：domain/mapper/service/controller + MobileController
├── admin-web/              # PC 管理端（RuoYi-Vue3 克隆 + src/views/oa 7 个页面）
├── mobile-h5/              # ★ 员工手机端（Vue3 + Vant4）
├── sql/oa_business.sql     # ★ 业务建表/菜单/字典/参数/种子数据（独立于官方 SQL，便于升级）
├── docker/                 # backend.Dockerfile / web.Dockerfile / nginx.conf
├── docker-compose.yml      # MySQL + Redis + 后端 + Nginx 一键部署
└── README.md
```

## 四、本地开发（Windows）

### 4.1 依赖准备（本机已安装）
- JDK 17（Temurin，`C:\Program Files\Eclipse Adoptium\jdk-17.0.21.10002-hotspot`）
- Maven 3.9.9（`C:\tools\apache-maven-3.9.9`）
- Node.js 26 / npm 11
- Docker Desktop（首次使用需手动启动一次并接受协议）

### 4.2 快速启动（推荐，全栈容器化）
```bash
# 在项目根目录（办公OA/）执行
docker compose up -d --build
```
首次启动会自动初始化数据库（官方表 + OA 业务表 + 演示数据），完成后访问：
- 管理端：`http://localhost/`（admin / admin123）
- 员工端：`http://localhost/h5/`（employee1 / admin123，employee2 / admin123）

仅启动依赖、后端本地跑（便于改代码热调试）：
```bash
docker compose up -d mysql redis
# MySQL 已自动建库建表；然后：
cd backend && mvn spring-boot:run -pl ruoyi-admin   # 或 IDEA 直接运行 RuoYiApplication
cd admin-web && npm run dev                          # 管理端 http://localhost:80（vite 端口见其配置）
cd mobile-h5 && npm run dev                          # 员工端 http://localhost:5174
```
> 本地跑后端时 MySQL 地址默认 `localhost:3306/ry-vue`（root / Oa@2026!，可用 application-druid.yml 调整）。

### 4.3 默认演示数据
- 部门：××人力资源服务有限公司（根）→ 项目交付中心（交付一/二/三组…）、职能支持中心
- 员工：employee1 王小明（HW1001，交付一组）、employee2 李小红（HW1002，交付二组），初始密码均 `admin123`
- 薪酬：2026-11/2026-12 已发布工资条（员工端可直接查看）
- 通知：2 条已发布；反馈：1 条待处理

## 五、Linux 服务器部署

```bash
# 1. 安装 docker 与 compose 插件（略）
# 2. 上传整个项目目录到服务器，进入根目录：
cp .env.example .env        # 按需修改 MySQL/Redis 密码与对外端口
docker compose up -d --build
docker compose logs -f oa-server   # 观察后端启动完成
```
- 端口 80 对外提供管理端与 `/h5/` 员工端（若云平台拦截 80/443，改 `.env` 里 `HTTP_PORT=8090` 等非标端口后 `docker compose up -d oa-web` 即可），数据落在 named volumes（`oa-mysql-data` 等），升级仅需 `git pull && docker compose up -d --build`，数据不丢。
- **HTTPS**：`docker/nginx/nginx.conf` 内已预留 443 配置模板，把证书放到 `docker/nginx/certs/`、放开 compose 注释即可。员工端“定位打卡”依赖 HTTPS（浏览器安全策略），HTTP 内网使用时自动跳过定位、不影响打卡。
- 数据库备份：`docker exec oa-mysql sh -c 'mysqldump -uroot -p"$MYSQL_ROOT_PASSWORD" ry-vue' > backup.sql`

## 六、品牌（白标）配置

| 位置 | 修改方式 |
| --- | --- |
| 公司名称（登录页/员工端/页脚） | 管理端 → 系统管理 → 参数设置 → `oa.company.name` |
| 系统标题/浏览器标签 | `admin-web/.env.production` → `VITE_APP_TITLE`；`mobile-h5/index.html` |
| 页脚版权 | `admin-web/src/settings.js` → `footerContent` |
| Logo | 替换 `admin-web/public/logo/logo.ico` 与 `src/assets/logo/logo.png`；H5 登录页 Logo 在 `mobile-h5/src/views/Login.vue` |

## 七、员工使用入口

给员工下发：`http://<服务器IP或域名>/h5/`（可生成二维码贴在工地/办公室）。账号由管理端“员工管理”创建（初始密码 123456，员工可在“我的”中修改）。

## 八、常见问题

- **登录验证码**：为方便手机端使用，初始化脚本已关闭验证码（`sys.account.captchaEnabled=false`）。如需开启：管理端 → 参数设置中改回 `true` 即可，H5 登录页自动显示验证码。
- **打卡定位说明（三层自动降级，全部支持 HTTP）**：
  1. **高德 JS 定位（推荐）**：编辑 `mobile-h5/src/utils/location.js`，把免费申请的高德 Key 填入 `AMAP_KEY`（申请步骤见该文件头部注释，约5分钟），HTTP 下可用 WiFi/IP 混合定位，精度可达街道级，地址显示为“xx省xx市xx区xx路”；
  2. **浏览器原生定位**：未填 Key 时使用，仅 HTTPS 或 localhost 环境生效，记录经纬度；
  3. **IP 归属地兜底**：前两者都拿不到时后端自动按 IP 解析，公网部署显示省市，内网显示“内网IP”。
- **忘记 admin 密码**：`docker exec -it oa-mysql mysql -uroot -p ry-vue`，把 `sys_user.password` 重置为 demo 用户同款 bcrypt 串，或重新初始化数据卷。
- **升级官方框架**：`backend/`、`admin-web/` 均为官方仓库快照，自研代码隔离在 `ruoyi-oa` 模块、`admin-web/src/views/oa|api/oa`、`sql/oa_business.sql`，合并官方新版本冲突面小。
