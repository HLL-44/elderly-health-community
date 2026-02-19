package com.example.service.impl;

import com.example.entity.ActivityRegistration;
import com.example.mapper.ActivityRegistrationMapper;
import com.example.service.ActivityRegistrationService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class ActivityRegistrationServiceImpl implements ActivityRegistrationService {

    @Resource
    private ActivityRegistrationMapper activityRegistrationMapper;

    @Override
    public void add(ActivityRegistration activityRegistration) {
        // 设置默认值
        if (activityRegistration.getStatus() == null) {
            activityRegistration.setStatus(1); // 默认已报名状态
        }
        if (activityRegistration.getRegisterTime() == null) {
            activityRegistration.setRegisterTime(new Date()); // 设置当前时间为报名时间
        }
        activityRegistrationMapper.insert(activityRegistration);
    }

    @Override
    public void deleteById(Integer id) {
        activityRegistrationMapper.deleteById(id);
    }

    @Override
    public void deleteBatch(List<Integer> ids) {
        for (Integer id : ids) {
            activityRegistrationMapper.deleteById(id);
        }
    }

    @Override
    public void updateById(ActivityRegistration activityRegistration) {
        activityRegistrationMapper.updateById(activityRegistration);
    }

    @Override
    public ActivityRegistration selectById(Integer id) {
        return activityRegistrationMapper.selectById(id);
    }

    @Override
    public List<ActivityRegistration> selectAll(ActivityRegistration activityRegistration) {
        return activityRegistrationMapper.selectAll(activityRegistration);
    }

    @Override
    public PageInfo<ActivityRegistration> selectPage(ActivityRegistration activityRegistration, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<ActivityRegistration> list = activityRegistrationMapper.selectAll(activityRegistration);
        return new PageInfo<>(list);
    }
} 