package com.example.controller;

import com.example.common.Result;
import com.example.entity.Post;
import com.example.service.PostService;
import com.github.pagehelper.PageInfo;
import org.springframework.web.bind.annotation.*;
import jakarta.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/forum-manage")
public class ForumManageController {

    @Resource
    private PostService postService;

    /**
     * 查询所有帖子
     */
    @GetMapping("/selectAll")
    public Result selectAll(Post post) {
        List<Post> list = postService.selectAll(post);
        return Result.success(list);
    }

    /**
     * 分页查询帖子
     */
    @GetMapping("/selectPage")
    public Result selectPage(
            Post post,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<Post> pageInfo = postService.selectPage(post, pageNum, pageSize);
        return Result.success(pageInfo);
    }

    /**
     * 删除帖子
     */
    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id) {
        postService.deletePost(id);
        return Result.success();
    }

    /**
     * 批量删除帖子
     */
    @DeleteMapping("/delete/batch")
    public Result deleteBatch(@RequestBody List<Integer> ids) {
        for (Integer id : ids) {
            postService.deletePost(id);
        }
        return Result.success();
    }
} 