# 接口文档

Base URL：`http://localhost:8080/api`  
Content-Type：请求 `application/json`，响应 `application/json`（UTF-8 编码）  
认证方式：登录成功后服务端返回 `STUDENT_SESSION` HttpOnly、SameSite=Lax 的 Session Cookie；浏览器/Postman 后续请求自动携带。

## 通用响应

```json
{
  "code": 0,
  "message": "ok",
  "data": {}
}
```

| HTTP 状态 | `code` | 含义 |
| --- | --- | --- |
| 200 / 201 | 0 | 成功 |
| 400 | 400 | 参数校验失败或请求格式错误 |
| 401 | 401 | 未登录、会话失效、用户名或密码错误 |
| 403 | 403 | 已登录但当前角色无权执行（例如只读账号调用写接口） |
| 404 | 404 | 学生不存在 / 接口不存在 |
| 405 | 405 | HTTP 方法不支持 |
| 409 | 409 | 学号重复或其他数据完整性冲突 |
| 500 | 500 | 服务端未预期错误（具体异常只写服务端日志，不返回给客户端） |

参数校验失败时，`data` 是字段到中文错误信息的映射，例如：

```json
{
  "code": 400,
  "message": "参数校验失败",
  "data": {
    "name": "姓名不能为空",
    "email": "邮箱格式不正确"
  }
}
```

---

## 认证

### POST `/auth/login`

公开接口。校验用户名、启用状态和 BCrypt 密码，成功后创建新 Session 并返回当前用户。

请求：

```json
{
  "username": "admin",
  "password": "Admin@123"
}
```

成功响应（`200`）：

```json
{
  "code": 0,
  "message": "ok",
  "data": {
    "id": 1,
    "username": "admin",
    "displayName": "系统管理员",
    "role": "ADMIN"
  }
}
```

失败：`401`，`message = "用户名或密码错误"`。被禁用账号同样返回此消息，不暴露账号是否存在。

> 登录成功时旧 Session 会失效并创建新 Session；退出登录后原 Cookie 无法继续访问接口。

### POST `/auth/logout`

需要登录。使当前 Session 失效并返回成功。

### GET `/auth/me`

需要登录。返回当前 Session 中的用户：

```json
{
  "code": 0,
  "message": "ok",
  "data": {
    "id": 1,
    "username": "admin",
    "displayName": "系统管理员",
    "role": "ADMIN"
  }
}
```

---

## 学生管理

### GET `/students`

需要登录（管理员和只读账号都可以访问）。

查询参数：

| 参数 | 必填 | 默认值 | 约束 | 说明 |
| --- | --- | --- | --- | --- |
| `page` | 否 | 1 | ≥ 1 | 页码，从 1 开始 |
| `size` | 否 | 10 | 1～50 | 每页条数；超过 50 返回 400 |
| `keyword` | 否 | — | 最长 50 | 模糊匹配学号或姓名 |
| `major` | 否 | — | 最长 50 | 专业精确筛选 |
| `status` | 否 | — | 最长 20 | 状态精确筛选：在读 / 休学 / 毕业 |

示例：

```http
GET /api/students?page=1&size=10&keyword=陈晨&major=计算机科学与技术&status=在读
```

响应：

```json
{
  "code": 0,
  "message": "ok",
  "data": {
    "records": [
      {
        "id": 1,
        "studentNo": "2026001",
        "name": "陈晨",
        "gender": "女",
        "major": "计算机科学与技术",
        "grade": 2026,
        "phone": "13800000001",
        "email": "student001@example.com",
        "status": "在读",
        "remark": "新生",
        "createdAt": "2026-12-20 13:33:00",
        "updatedAt": "2026-12-20 13:33:00"
      }
    ],
    "total": 1,
    "page": 1,
    "size": 10
  }
}
```

分页由两条 SQL 完成：`COUNT(*)` 查总数，`SELECT ... LIMIT ? OFFSET ?` 查当前页；非法页码或每页条数会被参数校验拦截。结果固定按 `id DESC` 排序，保证翻页稳定。

### GET `/students/{id}`

需要登录。返回单个学生；不存在时：

```json
{
  "code": 404,
  "message": "学生不存在",
  "data": null
}
```

ID 必须为正整数，否则返回 `400 参数校验失败`。

### POST `/students`

需要 `ADMIN` 角色。请求字段：

```json
{
  "studentNo": "2026007",
  "name": "沈一鸣",
  "gender": "男",
  "major": "人工智能",
  "grade": 2026,
  "phone": "13800000007",
  "email": "student007@example.com",
  "status": "在读",
  "remark": "新生"
}
```

约束：

| 字段 | 规则 |
| --- | --- |
| `studentNo` | 必填，4～20 位字母、数字或短横线；数据库唯一 |
| `name` | 必填，最长 50 |
| `gender` | 必填，只能为“男”或“女” |
| `major` | 必填，最长 50 |
| `grade` | 必填，2000～2100 的整数 |
| `phone` | 必填，`1[3-9]` 开头的 11 位手机号 |
| `email` | 必填，合法邮箱，最长 100 |
| `status` | 必填，只能为“在读”“休学”“毕业” |
| `remark` | 选填，最长 200 |

成功返回 `201` 和新记录。学号重复返回：

```json
{
  "code": 409,
  "message": "学号已存在",
  "data": null
}
```

### PUT `/students/{id}`

需要 `ADMIN` 角色；请求体与新增相同。学号可修改，但会排除当前记录做唯一性检查；和其他学生冲突时返回 `409 学号已被其他学生使用`。学生不存在返回 `404 学生不存在`。

### DELETE `/students/{id}`

需要 `ADMIN` 角色；成功返回 `200`，`data = null`；不存在返回 `404 学生不存在`。

### 只读账号调用写接口

`USER` 角色调用 `POST`、`PUT`、`DELETE` 时由 `AuthInterceptor` 在进入 Controller 之前拦截：

```json
{
  "code": 403,
  "message": "无权执行该操作",
  "data": null
}
```

---

## CORS 与 Session

本地开发时前端来源是 `http://localhost:5173`，后端来源是 `http://localhost:8080`，浏览器会按跨域处理。后端 `WebConfig` 按 `app.cors.allowed-origins` 配置精确来源，并允许凭证：

```text
Access-Control-Allow-Origin: http://localhost:5173
Access-Control-Allow-Credentials: true
```

- 预检请求 `OPTIONS` 不需要登录，直接由 CORS 配置处理。
- Axios 必须设置 `withCredentials: true`，浏览器才会携带/接收 Session Cookie。
- 当 `allowCredentials=true` 时，不能使用 `Access-Control-Allow-Origin: *`；必须返回具体来源。
- 生产部署可以把前端静态文件和后端 API 放在同一域名下（反向代理 `/api`），从源头上消除跨域。

---

## 验证

Postman 集合：[`postman/student-info.postman_collection.json`](../postman/student-info.postman_collection.json)  
验证记录：[`docs/VERIFICATION.md`](VERIFICATION.md)

集合运行前请先重新执行 `database/init.sql`（初始 30 条学生）。集合会自己创建、更新并删除一条 `2026999` 测试记录，最后确认记录数回到 30。
