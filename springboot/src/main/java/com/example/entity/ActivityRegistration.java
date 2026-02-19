package com.example.entity;

import lombok.Data;
import java.util.Date;

@Data
public class ActivityRegistration {
    private Integer id;
    private Integer activityId;
    private Integer userId;
    private Date registerTime;
    private Integer status;
    
    // 关联查询字段
    private String userName;  // 用户名称
    private String activityTitle;  // 活动标题
} 