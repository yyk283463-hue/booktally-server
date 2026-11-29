# booktally-server

小型书店进销存管理系统后端：Spring Boot + 原生 MyBatis 手写 SQL。

## 技术栈
Java 17 / Spring Boot 3.3.4 / MyBatis（mybatis-spring-boot-starter 3.0.4，XML 手写 SQL）/ MySQL 8 / Maven（Lombok、Validation、BCrypt、JJWT 0.12.6）

## 运行
1. 建库 `booktally`，依次执行 `src/main/resources/db/sys_user.sql`、`src/main/resources/db/supplier.sql`
2. 在 `src/main/resources/` 新建 `application-local.yml`，填数据库账号密码和 `jwt.secret`、`jwt.expire-hours`（已 gitignore）
3. `mvn spring-boot:run`
4. 访问 `http://localhost:8081/api/health`，返回 `{"code":200,"msg":"ok","data":"ok"}` 即成功
5. 接口调试用根目录 `auth.http`（IDEA HTTP Client），依次跑注册 → 登录 → 带 token 访问

## 接口
| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | /api/health | 健康检查（免登录） |
| POST | /api/user/register | 用户注册（免登录） |
| POST | /api/user/login | 登录，返回 JWT（免登录） |
| GET | /api/user/me | 当前登录用户 |
| POST | /api/supplier | 新增供应商（管理员） |
| PUT | /api/supplier/{id} | 修改供应商（管理员） |
| PUT | /api/supplier/{id}/status | 启用/停用，参数 `status=0/1`（管理员） |
| GET | /api/supplier/{id} | 供应商详情 |
| GET | /api/supplier/page | 分页查询，参数 `name`（模糊）/ `pageNum` / `pageSize` |
| GET | /api/supplier/list | 启用中的供应商列表 |

除标注免登录的接口外，请求头需带 `Authorization: Bearer <token>`，有效期由 `jwt.expire-hours` 控制（本地配置 2 小时）。拦截器放行 `/user/login`、`/user/register`、`/health`、`/error`，其余路径一律要求登录。

统一响应：`{"code":200,"msg":"ok","data":null}`，业务结果看 `code`（200 成功 / 400 参数或业务错误 / 401 未登录或 token 失效 / 403 无权限或账号禁用 / 404 资源不存在 / 500 系统异常）。拦截器返回的 401、403 会同时设置 HTTP 状态码。

注册请求：`{"username":"clerk01","password":"123456"}`，用户名 4-32 位且唯一，密码 6-32 位，BCrypt 入库；角色固定 `CLERK`，由后端决定。失败示例：`{"code":400,"msg":"用户名已存在"}`。

登录请求同上，成功返回 `{"token":"...","username":"clerk01","role":"CLERK"}`；用户不存在或密码错误统一提示“用户名或密码错误”，禁用账号返回 403。

分页返回：`{"total":0,"pageNum":1,"pageSize":10,"rows":[]}`；`pageNum` 最小为 1，`pageSize` 限制在 1-100。

供应商请求：`{"name":"浙江新华书店","contact":"张三","phone":"13800000000","address":"杭州市西湖区"}`；名称必填且唯一（唯一索引兜底，停用的名称仍占用），其余字段可空；`status` 1 启用 / 0 停用，只能通过状态接口修改。失败示例：`{"code":400,"msg":"供应商名称已存在"}`、`{"code":404,"msg":"供应商不存在"}`。

## 目录
`annotation`（@RequireAdmin）· `common`（Result / PageResult / BizException / 全局异常 / UserContext）· `config`（拦截器注册）· `controller` · `dto` · `entity` · `interceptor`（JWT 校验 + 角色校验）· `mapper`（含 XML 手写 SQL）· `service` · `util`（JwtUtil）

## 功能进度
- [x] 项目骨架、统一响应、全局异常
- [x] 用户注册（校验 + BCrypt + 唯一索引兜底）
- [x] 登录 / JWT（拦截器校验 + @RequireAdmin 角色校验）
- [x] 供应商管理（新增、修改、启停、详情、分页、启用列表）
- [ ] 图书管理
- [ ] 进货 / 销售 / 库存

## 说明
端口 8081，前缀 `/api`；密码与 JWT 密钥只写在 `application-local.yml`，不入库。注册接口只产出 `CLERK`，目前没有管理员创建接口，需要手工把 `sys_user.role` 改成 `ADMIN`。
