package com.example.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
    
    @Autowired
    private JavaMailSender mailSender;
    
    @Value("${spring.mail.username}")
    private String fromEmail;
    
    public void sendEmergencyEmail(String userName, String phone, String address, String description) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(fromEmail);  // 发送给配置文件中的邮箱
        message.setSubject("紧急求助通知");
        
        // 构建邮件内容
        String content = String.format(
            "收到紧急求助！\n\n" +
            "求助人: %s\n" +
            "联系电话: %s\n" +
            "地址: %s\n" +
            "详细说明: %s\n\n" +
            "请尽快处理！",
            userName, phone, address, description
        );
        
        message.setText(content);
        mailSender.send(message);
    }
} 