package com.example.mapper;

import com.example.entity.HealthReport;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface HealthReportMapper {
    int insert(HealthReport report);

    @Select("SELECT * FROM health_report WHERE user_id = #{userId} ORDER BY record_time DESC LIMIT 1")
    HealthReport selectLatestByUserId(Integer userId);

    @Select("SELECT * FROM health_report WHERE user_id = #{userId} ORDER BY record_time DESC")
    List<HealthReport> selectByUserId(Integer userId);

    /**
     * 查询健康报告列表
     */
    List<HealthReport> selectList(@Param("healthReport") HealthReport healthReport);
} 