package com.example.service;

import com.example.entity.ActivityRegistration;
import com.github.pagehelper.PageInfo;
import java.util.List;

public interface ActivityRegistrationService {
    void add(ActivityRegistration activityRegistration);
    void deleteById(Integer id);
    void deleteBatch(List<Integer> ids);
    void updateById(ActivityRegistration activityRegistration);
    ActivityRegistration selectById(Integer id);
    List<ActivityRegistration> selectAll(ActivityRegistration activityRegistration);
    PageInfo<ActivityRegistration> selectPage(ActivityRegistration activityRegistration, Integer pageNum, Integer pageSize);
} 