package com.example.service;

import com.example.entity.HealthRecord;
import com.github.pagehelper.PageInfo;
import java.util.List;

public interface HealthRecordService {
    
    void add(HealthRecord healthRecord);
    
    void deleteById(Integer id);
    
    void deleteBatch(List<Integer> ids);
    
    void updateById(HealthRecord healthRecord);
    
    HealthRecord selectById(Integer id);
    
    List<HealthRecord> selectAll(HealthRecord healthRecord);
    
    List<HealthRecord> selectByUserId(Integer userId);
    
    /**
     * 获取用户最新的健康记录
     * @param userId 用户ID
     * @return 最新的健康记录
     */
    HealthRecord getLatestByUserId(Integer userId);
    
    PageInfo<HealthRecord> selectPage(HealthRecord healthRecord, Integer pageNum, Integer pageSize);
} 