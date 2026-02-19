package com.example.service;

import com.example.entity.CommunityActivity;
import com.github.pagehelper.PageInfo;
import java.util.List;

public interface CommunityActivityService {
    
    void add(CommunityActivity activity);
    
    void deleteById(Integer id);
    
    void deleteBatch(List<Integer> ids);
    
    void updateById(CommunityActivity activity);
    
    CommunityActivity selectById(Integer id);
    
    List<CommunityActivity> selectAll(CommunityActivity activity);
    
    PageInfo<CommunityActivity> selectPage(CommunityActivity activity, Integer pageNum, Integer pageSize);
} 