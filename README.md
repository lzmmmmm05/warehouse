# warehouse 仓库管理系统（精简版）

JavaEE 课程项目：**Vue 3（前端） + Servlet 4.0 / 原生 MyBatis（后端） + MySQL**。

只保留核心功能：**登录注册、个人中心、商品信息、入库单、出库单、库存查询**。
商品分类、供应商、角色权限管理、菜单、字典、日志页面、库存台账、库存流水均已删除；出入库单据已取消审核流程，新增即生效，库存按全部出入库单据实时汇总。

## 一、技术栈

| 项 | 版本 / 约定 |
|---|---|
| JDK | 17 |
| Maven | 3.9.x |
| 后端 | Servlet 4.0（`javax.servlet`）+ 原生 MyBatis（`MybatisUtil` + `mappers/*.xml`）+ Lombok |
| 数据库 | MySQL（库名 `warehouse`，字符集 `utf8mb4`），共 7 张表 |
| Servlet 容器 | Tomcat 9，端口 8090，context `/warehouse` |
| 前端 | Vue 3 + Vite + Vue Router + Axios（Node 18+） |
| 前后端交互 | 前端统一请求 `/api/**`，返回 `{ code, msg, data }` |

## 二、目录结构

```text
warehouse/
├── pom.xml
├── sql/                             # 01_schema.sql / 02_init_data.sql / 03_demo_data.sql
├── src/main/java/com/tianshi/
│   ├── common/                      # Result, Code, BizException, PageResult, SessionUtil, BaseServlet
│   ├── filter/                      # EncodingFilter, LoginFilter
│   ├── entity/                      # User, Goods, InboundOrder(+Item), OutboundOrder(+Item), OperLog, vo/InventoryView
│   ├── dao/                         # UserDao, GoodsDao, InboundOrderDao, OutboundOrderDao, InventoryDao, OperLogDao
│   ├── service/  service/impl/      # Auth, User(个人中心), Goods, Inbound, Outbound, Inventory
│   ├── util/                        # MybatisUtil, PasswordUtil, JsonUtil, OrderNoUtil, LogUtil, TransactionUtil, UploadUtil
│   └── web/                         # AuthServlet, ProfileServlet, GoodsServlet, InboundServlet, OutboundServlet, InventoryServlet
├── src/main/resources/
│   ├── db.properties.example        # 复制为 db.properties 改成本机数据库账号密码（不提交）
│   ├── sqlMapConfig.xml             # MyBatis 配置，Mapper XML 都在这里注册
│   └── mappers/                     # User / Goods / InboundOrder / OutboundOrder / Inventory / OperLog
└── frontend/                        # Vue 3 前端
    ├── vite.config.js               # 开发代理 /api → 8090
    └── src/
        ├── api/                     # request.js + auth / goods / inbound / outbound / inventory / profile
        ├── router/                  # 路由 + 登录守卫
        ├── layout/MainLayout.vue    # 侧边栏（静态菜单）+ 顶栏
        ├── components/              # WmsDialog, WmsPager
        ├── composables/useCrud.js   # 列表分页查询通用逻辑
        ├── utils/                   # auth.js, const.js, env.js, toast.js
        └── views/                   # auth/Login,Register; basic/GoodsList; stock/InboundList,OutboundList; inventory/InventoryList; profile/Profile; Home
```

## 三、数据库（7 张表）

| 表 | 说明 |
|---|---|
| `user` | 用户（登录、注册、个人中心） |
| `goods` | 商品：编号、名称、规格、单位、单价、安全库存、图片 |
| `inbound_order` / `inbound_order_item` | 入库单主表 + 明细 |
| `outbound_order` / `outbound_order_item` | 出库单主表 + 明细 |
| `oper_log` | 操作日志（内部记录，无管理页面） |

- 单据的 `status`、`audit_by`、`audit_time` 字段仍保留在表结构中，但已取消审核流程：新增单据直接生效（`status=2`）。
- **库存不建表**：某商品库存 = 全部入库明细数量合计 − 全部出库明细数量合计。新增入库单后库存立即增加；新增出库单时校验库存，不足会报错；删除单据后库存实时回算。
- 单据号：入库 `RK + yyyyMMdd + 4 位流水`，出库 `CK + yyyyMMdd + 4 位流水`。

## 四、接口清单

| 模块 | 接口 |
|---|---|
| 认证 | `POST /api/auth/login`、`POST /api/auth/register`、`POST /api/auth/logout` |
| 个人中心 | `GET /api/profile/info`、`POST /api/profile/update`、`POST /api/profile/password` |
| 商品 | `GET /api/goods/list`、`GET /api/goods/get?id=`、`POST /api/goods/add`、`update`、`delete`、`upload` |
| 入库单 | `GET /api/inbound/list`、`GET /api/inbound/get?id=`、`POST /api/inbound/add`、`delete` |
| 出库单 | `GET /api/outbound/list`、`GET /api/outbound/get?id=`、`POST /api/outbound/add`、`delete` |
| 库存查询 | `GET /api/inventory/list` |

除 `/api/auth/**` 外，其余接口都需要登录（`LoginFilter` 校验 session，未登录返回 `code:401`）；不再做细粒度权限码校验，登录后即可使用全部功能。

## 五、本地运行

1. **导入数据库**（会先 `DROP DATABASE IF EXISTS warehouse`，重建整个库）：
   ```bash
   mysql -uroot -p --default-character-set=utf8mb4 < sql/01_schema.sql
   mysql -uroot -p --default-character-set=utf8mb4 < sql/02_init_data.sql
   mysql -uroot -p --default-character-set=utf8mb4 < sql/03_demo_data.sql
   ```
2. **配置数据库连接**：复制 `src/main/resources/db.properties.example` 为 `db.properties`，改成本机 MySQL 账号密码（默认库名 `warehouse`）。
3. **启动后端**：IDEA 选 JDK 17，Maven 重新加载 `pom.xml`；Tomcat 9（端口 8090）部署 `warehouse:war exploded`。
4. **启动前端**：
   ```bash
   cd frontend
   npm install
   npm run dev
   ```
   打开 `http://localhost:5173`，测试账号 **admin / 123456**（也可以点“注册新账号”自己注册）。
5. **单端口部署（演示用）**：
   ```bash
   cd frontend
   npm run deploy     # 打包并拷贝到 Tomcat webapps/warehouse，然后访问 http://localhost:8090/warehouse/
   ```
   目标目录不是 `E:/dev/tomcat-9/webapps/warehouse` 时用环境变量 `TOMCAT_WEBAPP=...` 指定。

## 六、Git 约定

- 提交前先 `Pull`；提交信息格式：`模块: 做了什么`，例如 `入库单: 新增删除接口`。
- 不要提交 `db.properties`、`.idea/`、`target/`、`node_modules/`、`dist/`（`.gitignore` 已忽略）。
