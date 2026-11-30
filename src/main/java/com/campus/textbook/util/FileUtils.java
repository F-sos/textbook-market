package com.campus.textbook.util;

import com.campus.textbook.common.BusinessException;
import com.campus.textbook.common.Result;
import com.campus.textbook.config.FileStorageProperties;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.UUID;

/**
 * 图片上传工具：校验、命名、落盘、删除、URL 生成。
 */
@Component
public class FileUtils {

    private static final DateTimeFormatter DATE_DIR = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final FileStorageProperties properties;

    public FileUtils(FileStorageProperties properties) {
        this.properties = properties;
    }

    /**
     * 保存上传的图片。
     *
     * @param file    上传文件
     * @param subDir  子目录，如 {@code cover} / {@code avatar}，可为 null
     * @return 可直接访问的相对 URL，例如 {@code /uploads/cover/20261022/xxx.jpg}
     */
    public String save(MultipartFile file, String subDir) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("请选择要上传的图片");
        }
        if (file.getSize() > properties.getMaxSize()) {
            throw new BusinessException("图片体积不能超过 " + (properties.getMaxSize() / 1024 / 1024) + "MB");
        }
        String original = file.getOriginalFilename();
        String ext = extractExtension(original);
        // SVG 不在白名单，避免 XSS 风险；课程项目用 jpg/png/webp/gif 更安全
        if (!isAllowed(ext)) {
            throw new BusinessException("只允许上传 " + String.join("、", properties.allowedTypeArray()) + " 格式的图片");
        }

        String datePart = LocalDate.now().format(DATE_DIR);
        String fileName = UUID.randomUUID().toString().replace("-", "") + "." + ext;

        Path dir = resolveDir(subDir);
        try {
            Files.createDirectories(dir);
            Path target = dir.resolve(datePart).resolve(fileName);
            Files.createDirectories(target.getParent());
            try (InputStream in = file.getInputStream()) {
                Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new BusinessException(Result.CODE_ERROR, "图片保存失败：" + e.getMessage());
        }

        StringBuilder url = new StringBuilder(properties.getUrlPrefix());
        if (StringUtils.hasText(subDir)) {
            url.append('/').append(subDir);
        }
        return url.append('/').append(datePart).append('/').append(fileName).toString();
    }

    /**
     * 删除已上传的文件。
     *
     * @param url 形如 {@code /uploads/cover/20261022/xxx.jpg} 的访问地址
     */
    public void delete(String url) {
        if (!StringUtils.hasText(url)) {
            return;
        }
        String prefix = properties.getUrlPrefix();
        if (!url.startsWith(prefix)) {
            return;
        }
        String relative = url.substring(prefix.length()).replace('\\', '/');
        Path base = resolveDir(null).toAbsolutePath().normalize();
        Path target = base.resolve(relative).normalize();
        // 防止路径穿越
        if (!target.startsWith(base)) {
            return;
        }
        try {
            Files.deleteIfExists(target);
        } catch (IOException ignored) {
            // 删除失败不影响主流程
        }
    }

    /** 取出扩展名（小写，不含点） */
    private String extractExtension(String originalFilename) {
        if (!StringUtils.hasText(originalFilename)) {
            return "";
        }
        int dot = originalFilename.lastIndexOf('.');
        if (dot < 0 || dot == originalFilename.length() - 1) {
            return "";
        }
        // 去除查询参数等（极少见）
        String ext = originalFilename.substring(dot + 1);
        int q = ext.indexOf('?');
        if (q >= 0) {
            ext = ext.substring(0, q);
        }
        int h = ext.indexOf('#');
        if (h >= 0) {
            ext = ext.substring(0, h);
        }
        return ext.toLowerCase(Locale.ROOT);
    }

    /** 扩展名是否在白名单内 */
    private boolean isAllowed(String ext) {
        if (!StringUtils.hasText(ext)) {
            return false;
        }
        for (String allowed : properties.allowedTypeArray()) {
            if (allowed.equalsIgnoreCase(ext)) {
                return true;
            }
        }
        return false;
    }

    /** 解析存储根目录 */
    private Path resolveDir(String subDir) {
        Path base = Paths.get(properties.getDir());
        if (!StringUtils.hasText(subDir)) {
            return base;
        }
        return base.resolve(subDir);
    }
}
