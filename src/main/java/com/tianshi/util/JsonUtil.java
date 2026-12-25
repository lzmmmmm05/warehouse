package com.tianshi.util;

import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Date;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 极简 JSON 工具（项目未引入 Jackson，保持 pom 不变）。
 * <p>
 * 支持：Map / Collection / 数组 / 字符串 / 数字 / 布尔 / 日期 / 普通 POJO（走 getter）。
 * 约定：BigDecimal 输出为字符串（金额避免前端浮点误差），见 docs/命名规范.md §3.2。
  * @author 徐培博（公共基础模块）
 */
public final class JsonUtil {

    /** 永不输出的敏感字段（避免 password/salt 泄漏到前端） */
    private static final Set<String> SENSITIVE = new HashSet<>(Arrays.asList("password", "salt"));

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private JsonUtil() {
    }

    // ---------------------------------------------------------------- 序列化

    public static String toJson(Object o) {
        StringBuilder sb = new StringBuilder();
        write(sb, o);
        return sb.toString();
    }

    private static void write(StringBuilder sb, Object o) {
        if (o == null) {
            sb.append("null");
        } else if (o instanceof String || o instanceof Character) {
            quote(sb, String.valueOf(o));
        } else if (o instanceof Boolean) {
            sb.append(o);
        } else if (o instanceof BigDecimal) {
            quote(sb, ((BigDecimal) o).toPlainString());
        } else if (o instanceof Number) {
            sb.append(o);
        } else if (o instanceof LocalDateTime) {
            quote(sb, ((LocalDateTime) o).format(DATE_TIME));
        } else if (o instanceof LocalDate) {
            quote(sb, ((LocalDate) o).format(DATE));
        } else if (o instanceof Date) {
            quote(sb, new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format((Date) o));
        } else if (o instanceof Map) {
            writeMap(sb, (Map<?, ?>) o);
        } else if (o instanceof Collection) {
            writeCollection(sb, (Collection<?>) o);
        } else if (o.getClass().isArray()) {
            writeCollection(sb, Arrays.asList((Object[]) o));
        } else {
            writeBean(sb, o);
        }
    }

    private static void writeMap(StringBuilder sb, Map<?, ?> map) {
        sb.append('{');
        boolean first = true;
        for (Map.Entry<?, ?> e : map.entrySet()) {
            if (!first) {
                sb.append(',');
            }
            first = false;
            quote(sb, String.valueOf(e.getKey()));
            sb.append(':');
            write(sb, e.getValue());
        }
        sb.append('}');
    }

    private static void writeCollection(StringBuilder sb, Collection<?> list) {
        sb.append('[');
        boolean first = true;
        for (Object o : list) {
            if (!first) {
                sb.append(',');
            }
            first = false;
            write(sb, o);
        }
        sb.append(']');
    }

    private static void writeBean(StringBuilder sb, Object bean) {
        Map<String, Object> props = new LinkedHashMap<>();
        for (Method m : bean.getClass().getMethods()) {
            String name = propertyName(m);
            if (name == null || SENSITIVE.contains(name)) {
                continue;
            }
            try {
                props.put(name, m.invoke(bean));
            } catch (Exception ignore) {
                // getter 抛异常时跳过该字段
            }
        }
        writeMap(sb, props);
    }

    private static String propertyName(Method m) {
        if (m.getParameterCount() != 0 || m.getDeclaringClass() == Object.class) {
            return null;
        }
        String n = m.getName();
        if (n.startsWith("get") && n.length() > 3) {
            return decapitalize(n.substring(3));
        }
        if (n.startsWith("is") && n.length() > 2
                && (m.getReturnType() == boolean.class || m.getReturnType() == Boolean.class)) {
            return decapitalize(n.substring(2));
        }
        return null;
    }

    private static String decapitalize(String s) {
        return Character.toLowerCase(s.charAt(0)) + s.substring(1);
    }

    private static void quote(StringBuilder sb, String s) {
        sb.append('"');
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"':
                    sb.append("\\\"");
                    break;
                case '\\':
                    sb.append("\\\\");
                    break;
                case '\n':
                    sb.append("\\n");
                    break;
                case '\r':
                    sb.append("\\r");
                    break;
                case '\t':
                    sb.append("\\t");
                    break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
            }
        }
        sb.append('"');
    }

    // ---------------------------------------------------------------- 反序列化（仅扁平对象，够登录/注册用）

    /**
     * 解析扁平 JSON 对象：{"username":"user","password":"123456"} → Map&lt;String,Object&gt;。
     * 支持字符串/数字/布尔/null；嵌套对象与数组按原始文本返回，本项目接口不用。
     */
    public static Map<String, Object> parseObject(String json) {
        Map<String, Object> map = new LinkedHashMap<>();
        if (json == null) {
            return map;
        }
        String s = json.trim();
        if (s.isEmpty() || s.charAt(0) != '{') {
            return map;
        }
        int i = 1;
        int n = s.length();
        while (i < n) {
            while (i < n && Character.isWhitespace(s.charAt(i))) {
                i++;
            }
            if (i < n && s.charAt(i) == '}') {
                break;
            }
            if (i < n && s.charAt(i) == ',') {
                i++;
                continue;
            }
            if (i >= n || s.charAt(i) != '"') {
                break;
            }
            StringBuilder key = new StringBuilder();
            i = readString(s, i, key);
            while (i < n && s.charAt(i) != ':') {
                i++;
            }
            i++;
            while (i < n && Character.isWhitespace(s.charAt(i))) {
                i++;
            }
            if (i >= n) {
                break;
            }
            char c = s.charAt(i);
            if (c == '"') {
                StringBuilder val = new StringBuilder();
                i = readString(s, i, val);
                map.put(key.toString(), val.toString());
            } else if (c == '{' || c == '[') {
                int depth = 0;
                int start = i;
                while (i < n) {
                    char ch = s.charAt(i);
                    if (ch == '{' || ch == '[') {
                        depth++;
                    } else if (ch == '}' || ch == ']') {
                        depth--;
                        if (depth == 0) {
                            i++;
                            break;
                        }
                    }
                    i++;
                }
                map.put(key.toString(), s.substring(start, i));
            } else {
                int start = i;
                while (i < n && s.charAt(i) != ',' && s.charAt(i) != '}') {
                    i++;
                }
                String raw = s.substring(start, i).trim();
                if ("null".equals(raw)) {
                    map.put(key.toString(), null);
                } else if ("true".equals(raw) || "false".equals(raw)) {
                    map.put(key.toString(), Boolean.valueOf(raw));
                } else {
                    map.put(key.toString(), raw);
                }
            }
        }
        return map;
    }

    // ---------------------------------------------------------------- 数组解析（用于单据明细 items）

    /**
     * 解析「扁平对象数组」：[{...},{...}] → List&lt;Map&gt;，每个元素交给 {@link #parseObject(String)}。
     * 元素内部只支持基本类型字段（本项目的 items 够用）。
     */
    public static List<Map<String, Object>> parseArray(String json) {
        List<Map<String, Object>> list = new ArrayList<>();
        if (json == null) {
            return list;
        }
        String s = json.trim();
        if (s.isEmpty() || s.charAt(0) != '[') {
            return list;
        }
        int i = 1;
        int n = s.length();
        while (i < n) {
            while (i < n && (Character.isWhitespace(s.charAt(i)) || s.charAt(i) == ',')) {
                i++;
            }
            if (i >= n || s.charAt(i) == ']') {
                break;
            }
            if (s.charAt(i) != '{') {
                while (i < n && s.charAt(i) != ',' && s.charAt(i) != ']') {
                    i++;
                }
                continue;
            }
            int depth = 0;
            int start = i;
            boolean inStr = false;
            while (i < n) {
                char ch = s.charAt(i);
                if (ch == '"' && (i == 0 || s.charAt(i - 1) != '\\')) {
                    inStr = !inStr;
                } else if (!inStr) {
                    if (ch == '{') {
                        depth++;
                    } else if (ch == '}') {
                        depth--;
                        if (depth == 0) {
                            i++;
                            break;
                        }
                    }
                }
                i++;
            }
            list.add(parseObject(s.substring(start, i)));
        }
        return list;
    }

    private static int readString(String s, int i, StringBuilder out) {
        i++; // 跳过起始引号
        while (i < s.length()) {
            char c = s.charAt(i);
            if (c == '\\' && i + 1 < s.length()) {
                char nx = s.charAt(i + 1);
                switch (nx) {
                    case 'n':
                        out.append('\n');
                        break;
                    case 'r':
                        out.append('\r');
                        break;
                    case 't':
                        out.append('\t');
                        break;
                    case 'u':
                        if (i + 5 < s.length()) {
                            out.append((char) Integer.parseInt(s.substring(i + 2, i + 6), 16));
                            i += 4;
                        }
                        break;
                    default:
                        out.append(nx);
                }
                i += 2;
            } else if (c == '"') {
                return i + 1;
            } else {
                out.append(c);
                i++;
            }
        }
        return i;
    }
}