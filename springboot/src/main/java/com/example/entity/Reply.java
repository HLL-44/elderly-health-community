package com.example.entity;

import lombok.Data;
import java.util.Date;
import java.util.List;

@Data
public class Reply {
    private Integer id;
    private Integer postId;
    private Integer userId;
    private Integer parentId;
    private String content;
    private Date createTime;
    private Integer status;
    
    // 非数据库字段，用于显示
    private String userName;  // 回复人用户名
    private String avatar;   // 回复人头像
    private List<Reply> children;  // 子回复列表
} 