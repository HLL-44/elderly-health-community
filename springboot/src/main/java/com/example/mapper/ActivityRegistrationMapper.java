package com.example.mapper;

import com.example.entity.ActivityRegistration;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface ActivityRegistrationMapper {
    
    int insert(ActivityRegistration activityRegistration);
    
    int deleteById(Integer id);
    
    int updateById(ActivityRegistration activityRegistration);
    
    ActivityRegistration selectById(Integer id);
    
    List<ActivityRegistration> selectAll(ActivityRegistration activityRegistration);
} 