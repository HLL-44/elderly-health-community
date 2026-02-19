package com.example.service;

import com.example.entity.ServiceOrder;
import com.github.pagehelper.PageInfo;
import java.util.List;

public interface ServiceOrderService {
    void add(ServiceOrder serviceOrder);
    void deleteById(Integer id);
    void deleteBatch(List<Integer> ids);
    void updateById(ServiceOrder serviceOrder);
    ServiceOrder selectById(Integer id);
    List<ServiceOrder> selectAll(ServiceOrder serviceOrder);
    PageInfo<ServiceOrder> selectPage(ServiceOrder serviceOrder, Integer pageNum, Integer pageSize);
} 