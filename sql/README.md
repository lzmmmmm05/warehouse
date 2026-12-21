# sql 脚本说明（精简版）

按顺序执行，不要跳步。

| 文件 | 内容 |
|---|---|
| `01_schema.sql` | 建库 `warehouse` + 7 张表（user / goods / 入库单+明细 / 出库单+明细 / oper_log） |
| `02_init_data.sql` | 1 个测试账号 `admin / 123456` |
| `03_demo_data.sql` | 5 个商品 + 2 张入库单 + 1 张出库单演示数据 |

## 导入

```bash
mysql -uroot -p --default-character-set=utf8mb4 < sql/01_schema.sql
mysql -uroot -p --default-character-set=utf8mb4 < sql/02_init_data.sql
mysql -uroot -p --default-character-set=utf8mb4 < sql/03_demo_data.sql
```

也可以用 Navicat / IDEA 依次打开三个文件执行，编码选 UTF-8。

## 注意

- `01_schema.sql` 开头有 `DROP DATABASE IF EXISTS warehouse;`，**重跑会清空整个库**。
- 没有库存表、没有库存流水表：库存查看 = 入库明细合计 − 出库明细合计（单据创建即生效，不再有审核流程）。
- 导入后自检：

```sql
USE warehouse;
SHOW TABLES;                     -- 7 张
SELECT COUNT(*) FROM goods;      -- 5（跑了 03 才有）
SELECT * FROM inbound_order;
```
