package com.example.service.impl;

import com.example.entity.HealthRecord;
import com.example.mapper.HealthRecordMapper;
import com.example.service.HealthRecordService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class HealthRecordServiceImpl implements HealthRecordService {

    @Resource
    private HealthRecordMapper healthRecordMapper;

    @Override
    public void add(HealthRecord healthRecord) {
        healthRecordMapper.insert(healthRecord);
    }

    @Override
    public void deleteById(Integer id) {
        healthRecordMapper.deleteById(id);
    }

    @Override
    public void deleteBatch(List<Integer> ids) {
        for (Integer id : ids) {
            healthRecordMapper.deleteById(id);
        }
    }

    @Override
    public void updateById(HealthRecord healthRecord) {
        healthRecordMapper.updateById(healthRecord);
    }

    @Override
    public HealthRecord selectById(Integer id) {
        return healthRecordMapper.selectById(id);
    }

    @Override
    public List<HealthRecord> selectAll(HealthRecord healthRecord) {
        return healthRecordMapper.selectAll(healthRecord);
    }

    @Override
    public List<HealthRecord> selectByUserId(Integer userId) {
        return healthRecordMapper.selectByUserId(userId);
    }

    @Override
    public HealthRecord getLatestByUserId(Integer userId) {
        return healthRecordMapper.selectLatestByUserId(userId);
    }

    @Override
    public PageInfo<HealthRecord> selectPage(HealthRecord healthRecord, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<HealthRecord> list = healthRecordMapper.selectAll(healthRecord);
        return PageInfo.of(list);
    }
} 