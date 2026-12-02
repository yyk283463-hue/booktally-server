# booktally-server

小型书店进销存管理系统后端：Spring Boot + 原生 MyBatis 手写 SQL。

## 技术栈
Java 17 / Spring Boot 3.3.4 / MyBatis（mybatis-spring-boot-starter 3.0.4，XML 手写 SQL）/ MySQL 8 / Maven（Lombok、Validation、BCrypt、JJWT 0.12.6）。计划引入 Redis、Knife4j、Docker Compose。

## 运行
1. 建库 `booktally`，依次执行 `src/main/resources/db/sys_user.sql`、`supplier.sql`、`product.sql`、`stock_movement.sql`
2. 在 `src/main/resources/` 新建 `application-local.yml`，填数据库账号密码和 `jwt.secret`、`jwt.expire-hours`（已 gitignore）
3. `mvn spring-boot:run`
4. 访问 `http://localhost:8081/api/health`，返回 `{"code":200,"msg":"ok","data":"ok"}` 即成功
5. 接口调试用根目录 `.http` 文件（IDEA HTTP Client），依次跑注册 → 登录 → 带 token 访问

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
| POST | /api/product | 新增商品（管理员），库存固定为 0 |
| PUT | /api/product/{id} | 修改商品（管理员），不能改库存 |
| PUT | /api/product/{id}/status | 上架/下架，参数 `status=0/1`（管理员） |
| GET | /api/product/{id} | 商品详情 |
| GET | /api/product/page | 分页查询，参数 `keyword`（匹配书名/作者/ISBN）/ `pageNum` / `pageSize` |
| GET | /api/product/list | 在售商品列表 |
| POST | /api/stock/in | 采购入库（管理员），支持多商品 |
| GET | /api/stock/movement/{bizNo} | 按单号查库存流水 |

除标注免登录的接口外，请求头需带 `Authorization: Bearer <token>`，有效期由 `jwt.expire-hours` 控制（本地配置 2 小时）。拦截器放行 `/user/login`、`/user/register`、`/health`、`/error`，其余路径一律要求登录。

统一响应：`{"code":200,"msg":"ok","data":null}`，业务结果看 `code`（200 成功 / 400 参数或业务错误 / 401 未登录或 token 失效 / 403 无权限或账号禁用 / 404 资源不存在 / 500 系统异常）。拦截器返回的 401、403 会同时设置 HTTP 状态码；业务异常统一 HTTP 200，靠 `code` 区分。

注册请求：`{"username":"clerk01","password":"123456"}`，用户名 4-32 位且唯一，密码 6-32 位，BCrypt 入库；角色固定 `CLERK`，由后端决定。失败示例：`{"code":400,"msg":"用户名已存在"}`。

登录请求同上，成功返回 `{"token":"...","username":"clerk01","role":"CLERK"}`；用户不存在或密码错误统一提示“用户名或密码错误”，禁用账号返回 403。

分页返回：`{"total":0,"pageNum":1,"pageSize":10,"rows":[]}`；`pageNum` 最小为 1，`pageSize` 限制在 1-100。

供应商请求：`{"name":"浙江新华书店","contact":"张三","phone":"13800000000","address":"杭州市西湖区"}`；名称必填且唯一（唯一索引兜底，停用的名称仍占用），其余字段可空；`status` 1 启用 / 0 停用，只能通过状态接口修改。失败示例：`{"code":400,"msg":"供应商名称已存在"}`、`{"code":404,"msg":"供应商不存在"}`。

商品请求：`{"isbn":"9787115428028","title":"Java编程思想","author":"Bruce Eckel","costPrice":59.00,"salePrice":99.00,"warnStock":5}`；`title`、`costPrice`、`salePrice` 必填，`isbn` 可空但唯一，空字符串会归一化为 `NULL`（MySQL 允许多个 NULL）；请求体里没有 `stock`，新增时库存固定为 0，修改时也不会更新库存。失败示例：`{"code":400,"msg":"ISBN 已存在"}`。

入库请求：`{"supplierId":1,"items":[{"productId":1,"quantity":10,"unitPrice":25.50},{"productId":2,"quantity":5,"unitPrice":18.00}],"remark":"首批进货"}`；供应商必须存在且启用，商品必须存在，同一单不能重复录入同一商品；`operatorId` 从 token 取，不接受前端传入。成功返回单号 `RK...`，同时写入流水并增加库存，两者在同一事务内。失败示例：`{"code":400,"msg":"同一入库单不能重复录入商品，ID=1"}`、`{"code":400,"msg":"商品不存在，ID=999"}`。

流水查询返回：`{"id":1,"bizNo":"RK20261202103012345001","productId":1,"type":"IN","quantity":10,"unitPrice":25.50,"unitCost":25.50,"amount":255.00,"supplierId":1,"operatorId":1,"remark":"首批进货","createTime":"..."}`；`type` 取值 `IN` / `OUT` / `RETURN` / `ADJUST`，`unitCost` 是成本快照，`amount` 由后端计算后固化。

## 目录
`annotation`（@RequireAdmin）· `common`（Result / PageResult / BizException / 全局异常 / UserContext）· `config`（拦截器注册）· `controller` · `dto` · `entity` · `interceptor`（JWT 校验 + 角色校验）· `mapper`（含 XML 手写 SQL）· `service` · `util`（JwtUtil）

## 功能进度
- [x] 项目骨架、统一响应、全局异常
- [x] 用户注册（校验 + BCrypt + 唯一索引兜底）
- [x] 登录 / JWT（拦截器校验 + @RequireAdmin 角色校验）
- [x] 供应商管理（新增、修改、启停、详情、分页、启用列表）
- [x] 商品管理（ISBN 唯一、条件搜索、库存字段写保护）
- [x] 进货 / 销售 / 库存
- [ ] 图书管理

## 说明
端口 8081，前缀 `/api`；密码与 JWT 密钥只写在 `application-local.yml`，不入库。注册接口只产出 `CLERK`，目前没有管理员创建接口，需要手工把 `sys_user.role` 改成 `ADMIN`。

供应商和商品都不做物理删除，只用 `status` 停用，历史流水仍引用这些 ID。商品接口不接收 `stock`，库存只能通过入库、出库流水变动。

入库单号当前为单机生成（毫秒时间戳 + 进程内自增序号），多实例部署会各自计数，需要换成 Redis INCR 或数据库号段。库存扣减统一使用条件 `UPDATE ... WHERE stock >= #{quantity}`，影响行数为 0 即库存不足，避免先查后改的超卖窗口。
