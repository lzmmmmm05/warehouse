package com.tianshi.util;

import com.tianshi.dao.OperLogDao;
import com.tianshi.entity.OperLog;
import com.tianshi.entity.User;
import com.tianshi.common.SessionUtil;
import org.apache.ibatis.session.SqlSession;

import javax.servlet.http.HttpServletRequest;
import java.util.Date;

/**
 * 操作日志工具（docs/命名规范.md §10）。
 * <p>
 * 组员在写操作成功后调用：
 * <pre>
 * LogUtil.record(req, "goods", "新增");
 * </pre>
 * module 取 URL 模块名（goods / inbound / inventory ...），operation 用中文动作。
 * 日志写失败不影响主业务，内部吞异常并打印。
  * @author 徐培博（公共基础模块）
 */
public final class LogUtil {

    private LogUtil() {
    }

    public static void record(HttpServletRequest req, String module, String operation) {
        try {
            User user = SessionUtil.currentUser(req);
            String username = user == null ? null : user.getUsername();

            OperLog log = new OperLog();
            log.setUsername(username);
            log.setModule(module);
            log.setOperation(operation);
            log.setIp(clientIp(req));
            log.setCreateTime(new Date());

            try (SqlSession session = MybatisUtil.getSession(true)) {
                session.getMapper(OperLogDao.class).insert(log);
            }
        } catch (Exception e) {
            // 日志不能影响业务主流程
            System.err.println("记录操作日志失败: " + module + "/" + operation + " - " + e.getMessage());
        }
    }

    /** 取真实客户端 IP（兼容 Nginx 代理） */
    public static String clientIp(HttpServletRequest req) {
        String ip = req.getHeader("X-Forwarded-For");
        if (ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
            int comma = ip.indexOf(',');
            return comma > 0 ? ip.substring(0, comma).trim() : ip.trim();
        }
        ip = req.getHeader("X-Real-IP");
        if (ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
            return ip.trim();
        }
        return req.getRemoteAddr();
    }
}