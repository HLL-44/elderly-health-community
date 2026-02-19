package com.example.mapper;

import com.example.entity.HealthRecord;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface HealthRecordMapper {
    
    int insert(HealthRecord healthRecord);
    
    int deleteById(Integer id);
    
    int updateById(HealthRecord healthRecord);
    
    HealthRecord selectById(Integer id);
    
    List<HealthRecord> selectAll(HealthRecord healthRecord);

    List<HealthRecord> selectByUserId(Integer userId);

    /**
     * 查询用户最新的健康记录
     * @param userId 用户ID
     * @return 最新的健康记录
     */
    HealthRecord selectLatestByUserId(Integer userId);
} 