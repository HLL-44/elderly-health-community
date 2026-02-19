package com.example.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

@Data
public class HealthRecord {
    
    private Integer id;
    private Integer userId;
    private String userName;  // 用户名称
    private Integer bloodPressureHigh;
    private Integer bloodPressureLow;
    private BigDecimal bloodSugar;
    private Integer heartRate;
    private Date recordTime;
    private String note;
    
} 