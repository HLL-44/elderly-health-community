package com.example.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

@Data
public class ServiceOrder {
    private Integer id;
    private Integer userId;
    private Integer orgId;
    private String serviceType;
    // 下单时间由数据库自动生成
    private Date orderTime;
    private Date serviceTime;
    private Integer status;
    private BigDecimal amount;
    private String address;
    private String note;
    
    // 关联查询字段
    private String userName;  // 用户名称
    private String orgName;  // 机构名称
} 