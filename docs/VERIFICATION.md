# 验证记录

验证日期：2026-12-20（Asia/Shanghai）

环境：

- Windows 11，PowerShell
- JDK 17.0.21.1
- MySQL 8.4.13.1（本地真实 MySQL 服务）
- Maven 3.9.9 + Maven Wrapper
- Node.js 26.13.1，npm 11.20.0
- 浏览器：Microsoft Edge Headless（Playwright Core）

## 1. 数据库与初始化

执行 `database/init.sql` 后确认：

```text
sys_user: 2 行（admin / viewer）
student:  30 行
```

初始化脚本包含外键以外的主要约束：

- `sys_user.username` 唯一
- `sys_user.role` CHECK（ADMIN / USER）
- `student.student_no` 唯一
- `student.gender` CHECK（男 / 女）
- `student.status` CHECK（在读 / 休学 / 毕业）
- 索引：`uk_sys_user_username`、`uk_student_student_no`、`idx_student_major_status`、`idx_student_status`

## 2. 后端自动测试

命令：

```powershell
cd backend
.\mvnw.cmd test
```

本地构建环境使用 Maven 3.9.9，测试使用 H2 2.3.232 的 MySQL 兼容模式（`backend/src/test/resources`）。

结果：

```text
Tests run: 7, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

覆盖内容：

| 测试 | 验证点 |
| --- | --- |
| `unauthenticatedRequestReturns401` | 未登录访问学生列表返回 401 |
| `wrongPasswordReturns401` | 错误密码不泄露账号是否存在 |
| `adminCanLoginAndReadPagedStudents` | 管理员登录、`/auth/me`、分页总数与条数 |
| `requestValidationReturnsFieldErrors` | 后端字段校验返回字段级错误 |
| `viewerIsReadOnly` | USER 可读，但 POST 被 403 拦截 |
| `duplicateStudentNumberReturns409` | 重复学号由 Service 检查并返回 409 |
| `adminCanCreateUpdateAndDeleteStudent` | ADMIN 创建、更新、删除、删除后 404 的完整流程 |

## 3. Postman / Newman 接口验证

集合：`postman/student-info.postman_collection.json`

执行前重新初始化数据库，然后：

```powershell
newman run postman/student-info.postman_collection.json
```

结果：

```text
requests:    30 executed, 0 failed
test-scripts: 30 executed, 0 failed
assertions:  30 executed, 0 failed
```

覆盖的接口/场景：

- 未登录 `/auth/me` 返回 401
- 错误密码返回 401
- 管理员登录、`/auth/me`
- CORS 预检（Origin: `http://localhost:5173`）返回允许来源与凭证头
- 分页：page 1/size 10、page 2/size 5
- 关键字搜索（陈晨 → 学号 2026001）
- 页码 0、每页 51 的 400 校验
- 缺少姓名/错误邮箱的 400 字段级校验
- 新增、重复学号、查询、更新
- 修改学号到已存在学号返回 409
- 退出登录后旧会话不能再访问列表
- 只读账号：可读列表；新增/更新/删除均 403
- 管理员清理测试记录；删除后查询 404；最终列表回到 30 条

完整记录保存在本次执行的控制台输出中，核心结果如上。

## 4. 浏览器端联调

启动 MySQL、Spring Boot（8080）和 Vite（5173），使用 Edge Headless + Playwright Core 执行临时验证脚本。脚本不属于仓库前端测试依赖，仅用于本次联调。

通过的流程：

| 流程 | 结果 |
| --- | --- |
| 管理员登录 | 通过（跨端口 CORS + Session Cookie） |
| 初始列表 | 30 条，分页正确 |
| 关键词搜索「陈晨」 | 1 条，学号 2026001 |
| 新增表单必填校验 | 出现学号/姓名/性别必填提示 |
| 新增学生 | 201，表单关闭，列表刷新 |
| 编辑学生 | 200，名称更新 |
| 查看详情 | 弹窗内容与记录一致 |
| 删除学生 | 200，列表回到 30 条 |
| 只读账号登录 | 无“新增学生”，无编辑/删除按钮，显示只读提示 |
| 回车登录 | 通过 |
| 浏览器 Console / Page Error | 0 条 |
| 390px 手机宽度页面检查 | 登录页、列表布局正常；无横向页面溢出、无控制台错误 |

界面截图在 `docs/screenshots/`，均为上述联调后的干净演示数据（数据库重置为 30 条种子学生）。

## 5. 代码与 SQL 静态复查

- Mapper XML 参数绑定统计：
  - `StudentMapper.xml`：`#{}` 绑定 29 处，`${}` 原样替换 0 处
  - `UserMapper.xml`：`#{}` 绑定 1 处，`${}` 原样替换 0 处
- 写接口权限边界：`StudentController` 的新增、更新、删除均标注 `@RequireRole("ADMIN")`；查询接口只要求登录。
- 密码：`AuthService` 用 `PasswordEncoder.matches` 校验 BCrypt 哈希；接口响应只返回公开用户字段，不返回 `password_hash`。
- 会话：登录成功后旧 Session 失效并创建新 Session；退出登录调用 `invalidate()`。
- 项目文件扫描：未发现本地数据库密码、根密码、本地绝对路径、Maven 镜像配置或真实个人数据进入仓库。
- 初始化脚本与 README 中的账号密码均为演示账号。

## 6. 未覆盖项（如实说明）

- 没有做压力测试、并发登录测试、渗透测试或跨浏览器兼容性测试。
- JUnit 使用 H2，未直接测试 MySQL 全部 CHECK 约束行为；真实 MySQL 连接和接口流程通过 Newman 与浏览器联调覆盖。
- 浏览器端脚本使用临时脚本，不是仓库里可持续运行的 E2E 测试套件。
- 当前没有 CSRF Token、登录验证码/限流、密码修改、用户管理界面和数据库迁移工具。

## 7. 复现步骤

1. 按 [`README.md`](../README.md) 初始化 MySQL 并启动后端、前端。
2. 后端自动测试：`cd backend && .\mvnw.cmd test`
3. 重置数据库后运行 Newman：`newman run postman/student-info.postman_collection.json`
4. 打开 <http://localhost:5173>，分别使用 `admin / Admin@123` 和 `viewer / Viewer@123` 走一遍功能。
