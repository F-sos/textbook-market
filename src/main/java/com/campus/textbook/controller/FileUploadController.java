package com.campus.textbook.controller;

import com.campus.textbook.common.Result;
import com.campus.textbook.config.FileStorageProperties;
import com.campus.textbook.util.FileUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

/**
 * 图片上传接口：AJAX 上传，返回可访问的 URL。
 */
@RestController
@RequestMapping("/upload")
public class FileUploadController {

    private final FileUtils fileUtils;

    public FileUploadController(FileUtils fileUtils) {
        this.fileUtils = fileUtils;
    }

    /**
     * 上传教材图片。
     *
     * @param file 上传的图片文件
     * @return Result{code,msg,data:{url,...}}
     */
    @PostMapping("/image")
    public Result<Map<String, String>> uploadImage(@RequestParam("file") MultipartFile file) {
        String url = fileUtils.save(file, "cover");
        Map<String, String> data = new HashMap<>();
        data.put("url", url);
        data.put("name", file.getOriginalFilename());
        return Result.ok(data);
    }

    /**
     * 上传头像图片。
     */
    @PostMapping("/avatar")
    public Result<Map<String, String>> uploadAvatar(@RequestParam("file") MultipartFile file) {
        String url = fileUtils.save(file, "avatar");
        Map<String, String> data = new HashMap<>();
        data.put("url", url);
        return Result.ok(data);
    }
}
