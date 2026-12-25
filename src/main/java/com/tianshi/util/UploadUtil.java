package com.tianshi.util;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.Part;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.UUID;

/**
 * 文件上传（商品图片等）。
 * <p>
 * Servlet 上必须加：{@code @MultipartConfig(maxFileSize = 5 * 1024 * 1024)}
 * <pre>
 * &#64;WebServlet("/api/goods/*")
 * &#64;MultipartConfig(maxFileSize = 5 * 1024 * 1024)
 * public class GoodsServlet extends BaseServlet { ... }
 *
 * // 保存并返回可访问的相对路径
 * String url = UploadUtil.save(req, "file", "goods");   // → /upload/goods/xxxx.png
 * </pre>
 * 只允许 jpg/jpeg/png/gif/webp，单文件上限 5MB，文件名用 UUID 防止覆盖与路径穿越。
  * @author 徐培博（公共基础模块）
 */
public final class UploadUtil {

    private static final String[] ALLOWED = {"jpg", "jpeg", "png", "gif", "webp"};
    private static final long MAX_SIZE = 5L * 1024 * 1024;

    private UploadUtil() {
    }

    /**
     * @param req      当前请求（Servlet 需标注 @MultipartConfig）
     * @param partName 表单文件字段名，如 "file"
     * @param subDir   业务子目录，如 "goods"
     * @return 可访问的相对路径，如 /upload/goods/3f2a....png
     */
    public static String save(HttpServletRequest req, String partName, String subDir) {
        try {
            Part part = req.getPart(partName);
            if (part == null || part.getSize() == 0) {
                throw new IllegalArgumentException("没有选择文件");
            }
            if (part.getSize() > MAX_SIZE) {
                throw new IllegalArgumentException("文件超过 5MB 限制");
            }
            String submitted = part.getSubmittedFileName();
            String ext = extension(submitted);
            if (!isAllowed(ext)) {
                throw new IllegalArgumentException("只允许上传 jpg/jpeg/png/gif/webp");
            }

            String dir = subDir == null || subDir.isEmpty() ? "common" : subDir.replaceAll("[^A-Za-z0-9_-]", "");
            String fileName = UUID.randomUUID().toString().replace("-", "") + "." + ext;

            String realDirPath = req.getServletContext().getRealPath("/upload/" + dir);
            if (realDirPath == null) {
                throw new IllegalStateException("部署方式不支持写入 webapp 目录（war 未解压）");
            }
            File dirFile = new File(realDirPath);
            if (!dirFile.exists() && !dirFile.mkdirs()) {
                throw new IllegalStateException("创建上传目录失败: " + realDirPath);
            }
            File target = new File(dirFile, fileName);
            try (InputStream in = part.getInputStream()) {
                Files.copy(in, target.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
            return "/upload/" + dir + "/" + fileName;
        } catch (IOException | javax.servlet.ServletException e) {
            throw new IllegalStateException("文件保存失败: " + e.getMessage(), e);
        }
    }

    private static String extension(String fileName) {
        if (fileName == null) {
            return "";
        }
        int dot = fileName.lastIndexOf('.');
        return dot < 0 ? "" : fileName.substring(dot + 1).toLowerCase(Locale.ROOT);
    }

    private static boolean isAllowed(String ext) {
        for (String a : ALLOWED) {
            if (a.equals(ext)) {
                return true;
            }
        }
        return false;
    }
}