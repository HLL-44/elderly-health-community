package com.example.mapper;

import com.example.entity.ServiceOrg;
import java.util.List;

public interface ServiceOrgMapper {
    
    void insert(ServiceOrg serviceOrg);
    
    void deleteById(Integer id);
    
    void updateById(ServiceOrg serviceOrg);
    
    ServiceOrg selectById(Integer id);
    
    List<ServiceOrg> selectAll(ServiceOrg serviceOrg);
} 