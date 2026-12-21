package com.tianshi.test;

import com.tianshi.util.OrderNoUtil;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** 单据号生成：RK/CK + yyyyMMdd + 4 位流水 */
public class OrderNoUtilTest {

    @Test
    public void firstOfDay() {
        String no = OrderNoUtil.next("RK", null);
        assertEquals("RK" + OrderNoUtil.today() + "0001", no);
    }

    @Test
    public void increments() {
        String head = "CK" + OrderNoUtil.today();
        assertEquals(head + "0007", OrderNoUtil.next("CK", head + "0006"));
    }

    @Test
    public void ignoresOtherDayOrOtherPrefix() {
        String head = "RK" + OrderNoUtil.today();
        assertEquals(head + "0001", OrderNoUtil.next("RK", "RK202001010099"));
        assertEquals(head + "0001", OrderNoUtil.next("RK", "CK" + OrderNoUtil.today() + "0099"));
    }

    @Test
    public void todayIsEightDigits() {
        assertTrue(OrderNoUtil.today().matches("^\\d{8}$"));
    }
}