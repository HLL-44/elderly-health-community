package com.example.entity;

import lombok.Data;
import java.util.Date;

@Data
public class Appointment {
    private Integer id;
    private Integer userId;
    private Integer orgId;
    private String serviceType;
    private Date appointmentTime;
    private Integer status;
    private Date createTime;
    private String description;
    
    // 关联查询字段
    private String userName;  // 用户名称
    private String orgName;  // 机构名称
} 