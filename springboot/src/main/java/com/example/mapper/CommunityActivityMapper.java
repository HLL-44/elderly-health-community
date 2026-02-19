package com.example.mapper;

import com.example.entity.CommunityActivity;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface CommunityActivityMapper {
    
    int insert(CommunityActivity activity);
    
    int deleteById(Integer id);
    
    int updateById(CommunityActivity activity);
    
    CommunityActivity selectById(Integer id);
    
    List<CommunityActivity> selectAll(CommunityActivity activity);
} 