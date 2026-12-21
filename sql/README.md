# sql 脚本说明

全组共享的建库 / 建表 / 初始数据脚本。**顺序执行，不要跳步。**

| 文件 | 内容 | 何时跑 |
|---|---|---|
| `01_schema.sql` | 建库 `warehouse` + 17 张表 + 索引 | 第一次，或需要重置表结构时 |
| `02_init_data.sql` | 4 角色 / 4 账号 / 60 条菜单权限 / 6 类字典 / 1 条示例日志 | 建表后必跑（否则登录没权限） |
| `03_demo_data.sql` | 分类 / 供应商 / 商品 / 库存 / 入库单 / 出库单 / 流水 演示数据 | 联调、截图、写报告时跑 |

## 一、命令行导入（推荐）

```bash
# Windows PowerShell / CMD，在仓库根目录执行；把 mysql 换成你自己的客户端路径
mysql -uroot -p --default-character-set=utf8mb4 < sql/01_schema.sql
mysql -uroot -p --default-character-set=utf8mb4 < sql/02_init_data.sql
mysql -uroot -p --default-character-set=utf8mb4 < sql/03_demo_data.sql
```

> 本机 MySQL 8（3307 端口）示例：
> `E:\dev\mysql8\bin\mysql.exe --host=127.0.0.1 --port=3307 -uroot --default-character-set=utf8mb4 < sql/01_schema.sql`

## 二、Navicat / IDEA 导入

1. 连接本机 MySQL → 新建查询窗口 → 依次打开三个文件执行（注意先跑 `01`）。
2. 或在「运行 SQL 文件」里选文件，编码选 **UTF-8**。

## 三、注意

- `01_schema.sql` 开头是 `DROP DATABASE IF EXISTS warehouse;`，**重跑会清空整个库**，有自己造的数据先备份。
- 库字符集 `utf8mb4`，脚本里写 `utf8mb4_general_ci` 以兼容 MySQL 5.7/8.x；MySQL 8.0 建表时列默认用 `utf8mb4_0900_ai_ci`，两者混用不影响读写。
- 时间字段全为 `DATETIME`，由 Java 写入，没有自动时间戳默认值。
- 测试账号密码统一 `123456`：`admin`（超管）/ `keeper`（仓库管理员）/ `buyer`（采购员）/ `seller`（销售员）。

## 四、导入后自检

```sql
USE warehouse;
SELECT COUNT(*) FROM `menu`;        -- 60
SELECT COUNT(*) FROM `role_menu`;   -- 103
SELECT COUNT(*) FROM `dict_item`;   -- 19
SELECT COUNT(*) FROM `goods`;       -- 5（未跑 03 时为 0）
SELECT username, MD5(CONCAT(salt,'123456')) = password AS pwd_ok FROM `user`;  -- 全 1
SELECT r.role_code, COUNT(rm.menu_id) FROM `role` r
  LEFT JOIN role_menu rm ON r.id = rm.role_id GROUP BY r.role_code;  -- 60/12/19/12
```

## 五、改表规矩

- 表名、列名、索引名遵循 `docs/命名规范.md` §4；**改结构先改本目录脚本，再通知群里**。
- 改完 `01_schema.sql` 后自己本地重跑一遍能通过再提交，避免别人拉下来导入报错。