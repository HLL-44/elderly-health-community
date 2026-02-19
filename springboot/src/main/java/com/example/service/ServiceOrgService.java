package com.example.service;

import com.github.pagehelper.PageInfo;
import com.example.entity.ServiceOrg;
import java.util.List;

public interface ServiceOrgService {
    
    void add(ServiceOrg serviceOrg);
    
    void deleteById(Integer id);
    
    void deleteBatch(List<Integer> ids);
    
    void updateById(ServiceOrg serviceOrg);
    
    ServiceOrg selectById(Integer id);
    
    List<ServiceOrg> selectAll(ServiceOrg serviceOrg);
    
    PageInfo<ServiceOrg> selectPage(ServiceOrg serviceOrg, Integer pageNum, Integer pageSize);
} 