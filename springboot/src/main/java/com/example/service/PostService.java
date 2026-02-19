package com.example.service;

import com.example.entity.Post;
import com.github.pagehelper.PageInfo;
import java.util.List;

public interface PostService {
    void createPost(Post post);
    List<Post> getAllPosts();
    Post getPostById(Integer id);
    void deletePost(Integer id);
    void incrementReplyCount(Integer postId);
    List<Post> selectAll(Post post);
    PageInfo<Post> selectPage(Post post, Integer pageNum, Integer pageSize);
} 