package com.example.mapper;

import com.example.entity.ServiceOrder;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ServiceOrderMapper {
    
    int insert(ServiceOrder serviceOrder);
    
    int deleteById(Integer id);
    
    int updateById(ServiceOrder serviceOrder);
    
    ServiceOrder selectById(Integer id);
    
    List<ServiceOrder> selectAll(ServiceOrder serviceOrder);
} 