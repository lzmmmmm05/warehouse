package com.tianshi.util;

import org.apache.ibatis.io.Resources;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.session.SqlSessionFactoryBuilder;

import java.io.IOException;
import java.io.InputStream;

/**
 * MyBatis 单例工厂：从 classpath 读取 sqlMapConfig.xml（README §四.6）。
 * <p>
 * 用法：SqlSession session = MybatisUtil.getSession();
 *       try { ...; session.commit(); } finally { session.close(); }
  * @author 徐培博（公共基础模块）
 */
public final class MybatisUtil {

    private static final SqlSessionFactory FACTORY;

    static {
        try (InputStream in = Resources.getResourceAsStream("sqlMapConfig.xml")) {
            FACTORY = new SqlSessionFactoryBuilder().build(in);
        } catch (IOException e) {
            throw new ExceptionInInitializerError("加载 sqlMapConfig.xml 失败: " + e.getMessage());
        }
    }

    private MybatisUtil() {
    }

    public static SqlSession getSession() {
        return FACTORY.openSession();
    }

    public static SqlSession getSession(boolean autoCommit) {
        return FACTORY.openSession(autoCommit);
    }

    public static SqlSessionFactory getFactory() {
        return FACTORY;
    }
}