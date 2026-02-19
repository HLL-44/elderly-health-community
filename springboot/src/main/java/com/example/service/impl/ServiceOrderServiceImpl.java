package com.example.service.impl;

import com.example.entity.ServiceOrder;
import com.example.mapper.ServiceOrderMapper;
import com.example.service.ServiceOrderService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ServiceOrderServiceImpl implements ServiceOrderService {

    @Resource
    private ServiceOrderMapper serviceOrderMapper;

    @Override
    public void add(ServiceOrder serviceOrder) {
        serviceOrderMapper.insert(serviceOrder);
    }

    @Override
    public void deleteById(Integer id) {
        serviceOrderMapper.deleteById(id);
    }

    @Override
    public void deleteBatch(List<Integer> ids) {
        for (Integer id : ids) {
            serviceOrderMapper.deleteById(id);
        }
    }

    @Override
    public void updateById(ServiceOrder serviceOrder) {
        serviceOrderMapper.updateById(serviceOrder);
    }

    @Override
    public ServiceOrder selectById(Integer id) {
        return serviceOrderMapper.selectById(id);
    }

    @Override
    public List<ServiceOrder> selectAll(ServiceOrder serviceOrder) {
        return serviceOrderMapper.selectAll(serviceOrder);
    }

    @Override
    public PageInfo<ServiceOrder> selectPage(ServiceOrder serviceOrder, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<ServiceOrder> list = serviceOrderMapper.selectAll(serviceOrder);
        return new PageInfo<>(list);
    }
} 