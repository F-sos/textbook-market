package com.campus.textbook.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 文件存储配置，对应 application.yml 中的 {@code file.storage.*}。
 */
@Component
@ConfigurationProperties(prefix = "file.storage")
public class FileStorageProperties {

    /** 图片物理存放目录 */
    private String dir = "./uploads";

    /** 对外访问 URL 前缀 */
    private String urlPrefix = "/uploads";

    /** 允许的扩展名，逗号分隔 */
    private String allowedTypes = "jpg,jpeg,png,gif,webp";

    /** 单文件最大字节数 */
    private long maxSize = 2L * 1024 * 1024;

    public String getDir() {
        return dir;
    }

    public void setDir(String dir) {
        this.dir = dir;
    }

    public String getUrlPrefix() {
        return urlPrefix;
    }

    public void setUrlPrefix(String urlPrefix) {
        this.urlPrefix = urlPrefix;
    }

    public String getAllowedTypes() {
        return allowedTypes;
    }

    public void setAllowedTypes(String allowedTypes) {
        this.allowedTypes = allowedTypes;
    }

    public long getMaxSize() {
        return maxSize;
    }

    public void setMaxSize(long maxSize) {
        this.maxSize = maxSize;
    }

    /** 解析后的扩展名白名单（小写，不含点） */
    public String[] allowedTypeArray() {
        if (allowedTypes == null || allowedTypes.isBlank()) {
            return new String[0];
        }
        return java.util.Arrays.stream(allowedTypes.split(","))
                .map(s -> s.trim().toLowerCase())
                .filter(s -> !s.isEmpty())
                .toArray(String[]::new);
    }
}
