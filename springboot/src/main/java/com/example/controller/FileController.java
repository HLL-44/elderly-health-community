package com.example.controller;

import cn.hutool.core.util.StrUtil;
import com.example.common.Result;
import com.example.utils.OssUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 *  文件上传接口
 */
@RestController
@RequestMapping("/files")
public class FileController {

    @Autowired
    private OssUtil ossUtil;

    /**
     * 文件上传
     */
    @PostMapping("/upload")
    public Result upload(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return Result.error("请选择要上传的文件");
        }
        try {
            // 使用OSS工具类上传文件
            String url = ossUtil.uploadFile(file);
            System.out.println(file.getOriginalFilename() + "--上传成功");
            return Result.success(url);
        } catch (Exception e) {
            System.err.println(file.getOriginalFilename() + "--文件上传失败: " + e.getMessage());
            return Result.error("文件上传失败");
        }
    }

    /**
     * 获取文件 - 由于使用OSS，可直接通过URL访问文件，此方法可选择保留或删除
     */
    @GetMapping("/{flag}")
    public void avatarPath(@PathVariable String flag, HttpServletResponse response) {
        try {
            // 重定向到OSS的URL
            String url = "https://" + ossUtil.getBucketName() + "." + ossUtil.getEndpoint() + "/" + flag;
            response.sendRedirect(url);
        } catch (IOException e) {
            System.out.println("获取文件失败: " + e.getMessage());
        }
    }

    /**
     * 删除文件
     */
    @DeleteMapping("/{flag}")
    public Result delFile(@PathVariable String flag) {
        try {
            // 构建完整URL
            String url = "https://" + ossUtil.getBucketName() + "." + ossUtil.getEndpoint() + "/" + flag;
            ossUtil.deleteFile(url);
            return Result.success("删除文件成功");
        } catch (Exception e) {
            System.err.println("删除文件失败: " + e.getMessage());
            return Result.error("删除文件失败");
        }
    }
}
