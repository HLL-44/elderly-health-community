package com.example.controller;

import com.example.common.Result;
import com.example.service.EmailService;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;

@RestController
@RequestMapping("/emergency")
public class EmergencyController {
    
    @Resource
    private EmailService emailService;
    
    @PostMapping("/help")
    public Result sendEmergencyHelp(@RequestBody EmergencyRequest request) {
        try {
            emailService.sendEmergencyEmail(
                request.getUserName(),
                request.getPhone(),
                request.getAddress(),
                request.getDescription()
            );
            return Result.success();
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("发送求助邮件失败");
        }
    }
    
    public static class EmergencyRequest {
        private String userName;
        private String phone;
        private String address;
        private String description;
        
        // Getters and setters
        public String getUserName() {
            return userName;
        }
        
        public void setUserName(String userName) {
            this.userName = userName;
        }
        
        public String getPhone() {
            return phone;
        }
        
        public void setPhone(String phone) {
            this.phone = phone;
        }
        
        public String getAddress() {
            return address;
        }
        
        public void setAddress(String address) {
            this.address = address;
        }
        
        public String getDescription() {
            return description;
        }
        
        public void setDescription(String description) {
            this.description = description;
        }
    }
} 