package com.tianshi.test;

import com.tianshi.util.PasswordUtil;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * 密码算法单元测试：必须与 sql/02_init_data.sql 里的初始账号一致，
 * 否则 test/123456 登录不上。
 */
public class PasswordUtilTest {

    /** sql/02_init_data.sql 中 test 的盐 */
    private static final String TEST_SALT = "3f9a1c7b5d2e48a691b0c3d5e7f20814";
    /** sql/02_init_data.sql 中 test 的 password 列 */
    private static final String TEST_PASSWORD = "e85f225e62d65bba4f03e6aaf7dd7c9c";

    @Test
    public void seedPasswordMatchesInitScript() {
        assertEquals(TEST_PASSWORD, PasswordUtil.encrypt("123456", TEST_SALT));
    }

    @Test
    public void matchesWorks() {
        assertTrue(PasswordUtil.matches("123456", TEST_SALT, TEST_PASSWORD));
        assertFalse(PasswordUtil.matches("1234567", TEST_SALT, TEST_PASSWORD));
    }

    @Test
    public void saltIs32HexAndRandom() {
        String s1 = PasswordUtil.randomSalt();
        String s2 = PasswordUtil.randomSalt();
        assertEquals(32, s1.length());
        assertTrue(s1.matches("^[0-9a-f]{32}$"));
        assertFalse(s1.equals(s2));
    }

    @Test
    public void encryptIsDeterministic() {
        String salt = PasswordUtil.randomSalt();
        assertEquals(PasswordUtil.encrypt("abc123", salt), PasswordUtil.encrypt("abc123", salt));
        assertEquals(32, PasswordUtil.encrypt("abc123", salt).length());
    }
}