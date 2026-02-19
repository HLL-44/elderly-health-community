package com.example.controller;

import com.example.common.Result;
import com.example.entity.Post;
import com.example.entity.Reply;
import com.example.service.PostService;
import com.example.service.ReplyService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/forum")
public class ForumController {
    
    @Resource
    private PostService postService;
    
    @Resource
    private ReplyService replyService;
    
    // 发帖
    @PostMapping("/post")
    public Result createPost(@RequestBody Post post) {
        postService.createPost(post);
        return Result.success();
    }
    
    // 获取帖子列表
    @GetMapping("/posts")
    public Result getPosts() {
        return Result.success(postService.getAllPosts());
    }
    
    // 获取帖子详情（包括回复）
    @GetMapping("/post/{id}")
    public Result getPostDetail(@PathVariable Integer id) {
        Post post = postService.getPostById(id);
        if (post == null) {
            return Result.error("帖子不存在");
        }
        // 获取回复列表
        post.setReplies(replyService.getRepliesByPostId(id));
        return Result.success(post);
    }
    
    // 删除帖子
    @DeleteMapping("/post/{id}")
    public Result deletePost(@PathVariable Integer id) {
        postService.deletePost(id);
        return Result.success();
    }
    
    // 回复帖子
    @PostMapping("/reply")
    public Result createReply(@RequestBody Reply reply) {
        replyService.createReply(reply);
        return Result.success();
    }
    
    // 删除回复
    @DeleteMapping("/reply/{id}")
    public Result deleteReply(@PathVariable Integer id) {
        replyService.deleteReply(id);
        return Result.success();
    }
} 