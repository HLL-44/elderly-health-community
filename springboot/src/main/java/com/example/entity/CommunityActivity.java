package com.example.entity;

import lombok.Data;
import java.util.Date;

@Data
public class CommunityActivity {
    
    private Integer id;
    private Integer adminId;
    private String adminName;  // 管理员名称
    private String title;
    private String content;
    private String cover;
    private Date startTime;
    private Date endTime;
    private String location;
    private Integer status;
    
} 