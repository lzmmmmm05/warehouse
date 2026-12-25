package com.tianshi.util;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 单据号生成：前缀 + yyyyMMdd + 4 位当日流水。
 * <p>
 * 入库单 RK202612210001、出库单 CK202612210001（docs/命名规范.md §8）。
 * <p>
 * 用法（在 Service 里，同一事务内先取当日最大号再生成）：
 * <pre>
 * String maxNo = inboundDao.selectMaxOrderNo(prefix + today()); // 可为 null
 * String orderNo = OrderNoUtil.next("RK", maxNo);
 * </pre>
 * 对应 SQL：SELECT MAX(order_no) FROM inbound_order
 *          WHERE order_no LIKE CONCAT('RK', #{date}, '%')
  * @author 徐培博（公共基础模块）
 */
public final class OrderNoUtil {

    private static final int SEQ_LEN = 4;
    private static final int MAX_SEQ = 9999;

    private OrderNoUtil() {
    }

    /** 当天日期串 yyyyMMdd */
    public static String today() {
        return new SimpleDateFormat("yyyyMMdd").format(new Date());
    }

    /**
     * 生成下一个单据号。
     *
     * @param prefix     单据前缀，如 "RK" / "CK"
     * @param maxOrderNo 当日已有的最大单据号，没有则传 null
     */
    public static String next(String prefix, String maxOrderNo) {
        if (prefix == null || prefix.isEmpty()) {
            throw new IllegalArgumentException("单据前缀不能为空");
        }
        String head = prefix + today();
        int seq = 1;
        if (maxOrderNo != null && maxOrderNo.startsWith(head)) {
            String tail = maxOrderNo.substring(head.length());
            try {
                seq = Integer.parseInt(tail) + 1;
            } catch (NumberFormatException e) {
                throw new IllegalStateException("单据号格式不正确: " + maxOrderNo);
            }
        }
        if (seq > MAX_SEQ) {
            throw new IllegalStateException("当日 " + prefix + " 单据流水已用尽（上限 " + MAX_SEQ + "）");
        }
        return head + String.format("%0" + SEQ_LEN + "d", seq);
    }
}