package com.example.service.impl;

import com.example.entity.CommunityActivity;
import com.example.mapper.CommunityActivityMapper;
import com.example.service.CommunityActivityService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CommunityActivityServiceImpl implements CommunityActivityService {

    @Resource
    private CommunityActivityMapper communityActivityMapper;

    @Override
    public void add(CommunityActivity activity) {
        communityActivityMapper.insert(activity);
    }

    @Override
    public void deleteById(Integer id) {
        communityActivityMapper.deleteById(id);
    }

    @Override
    public void deleteBatch(List<Integer> ids) {
        for (Integer id : ids) {
            communityActivityMapper.deleteById(id);
        }
    }

    @Override
    public void updateById(CommunityActivity activity) {
        communityActivityMapper.updateById(activity);
    }

    @Override
    public CommunityActivity selectById(Integer id) {
        return communityActivityMapper.selectById(id);
    }

    @Override
    public List<CommunityActivity> selectAll(CommunityActivity activity) {
        return communityActivityMapper.selectAll(activity);
    }

    @Override
    public PageInfo<CommunityActivity> selectPage(CommunityActivity activity, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<CommunityActivity> list = communityActivityMapper.selectAll(activity);
        return new PageInfo<>(list);
    }
} 