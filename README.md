# booktally-server

小型书店进销存管理系统后端。

## 技术栈
- Java 17 / Spring Boot 3.3.4
- MyBatis 3.0.4（手写 SQL）
- MySQL 8.x / Maven

## 如何运行
1. 本地 MySQL 建库 `booktally`
2. 在 `src/main/resources/` 下新建 `application-local.yml`，填写数据库账号密码
3. 执行 `mvn spring-boot:run`
4. 访问 `http://localhost:8081/api/health`，返回 `{"code":200,"msg":"ok","data":"ok"}` 即启动成功

## 接口
| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | /api/health | 健康检查 |

## 功能进度
- [x] 项目骨架、统一响应体、全局异常处理
- [ ] 图书管理
- [ ] 进货 / 销售 / 库存

## 说明
- 服务端口 8081，统一路径前缀 `/api`
- 数据库密码只写在 `application-local.yml`，该文件不提交到仓库