package com.example.entity;

import lombok.Data;
import java.util.Date;
import java.util.List;

@Data
public class Post {
    private Integer id;
    private Integer userId;
    private String title;
    private String content;
    private Date createTime;
    private Date updateTime;
    private Integer replyCount;
    private Integer status;
    
    // 非数据库字段，用于显示
    private String userName;  // 发帖人用户名
    private String avatar;   // 发帖人头像
    private List<Reply> replies;  // 回复列表
} 