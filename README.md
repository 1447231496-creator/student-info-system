# 学生信息管理系统

**Spring Boot + MyBatis + MySQL + Vue 2.7 + Element UI 的学生信息管理全栈练习项目**

`Java 17` · `Spring Boot 3.5.16` · `MyBatis 3.0.5` · `MySQL 8` · `Vue 2.7.16` · `Element UI 2.15.14` · `Vite 7`

一个可以从本机启动、带真实数据库的学生信息管理系统：登录与角色权限、学生档案分页检索、新增/编辑/删除、前后端双重表单校验、统一 JSON 返回和错误处理。

项目重点是**把一条完整链路做扎实**：数据库设计 → REST API → 前端联调 → 接口验证 → 复盘，而不是堆叠微服务或高并发组件。

---

## 界面截图

| 登录页 | 学生管理（管理员） |
| --- | --- |
| ![登录页](docs/screenshots/login.png) | ![学生管理（管理员）](docs/screenshots/students-admin.png) |
| 编辑学生表单 | 学生详情 |
| ![编辑学生表单](docs/screenshots/student-form.png) | ![学生详情](docs/screenshots/student-detail.png) |

只读账号视图：

![只读账号](docs/screenshots/students-viewer.png)

---

## 功能

- [x] 用户名/密码登录与会话保持（`HttpSession` + `HttpOnly` Cookie）
- [x] 两种角色：`ADMIN` 可增删改查；`USER` 只读
- [x] 后端强制权限校验，前端隐藏按钮只是交互优化
- [x] 学生档案分页列表：页码、每页数量（最多 50）、总数
- [x] 按学号/姓名模糊搜索，按专业、状态筛选
- [x] 新增、编辑、删除学生
- [x] 前端（Element UI）与后端（Bean Validation）双重校验
- [x] 统一 JSON 响应结构与全局异常处理
- [x] 学号唯一约束、数据库检查约束和重复学号提示
- [x] 密码使用 BCrypt 哈希存储，不保存明文
- [x] 明确的 CORS 配置与浏览器跨域预检支持
- [x] Postman 集合（30 个请求）和 Newman 可重复执行
- [x] Spring Boot MockMvc 集成测试（7 个测试）
- [x] README、初始化 SQL、截图与验证记录

### 演示账号

| 账号 | 密码 | 角色 | 权限 |
| --- | --- | --- | --- |
| `admin` | `Admin@123` | `ADMIN` | 查看、搜索、新增、编辑、删除 |
| `viewer` | `Viewer@123` | `USER` | 只读查看与搜索 |

> 以上仅为本地演示账号。公开部署或接入真实数据前请先替换密码与账号。
> 密码哈希在 `database/init.sql` 中，使用 BCrypt 生成。

---

## 技术栈

| 层 | 选型 |
| --- | --- |
| 后端语言/框架 | Java 17，Spring Boot 3.5.16，Spring MVC |
| 数据访问 | MyBatis 3.0.5（XML Mapper），MySQL Connector/J |
| 数据库 | MySQL 8.x，InnoDB，utf8mb4 |
| 鉴权 | `HttpSession` + 拦截器；`spring-security-crypto` 只用于 BCrypt |
| 参数校验 | Jakarta Bean Validation |
| 测试 | JUnit 5、Spring Boot Test、MockMvc、H2（MySQL 兼容模式） |
| 前端 | Vue 2.7.16、Element UI 2.15.14、Vue Router 3、Axios |
| 前端构建 | Vite 7 |
| 接口验证 | Postman 集合、Newman |
| 浏览器联调 | Edge + Playwright（Headless）手工脚本验证 |

---

## 架构与请求链路

```text
Vue + Element UI（http://localhost:5173）
        │  Axios，withCredentials: true，JSON
        ▼
Spring Boot REST API（http://localhost:8080/api）
        ├─ CORS：只允许配置的前端来源
        ├─ AuthInterceptor：校验 Session → 校验 @RequireRole
        ├─ Controller：接参、参数校验、返回统一结构
        ├─ Service：业务规则、事务、重复学号检查
        └─ MyBatis Mapper（XML）→ MySQL 8
```

一次请求经过的主要分层：

```text
Controller  →  Service  →  Mapper  →  MySQL
     ↑             ↓          ↓
  参数校验      事务/业务   #{} 参数绑定
```

### 登录/权限流程

1. `POST /api/auth/login` 校验用户名、启用状态和 BCrypt 密码。
2. 登录成功后使旧 Session 失效并创建新 Session，降低 Session Fixation 风险。
3. 浏览器保存 `STUDENT_SESSION` Cookie（`HttpOnly`、`SameSite=Lax`）。
4. 后续 `/api/**` 请求由 `AuthInterceptor` 检查会话。
5. `@RequireRole("ADMIN")` 仅标注在新增、更新、删除接口上；只读账号调用会得到 `403`。
6. 前端根据角色隐藏“新增/编辑/删除”入口，但真正的权限边界在后端。

---

## 数据库设计

初始化脚本：[`database/init.sql`](database/init.sql)

| 表 | 用途 | 关键字段/约束 |
| --- | --- | --- |
| `sys_user` | 登录账号 | `username` 唯一；`role` 限制为 `ADMIN`/`USER`；`enabled` 控制启用；`password_hash` 存 BCrypt 哈希 |
| `student` | 学生业务数据 | `student_no` 唯一；`gender` 限制为男/女；`status` 限制为在读/休学/毕业；`major + status` 联合索引；`status` 单列索引 |

设计说明：

- **为什么不把用户和学生做外键**：登录账号是系统使用者，学生是业务数据，二者不是父子关系；学生由管理员维护。如果后续需要“记录谁创建了学生”，可以再加 `created_by` 外键。
- **为什么学号用唯一索引**：学号是业务上的唯一标识；服务层先查重给出友好提示，数据库唯一索引作为最终防线。
- **索引**：`idx_student_major_status (major, status)` 服务“专业 + 状态”筛选；`idx_student_status (status)` 服务仅按状态筛选；列表默认按 `id DESC` 排序，使用主键。`keyword` 使用前后通配的 `LIKE '%...%'`，普通 B-Tree 索引无法加速；小数据量下足够，数据量上来后需要全文索引或独立搜索服务。
- **时间字段**：`created_at`、`updated_at` 由数据库默认值初始化；更新时在 Mapper 中显式设置 `updated_at = NOW()`。
- **字符集**：统一 `utf8mb4`，避免中文姓名、专业出现乱码。

---

## 接口概览

| 方法 | 路径 | 权限 | 说明 |
| --- | --- | --- | --- |
| `POST` | `/api/auth/login` | 公开 | 登录并建立会话 |
| `POST` | `/api/auth/logout` | 已登录 | 退出登录，使会话失效 |
| `GET` | `/api/auth/me` | 已登录 | 获取当前登录用户 |
| `GET` | `/api/students` | 已登录 | 分页查询，支持 `page`、`size`、`keyword`、`major`、`status` |
| `GET` | `/api/students/{id}` | 已登录 | 按 ID 查询学生 |
| `POST` | `/api/students` | `ADMIN` | 新增学生 |
| `PUT` | `/api/students/{id}` | `ADMIN` | 更新学生 |
| `DELETE` | `/api/students/{id}` | `ADMIN` | 删除学生 |

统一响应结构：

```json
{
  "code": 0,
  "message": "ok",
  "data": {}
}
```

- 成功时 `code = 0`。
- 失败时 `code` 与 HTTP 状态码一致，例如 `400`、`401`、`403`、`404`、`409`、`500`。
- 参数校验失败时，`data` 是字段到错误信息的映射。

详细接口说明：[`docs/API.md`](docs/API.md)  
可执行集合：[`postman/student-info.postman_collection.json`](postman/student-info.postman_collection.json)

---

## 本地运行

### 环境要求

- JDK 17
- MySQL 8.0 或更高版本
- Node.js 20.19 或更高版本（Vite 7 的要求）
- Git
- Maven 3.9.x 不是必需的：后端带 Maven Wrapper（`mvnw` / `mvnw.cmd`）

### 1. 初始化数据库

在项目根目录执行（会重建两张表并写入 30 条演示学生数据）：

```bash
mysql --default-character-set=utf8mb4 -u root -p < database/init.sql
```

PowerShell 不支持 `<` 输入重定向时，可以用 MySQL 客户端的 `source`：

```powershell
mysql --default-character-set=utf8mb4 -u root -p -e "source database/init.sql"
```

> 初始化脚本包含 `DROP TABLE`，会清空已有表；不要对重要数据库执行。

创建最小权限应用账号（推荐；也可以暂时直接用 `root`，把下面的环境变量换成 root 的账号密码）：

```sql
CREATE USER 'student_app'@'localhost' IDENTIFIED BY 'change-me';
CREATE USER 'student_app'@'127.0.0.1' IDENTIFIED BY 'change-me';
GRANT SELECT, INSERT, UPDATE, DELETE ON student_info.* TO 'student_app'@'localhost';
GRANT SELECT, INSERT, UPDATE, DELETE ON student_info.* TO 'student_app'@'127.0.0.1';
FLUSH PRIVILEGES;
```

应用账号只需要这四项 DML 权限，不会获得删库/改表结构权限。

### 2. 启动后端

```powershell
cd backend
$env:DB_USERNAME = "student_app"
$env:DB_PASSWORD = "change-me"
.\mvnw.cmd spring-boot:run
```

macOS / Linux：

```bash
cd backend
export DB_USERNAME=student_app
export DB_PASSWORD=change-me
./mvnw spring-boot:run
```

默认连接：`jdbc:mysql://127.0.0.1:3306/student_info`，端口 `8080`。

可配置的环境变量：

| 变量 | 默认值 | 说明 |
| --- | --- | --- |
| `DB_URL` | `jdbc:mysql://127.0.0.1:3306/student_info?...` | JDBC 地址 |
| `DB_USERNAME` | `student_app` | 数据库账号 |
| `DB_PASSWORD` | 空 | 数据库密码，**必须设置** |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:5173` | 允许的前端来源，多个用英文逗号分隔 |

也可以复制 [`application-local.example.yml`](backend/src/main/resources/application-local.example.yml) 为 `application-local.yml`，填写本地数据库账号密码，并设置 `SPRING_PROFILES_ACTIVE=local`。该本地文件已被 `.gitignore` 忽略。

### 3. 启动前端

新开一个终端：

```bash
cd frontend
npm ci
npm run dev
```

打开 <http://localhost:5173>。后端默认地址为 `http://localhost:8080/api`，可在 `.env` 里通过 `VITE_API_BASE_URL` 修改（参考 `.env.example`）。

> 本地联调请使用 `http://localhost:5173`，不要混用 `127.0.0.1`：跨域授权和会话 Cookie 都按同站方式配置。如果必须使用其他前端来源，请同时修改后端的 `CORS_ALLOWED_ORIGINS` 与前端的 `VITE_API_BASE_URL`。

### 4. 生产构建（可选）

```bash
cd frontend
npm run build
# 产物在 frontend/dist
```

后端：

```bash
cd backend
./mvnw.cmd clean package
# 可执行 jar 在 target/student-info-1.0.0.jar
```

---

## 验证与测试

### 自动测试（后端）

```bash
cd backend
.\mvnw.cmd test
```

当前测试覆盖：未登录 `401`、错误密码 `401`、管理员读取分页数据、字段校验 `400`、只读账号 `403`、重复学号 `409`、管理员完整增改删流程。  
本次记录：**7 tests, 0 failures**（H2 MySQL 模式）。

### Postman / Newman 集合

先重新执行一次 `database/init.sql`，确保是干净的演示数据集，再启动后端：

```bash
npx newman run postman/student-info.postman_collection.json
```

集合按顺序覆盖：未登录、错误密码、管理员登录、CORS 预检、分页、关键字搜索、参数校验、新增、重复学号、查询、更新、重复学号更新、退出、只读账号越权、管理员清理测试数据。  
本次记录：**30 requests, 30 assertions, 0 failures**。未安装 Newman 时，也可以把集合直接导入 Postman 按顺序运行。

### 浏览器联调

已用 Edge Headless + Playwright 跑过：登录、搜索、前端必填校验、新增、编辑、详情、删除、只读账号、回车登录等流程，无控制台错误。验证记录见 [`docs/VERIFICATION.md`](docs/VERIFICATION.md)。

---

## 设计取舍与复盘

### 1. 为什么不用微服务？

这是一个单人维护的课程/个人练习项目，业务边界简单、部署目标是单机。微服务会带来注册中心、网关、配置、链路追踪、分布式事务、跨服务调试等成本，却不会让这个项目的核心链路更清楚。  
因此选择**单体 + 清晰分层**：Controller 接参与校验、Service 放业务规则、Mapper 放 SQL。等团队规模和访问量真正需要时，再按业务边界拆分。

### 2. 为什么用 Session，不直接上 JWT？

当前是浏览器同源/受控来源的本地演示，Session + `HttpOnly` Cookie 更简单，退出登录可以立刻在服务端失效，也避免了把 Token 放在 `localStorage` 被 XSS 读取的风险。  
如果未来要做多端、跨域 API 或水平扩容，可以再引入 JWT + 刷新令牌，或用 Spring Security + Redis Session。

### 3. 为什么用 MyBatis 而不是 JPA？

MyBatis 的 SQL 是显式的，条件筛选、分页、索引和参数绑定都能直接看到，更适合这个项目的学习与复盘目标。所有参数使用 `#{}` 绑定，没有把用户输入拼进 SQL；唯一的动态部分是 SQL 片段的 `<if>`，值仍然走预编译参数。

### 4. 为什么同时做前端和后端校验？

前端校验让用户尽快得到反馈，后端校验才是安全边界。前端 Element UI 规则和后端 Bean Validation 的字段约束保持一致；后端同时处理单字段校验、重复学号、未登录和无权限等错误。

### 5. 为什么会出现跨域，怎么解决？

前端在 `5173`、后端在 `8080`，浏览器按不同端口视为不同来源。  
解决方式是后端配置精确的 `allowedOrigin`、允许 `withCredentials`，并放行 `OPTIONS` 预检；同时前端 Axios 设置 `withCredentials: true`。生产环境更推荐前后端同源部署（Nginx 反向代理）再按需开放 CORS。  
只读账号的 `403` 也在 Postman 集合中单独验证，确保不是靠“前端隐藏按钮”来假装有权限。

### 6. 如果重新做一次，会改什么？

- 用 Spring Security 完整接管登录、CSRF、会话固定攻击防护与授权，而不是自己写拦截器。
- 用 Flyway 管理表结构变更，避免手工执行 `init.sql`。
- 用 Testcontainers + 真实 MySQL 跑集成测试，减少 H2 与 MySQL 的方言差异。
- 为接口补 OpenAPI/Swagger 文档；为密码修改、账号管理、登录限流补完整流程。
- 将 Vue 2.7 + Element UI 升级到 Vue 3 + Element Plus（当前技术栈是为了贴合课程原始要求，Vue 2 已 EOL）。

---

## AI 使用边界

开发过程中使用 DeepSeek / Cursor 等 AI 工具辅助生成样板代码、补测试思路和排查报错。工作边界是：

- 需求、表结构、接口契约、权限规则和验收标准由我确定并复查；
- AI 生成的代码要经过阅读、Postman 接口验证、SQL 与权限逻辑复查后才能合入；
- 所有接口都在 Postman 集合中逐个执行；集合可重复运行；
- SQL 使用 `#{}` 参数绑定；密码只存 BCrypt 哈希；前端隐藏按钮不当作权限边界；
- AI 输出没有绕过代码审查直接用于真实数据或生产环境。

---

## 已知限制

- 演示账号密码公开在种子 SQL 和 README 中，仅适合本地演示。
- 没有用户管理 UI，不能修改密码或管理账号；角色变更后需要重新登录。
- Session 存在 Tomcat 内存中；多实例部署需要 Spring Session + Redis 或改为无状态 Token。
- 没有额外的 CSRF Token、登录限流、验证码；当前依赖 `SameSite=Lax` Cookie、精确 CORS 和人工部署控制，生产前必须补齐。
- 列表关键字搜索使用 `%keyword%`，大数据量下需要全文索引或搜索引擎。
- JUnit 测试使用 H2 的 MySQL 模式；真实 MySQL 8.4 的连接、校验与权限流程由 Newman 集合并结合本地联调覆盖。H2 测试库未复制全部 MySQL CHECK 约束。
- 仓库不包含数据库密码、GitHub Token、真实个人信息或生产配置；README 与初始化 SQL 中的账号密码均为本地演示账号。

---

## 目录结构

```text
student-info-system/
├─ backend/                       # Spring Boot 后端
│  ├─ .mvn/wrapper/               # Maven Wrapper
│  ├─ mvnw / mvnw.cmd
│  ├─ pom.xml
│  └─ src/
│     ├─ main/java/com/example/studentinfo/
│     │  ├─ common/               # 统一返回、分页、异常
│     │  ├─ config/               # CORS、拦截器注册、BCrypt Bean
│     │  ├─ controller/           # Auth / Student REST 接口
│     │  ├─ dto/                  # 请求/响应对象
│     │  ├─ entity/               # User / Student
│     │  ├─ mapper/               # MyBatis Mapper 接口
│     │  ├─ security/             # Session 用户、拦截器、@RequireRole
│     │  └─ service/              # 业务逻辑
│     ├─ main/resources/
│     │  ├─ mapper/               # MyBatis XML
│     │  ├─ application.yml
│     │  └─ application-local.example.yml
│     └─ test/                    # MockMvc 集成测试 + H2 测试数据
├─ frontend/                      # Vue 2.7 + Element UI 前端
│  ├─ src/api/                    # Axios 实例与接口封装
│  ├─ src/components/             # 学生新增/编辑弹窗
│  ├─ src/layouts/                # 主布局
│  ├─ src/router/                 # 路由与登录守卫
│  ├─ src/store/                  # 轻量响应式登录状态
│  ├─ src/views/                  # 登录页、学生列表
│  └─ vite.config.js
├─ database/init.sql              # 建库、建表、演示数据
├─ postman/                       # Postman 集合
├─ docs/
│  ├─ API.md                      # 接口说明
│  ├─ VERIFICATION.md             # 验证记录
│  └─ screenshots/
├─ README.md
└─ .gitignore
```

---

## 本地演示说明

- 前端开发服务器：`http://localhost:5173`
- 后端 API：`http://localhost:8080/api`
- 数据库：`student_info`
- 项目仅用于个人学习和作品展示；没有接入真实学生数据。
