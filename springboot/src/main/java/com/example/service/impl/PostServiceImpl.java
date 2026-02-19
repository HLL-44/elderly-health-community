package com.example.service.impl;

import com.example.entity.Post;
import com.example.mapper.PostMapper;
import com.example.service.PostService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.Date;
import java.util.List;

@Service
public class PostServiceImpl implements PostService {
    
    @Resource
    private PostMapper postMapper;
    
    @Override
    public void createPost(Post post) {
        post.setCreateTime(new Date());
        post.setUpdateTime(new Date());
        post.setReplyCount(0);
        post.setStatus(1);
        postMapper.insert(post);
    }
    
    @Override
    public List<Post> getAllPosts() {
        return postMapper.selectAll();
    }
    
    @Override
    public Post getPostById(Integer id) {
        return postMapper.selectById(id);
    }
    
    @Override
    public void deletePost(Integer id) {
        postMapper.deleteById(id);
    }
    
    @Override
    public void incrementReplyCount(Integer postId) {
        postMapper.incrementReplyCount(postId);
    }
    
    @Override
    public List<Post> selectAll(Post post) {
        return postMapper.selectList(post);
    }
    
    @Override
    public PageInfo<Post> selectPage(Post post, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Post> list = postMapper.selectList(post);
        return new PageInfo<>(list);
    }
} 