package com.example.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.example.entity.ServiceOrg;
import com.example.mapper.ServiceOrgMapper;
import com.example.service.ServiceOrgService;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.List;

@Service
public class ServiceOrgServiceImpl implements ServiceOrgService {

    @Resource
    private ServiceOrgMapper serviceOrgMapper;

    @Override
    public void add(ServiceOrg serviceOrg) {
        serviceOrgMapper.insert(serviceOrg);
    }

    @Override
    public void deleteById(Integer id) {
        serviceOrgMapper.deleteById(id);
    }

    @Override
    public void deleteBatch(List<Integer> ids) {
        for (Integer id : ids) {
            deleteById(id);
        }
    }

    @Override
    public void updateById(ServiceOrg serviceOrg) {
        serviceOrgMapper.updateById(serviceOrg);
    }

    @Override
    public ServiceOrg selectById(Integer id) {
        return serviceOrgMapper.selectById(id);
    }

    @Override
    public List<ServiceOrg> selectAll(ServiceOrg serviceOrg) {
        return serviceOrgMapper.selectAll(serviceOrg);
    }

    @Override
    public PageInfo<ServiceOrg> selectPage(ServiceOrg serviceOrg, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<ServiceOrg> list = serviceOrgMapper.selectAll(serviceOrg);
        return PageInfo.of(list);
    }
} 