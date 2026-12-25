package com.tianshi.util;

import org.apache.ibatis.session.SqlSession;

/**
 * 事务模板：把多个 DAO 操作放进同一个 SqlSession，统一 commit / rollback。
 * <p>
 * 跨表业务（例如：新增单据的主表 + 多条明细）必须用它：
 * <pre>
 * Boolean ok = TransactionUtil.execute(session -&gt; {
 *     InboundOrderDao orderDao = session.getMapper(InboundOrderDao.class);
 *     InventoryDao inventoryDao = session.getMapper(InventoryDao.class);
 *     ...
 *     return true;
 * });
 * </pre>
 * 抛出任意异常都会回滚并把异常继续抛给上层（BaseServlet 转成 500 / BizException 的 code+msg）。
  * @author 徐培博（公共基础模块）
 */
public final class TransactionUtil {

    private TransactionUtil() {
    }

    @FunctionalInterface
    public interface Work<T> {
        T run(SqlSession session) throws Exception;
    }

    public static <T> T execute(Work<T> work) {
        SqlSession session = MybatisUtil.getSession();
        try {
            T result = work.run(session);
            session.commit();
            return result;
        } catch (RuntimeException e) {
            session.rollback();
            throw e;
        } catch (Exception e) {
            session.rollback();
            throw new IllegalStateException("事务执行失败: " + e.getMessage(), e);
        } finally {
            session.close();
        }
    }
}