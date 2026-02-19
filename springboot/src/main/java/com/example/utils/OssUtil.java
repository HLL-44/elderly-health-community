package com.example.utils;

import com.aliyun.oss.OSS;
import com.aliyun.oss.model.OSSObject;
import com.aliyun.oss.model.ObjectMetadata;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.Date;
import java.util.UUID;

/**
 * 阿里云OSS工具类
 */
@Component
@Slf4j
public class OssUtil {

    @Autowired
    private OSS ossClient;

    @Getter
    @Value("${aliyun.oss.bucketName}")
    private String bucketName;

    @Getter
    @Value("${aliyun.oss.endpoint}")
    private String endpoint;

    /**
     * 上传文件到OSS
     * @param file 文件
     * @return 访问URL
     */
    public String uploadFile(MultipartFile file) {
        String originalFilename = file.getOriginalFilename();
        String suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
        // 生成唯一文件名
        String fileName = UUID.randomUUID().toString().replaceAll("-", "") + suffix;
        // 添加时间戳前缀
        String objectName = System.currentTimeMillis() + "-" + fileName;
        
        try {
            InputStream inputStream = file.getInputStream();
            ObjectMetadata metadata = new ObjectMetadata();
            metadata.setContentLength(file.getSize());
            metadata.setContentType(file.getContentType());
            
            // 上传文件
            ossClient.putObject(bucketName, objectName, inputStream, metadata);
            
            // 设置URL过期时间为10年
            Date expiration = new Date(System.currentTimeMillis() + 10 * 365 * 24 * 60 * 60 * 1000L);
            URL url = ossClient.generatePresignedUrl(bucketName, objectName, expiration);
            
            log.info("文件上传成功：{}", objectName);
            // 返回不带参数的URL
            return url.toString().split("\\?")[0];
        } catch (IOException e) {
            log.error("文件上传失败：{}", e.getMessage());
            throw new RuntimeException("文件上传失败");
        }
    }

    /**
     * 删除OSS文件
     * @param url 文件URL
     */
    public void deleteFile(String url) {
        try {
            // 从URL中提取文件名
            String objectName = url.substring(url.indexOf(bucketName) + bucketName.length() + 1);
            if(objectName.contains("?")) {
                objectName = objectName.split("\\?")[0];
            }
            ossClient.deleteObject(bucketName, objectName);
            log.info("文件删除成功：{}", objectName);
        } catch (Exception e) {
            log.error("文件删除失败：{}", e.getMessage());
        }
    }

    /**
     * 从URL获取文件名
     * @param url 文件URL
     * @return 文件名
     */
    public String getFileNameFromUrl(String url) {
        String objectName = url.substring(url.indexOf(bucketName) + bucketName.length() + 1);
        if(objectName.contains("?")) {
            objectName = objectName.split("\\?")[0];
        }
        return objectName;
    }
}
