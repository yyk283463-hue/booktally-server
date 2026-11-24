# booktally-server

小型书店进销存管理系统后端：Spring Boot + 原生 MyBatis 手写 SQL。

## 技术栈
Java 17 / Spring Boot 3.3.4 / MyBatis 3.0.4 / MySQL 8 / Maven（Lombok、Validation、BCrypt）

## 运行
1. 建库 `booktally`，执行 `src/main/resources/db/sys_user.sql`
2. 在 `src/main/resources/` 新建 `application-local.yml`，填数据库账号密码（已 gitignore）
3. `mvn spring-boot:run`
4. 访问 `http://localhost:8081/api/health`，返回 `{"code":200,"msg":"ok","data":"ok"}` 即成功

## 接口
| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | /api/health | 健康检查 |
| POST | /api/user/register | 用户注册 |

统一响应：`{"code":200,"msg":"ok","data":null}`，业务结果看 `code`（200 成功 / 400 参数或业务错误 / 500 系统异常）。

注册请求：`{"username":"clerk01","password":"123456"}`，用户名 4-32 位且唯一，密码 6-32 位，BCrypt 入库；角色固定 `CLERK`，由后端决定。失败示例：`{"code":400,"msg":"用户名已存在"}`。

## 目录
`common`（Result / BizException / 全局异常）· `controller` · `dto` · `entity` · `mapper`（含 XML 手写 SQL）· `service`

## 功能进度
- [x] 项目骨架、统一响应、全局异常
- [x] 用户注册（校验 + BCrypt + 唯一索引兜底）
- [ ] 登录 / JWT
- [ ] 图书管理
- [ ] 进货 / 销售 / 库存

## 说明
端口 8081，前缀 `/api`；密码只写在 `application-local.yml`，不入库。