package com.example.entity;

import lombok.Data;
import java.util.Date;

@Data
public class HealthReport {
    private Integer id;
    private Integer userId;
    private String reportContent;
    private Date recordTime;
    private String note;
    
    // 关联查询用字段，不对应数据库字段
    private String userName;
} 