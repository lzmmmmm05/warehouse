package com.tianshi.common;

import com.tianshi.entity.User;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

/**
 * 登录态读写（简化版：只保存当前登录用户，不做角色/权限码）。
  * @author 徐培博（公共基础模块）
 */
public final class SessionUtil {

    public static final String SESSION_USER = "loginUser";

    private SessionUtil() {
    }

    public static void login(HttpServletRequest req, User user) {
        HttpSession session = req.getSession(true);
        session.setAttribute(SESSION_USER, user);
    }

    public static void logout(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }

    public static User currentUser(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session == null ? null : (User) session.getAttribute(SESSION_USER);
    }
}
