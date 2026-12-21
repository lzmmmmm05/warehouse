package com.tianshi.common;

import com.tianshi.entity.User;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.Collections;
import java.util.List;
import java.util.Set;

/**
 * 登录态读写。session key 见 docs/命名规范.md §3.4。
 */
public final class SessionUtil {

    public static final String SESSION_USER = "loginUser";
    public static final String SESSION_ROLES = "roleCodes";
    public static final String SESSION_PERMS = "perms";

    private SessionUtil() {
    }

    public static void login(HttpServletRequest req, User user, List<String> roleCodes, Set<String> perms) {
        HttpSession session = req.getSession(true);
        session.setAttribute(SESSION_USER, user);
        session.setAttribute(SESSION_ROLES, roleCodes);
        session.setAttribute(SESSION_PERMS, perms);
    }

    public static void logout(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }

    @SuppressWarnings("unchecked")
    public static User currentUser(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session == null ? null : (User) session.getAttribute(SESSION_USER);
    }

    @SuppressWarnings("unchecked")
    public static List<String> currentRoles(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) {
            return Collections.emptyList();
        }
        Object v = session.getAttribute(SESSION_ROLES);
        return v == null ? Collections.emptyList() : (List<String>) v;
    }

    @SuppressWarnings("unchecked")
    public static Set<String> currentPerms(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) {
            return Collections.emptySet();
        }
        Object v = session.getAttribute(SESSION_PERMS);
        return v == null ? Collections.emptySet() : (Set<String>) v;
    }

    public static boolean hasPerm(HttpServletRequest req, String perm) {
        return currentPerms(req).contains(perm);
    }
}