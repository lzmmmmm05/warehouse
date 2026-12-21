# warehouse 仓库管理系统

JavaEE 课程小组项目：**Vue 3（前端） + Servlet 4.0 / MyBatis-Plus（后端） + MySQL 8.4**。
代码分层与目录形式统一沿用前面 6 个实验的写法（`entity / dao / service / web` + `resources/mappers/*.xml`），前端单独放在 `frontend/`。

## 一、成员分工

| 成员 | 负责模块 |
| --- | --- |
| 徐培博 | 用户登录注册、角色权限管理、公共基础模块 |
| 朱栗坤 | 商品信息、商品分类、供应商管理（基础资料模块） |
| 刘子铭 | 入库单管理、出库单管理（出入库业务模块） |
| 佟文祺 | 库存列表查询、库存详情展示模块 |

## 二、统一技术栈与版本

| 项 | 版本 / 约定 |
| --- | --- |
| JDK | **17**（IDEA 里的 `temurin-17`，不要用 JDK 25/27 编译本项目） |
| Maven | 3.9.x（用 IDEA 内置 Maven 即可） |
| 后端框架 | Maven Web（`packaging=war`）+ Servlet 4.0（`javax.servlet`）+ MyBatis-Plus 3.5.12（内含 MyBatis 3.5.19） |
| 数据库 | MySQL 8.4，库名 `warehouse`，字符集 `utf8mb4` |
| 连接池 / SQL 映射 | MyBatis `POOLED` 数据源 + `resources/mappers/*.xml` 手写 SQL |
| 日志 | reload4j（`log4j.properties`，控制台输出） |
| 单元测试 | JUnit 4.13.2 |
| Servlet 容器 | **Tomcat 9**（`javax.servlet-api 4.0.1`，端口 **8090**）。不要用 Tomcat 11（jakarta 包名不同） |
| 前端 | **Vue 3 + Vite + Vue Router + Axios**（Node 18+，本机验证 Node 22） |
| 前后端交互 | 前端统一请求 `/api/**`，开发环境由 Vite 代理到 `http://localhost:8090`，接口统一返回 JSON |

## 三、项目目录结构（必须遵守）

```text
warehouse/
├── pom.xml                          # 后端 Maven 配置（war），不要随便改版本
├── README.md
├── .gitignore
├── sql/                             # 全组建库 / 建表 / 测试数据脚本（共享，需提交）
├── src/
│   ├── main/
│   │   ├── java/com/tianshi/
│   │   │   ├── entity/              # 实体类：与数据库表一一对应，用 Lombok @Data
│   │   │   ├── dao/                 # Mapper 接口：XxxDao（与 XxxMapper.xml 对应）
│   │   │   ├── service/             # 业务接口：XxxService
│   │   │   │   └── impl/            # 业务实现：XxxServiceImpl
│   │   │   ├── util/                # 工具类：MybatisUtil 等
│   │   │   └── web/                 # Servlet：XxxServlet，只做参数/响应，不写 SQL
│   │   ├── resources/
│   │   │   ├── db.properties        # 本机数据库账号密码（.gitignore 忽略，不提交）
│   │   │   ├── db.properties.example# 配置模板（提交，给别人复制）
│   │   │   ├── log4j.properties     # 日志配置（提交）
│   │   │   ├── sqlMapConfig.xml     # MyBatis 总配置（提交，新增 Mapper 要在这里注册）
│   │   │   └── mappers/             # XxxMapper.xml：一个业务模块的 SQL 写在一个文件里
│   │   └── webapp/WEB-INF/web.xml   # Web 部署描述（Servlet 4.0）
│   └── test/java/com/tianshi/test/  # JUnit 测试类：XxxTest
└── frontend/                        # Vue 3 + Vite 前端工程（统一放这里）
    ├── package.json
    ├── vite.config.js               # 配置 /api 代理到 http://localhost:8090
    └── src/
        ├── api/                     # axios 接口封装，按模块分文件
        ├── router/                  # 路由 + 登录/角色守卫
        ├── views/                   # 页面，按业务模块分目录
        ├── components/              # 公共组件
        └── assets/                  # 图片、样式等静态资源
```

> 原来的 `mybatis-config.xml`、`BookMapper.xml` 已删除，**不要**再新建；本项目统一使用 `sqlMapConfig.xml`。

## 四、后端代码规范（按实验的分层方式）

1. **entity**：`com.tianshi.entity`，类名对应表（如 `Goods`、`Supplier`、`InboundOrder`、`Inventory`），字段对应列，用 `@Data`，不放业务逻辑。
2. **dao**：`com.tianshi.dao`，接口名 `XxxDao`，方法名与 Mapper XML 里的 `id` 一致。
3. **resources/mappers**：`XxxMapper.xml`，`namespace` 写 DAO 全限定名（如 `com.tianshi.dao.GoodsDao`）；一个模块的增删改查写在一个 XML 里。新增后必须在 `sqlMapConfig.xml` 的 `<mappers>` 里注册：
   ```xml
   <mapper resource="mappers/GoodsMapper.xml"/>
   ```
4. **service / service.impl**：接口 `XxxService` + 实现 `XxxServiceImpl`，负责业务逻辑和事务提交；`SqlSession` 的 `commit()` / `close()` 在 service 里处理（或统一放 util）。
5. **web**：`com.tianshi.web`，Servlet 路径统一以 `/api/` 开头，例如：
   - 徐培博：`/api/auth/login`、`/api/auth/register`、`/api/user/*`、`/api/role/*`
   - 朱栗坤：`/api/goods/*`、`/api/category/*`、`/api/supplier/*`
   - 刘子铭：`/api/inbound/*`、`/api/outbound/*`
   - 佟文祺：`/api/inventory/*`
   Servlet 只负责解析参数、调用 Service、输出 JSON；**不要把 SQL 写进 Servlet，也不要把业务写进 DAO**。
6. **util**：`MybatisUtil` 从 classpath 读取 `sqlMapConfig.xml` 创建 `SqlSessionFactory`。
7. **test**：测试类放 `src/test/java/com/tianshi/test`，命名 `XxxTest`。
8. 公共响应结构建议统一为 `{ "code": 200, "msg": "ok", "data": ... }`，方便前端统一拦截处理。

## 五、前端规范（Vue 3 + Vite）

1. 前端工程放 `frontend/`，用 `npm create vite@latest frontend -- --template vue` 创建。
2. 所有请求走 `src/api/<模块>.js` 里的 axios 实例，`baseURL: '/api'`；**页面组件里不要硬编码 `http://localhost:8090`**。
3. `vite.config.js` 配代理：
   ```js
   server: {
     port: 5173,
     proxy: {
       '/api': { target: 'http://localhost:8090', changeOrigin: true }
     }
   }
   ```
4. 页面按模块放 `src/views/`：如 `views/auth/`（登录注册）、`views/basic/`（商品/分类/供应商）、`views/stock/`（出入库单）、`views/inventory/`（库存）。
5. 路由守卫在 `src/router/index.js` 统一处理未登录跳转和角色权限。

## 六、本地环境配置（每人只配自己的，不提交）

1. **建数据库**（本机 MySQL 8.4，`root/root`）：
   ```sql
   CREATE DATABASE warehouse CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
   ```
   再把仓库里 `sql/` 下的建表脚本和测试数据依次导入。
2. **配置本机数据库连接**（`db.properties` 已被 `.gitignore` 忽略）：
   ```bash
   cp src/main/resources/db.properties.example src/main/resources/db.properties
   ```
   然后修改 `username`、`password` 为自己本机 MySQL 的账号密码（默认 `root/root`，库名 `warehouse`）。
3. **IDEA 设置**：
   - Project SDK 选 JDK 17（`temurin-17` / `openjdk-17.0.21.1`），Language level 17
   - Maven 用 IDEA 内置的，重新加载 `pom.xml`
   - 配置 Tomcat 9（端口 8090）并部署 `warehouse:war exploded`，启动地址 `http://localhost:8090/`
   - 后端打包：`mvn clean package -DskipTests`（需 JDK 17）
4. **启动前端**：
   ```bash
   cd frontend
   npm install
   npm run dev
   ```
   打开 `http://localhost:5173`，`/api` 请求会代理到 8090 的后端。

5. **单端口部署（演示 / 答辩推荐）**：把前端打好的包直接放进 Tomcat 的 warehouse 应用，只用 8090 一个端口。
   ```bash
   cd frontend
   npm run deploy        # = vite build + 拷贝 dist 到 webapps/warehouse
   ```
   然后访问 `http://localhost:8090/warehouse/`（生产构建里接口地址自动是 `/warehouse/api`）。
   目标目录不是默认的 `E:/dev/tomcat-9/webapps/warehouse` 时用环境变量指定：
   ```bash
   TOMCAT_WEBAPP=D:/apache-tomcat-9.0.x/webapps/warehouse npm run deploy
   ```

## 七、Git 协作约定

- **只提交源码、`pom.xml`、Mapper XML、`sql/`、`README.md`、配置模板**。
- **不要提交**（`.gitignore` 已忽略）：`db.properties`、`.idea/`、`target/`、`node_modules/`、`dist/`、`.env.local`、日志和临时文件。不要用 `--force` 或 `git add -f` 强加这些文件。
- 每次开工前先 `Pull`，改完先本地跑通再加、提交、推送；提交信息写清楚模块，例如：`入库单: 新增入库单分页查询`。
- 公共文件（`pom.xml`、`sqlMapConfig.xml`、路由、`web.xml`）多人都会改，改之前先在群里说一声；需要新依赖/换版本由一人统一改，避免冲突。
- 发生冲突不要直接覆盖别人的代码，保留双方改动并在一起验证。

---

## 八、公共层现状（组员必读）

公共层已经写完，**组员不需要再动这些文件**，直接照模板写自己的模块即可：

| 文档 | 内容 |
|---|---|
| `docs/命名规范.md` | 表/列/URL/权限码/字典/前端文件命名，以及与本项目历史的差异说明 |
| `docs/组员接入指南.md` | 5 个文件模板（entity/dao/xml/service/servlet）+ 事务 / 单据号 / 库存扣减 / 上传 / 日志的用法 |

已就绪的公共能力：

- 后端：`Result` `Code` `BizException` `PageResult` `SessionUtil` `BaseServlet` `MybatisUtil` `PasswordUtil` `JsonUtil` `OrderNoUtil` `LogUtil` `TransactionUtil` `UploadUtil` + 三个过滤器（编码/登录/权限）
- 前端：`src/api/request.js`（拦截器 + 401 跳登录）、12 个模块 api 文件、`WmsDialog` `WmsPager`、`useCrud`、路由守卫、动态侧边栏、12 个页面骨架
- 数据库：`sql/01_schema.sql`（17 张表）、`02_init_data.sql`（4 角色 / 4 账号 / 60 条菜单权限 / 6 类字典）、`03_demo_data.sql`
- 接口（后端已实现）：`/api/auth/login|register|logout`、`/api/user/*`（current/list/get/add/update/delete/resetPwd/role/status）、`/api/role/*`（list/all/add/update/delete/auth）、`/api/menu/*`（list/add/update/delete）、`/api/dict/*`（items/types/addType/add/update/delete）、`/api/log/*`（list/delete），完整清单见 `docs/组员接入指南.md` §1

开发时注意两点坑：

1. 前端 `/api` 代理必须带 `cookiePathRewrite: '/'`（后端 Cookie 的 Path 是 `/warehouse`，不改写会导致登录后立刻 401 回登录页）；
2. 前端页面全部走 `src/api/*.js`，不要在组件里写 `axios` 或 `http://localhost:8090`。

另外两条已经踩过的坑，别再犯：

3. **`EncodingFilter` 只能映射 `/api/*`**：映射 `/*` 会给 js/css/html 也设置响应编码，Tomcat 静态资源会被转码，页面中文变乱码、JS 哈希对不上（表现为白屏）。
4. **前端生产构建的 `base` 必须是 `/warehouse/`**（`vite.config.js` 已按 `command === 'build'` 处理），否则单端口部署后资源 404。
