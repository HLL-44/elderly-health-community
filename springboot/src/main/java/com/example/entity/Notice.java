package com.example.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Notice {
    
    private Integer id;
    private Integer adminId;
    private String adminName;  // 通过关联查询获取
    private String title;
    private String content;
    private LocalDateTime createTime;
    
} 