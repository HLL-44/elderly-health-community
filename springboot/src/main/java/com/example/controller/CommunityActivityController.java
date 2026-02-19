package com.example.controller;

import com.example.common.Result;
import com.example.entity.CommunityActivity;
import com.example.service.CommunityActivityService;
import com.github.pagehelper.PageInfo;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * 社区活动相关接口
 */
@RestController
@RequestMapping("/community-activity")
public class CommunityActivityController {

    @Resource
    private CommunityActivityService communityActivityService;

    /**
     * 新增
     */
    @PostMapping("/add")
    public Result add(@RequestBody CommunityActivity activity) {
        communityActivityService.add(activity);
        return Result.success();
    }

    /**
     * 删除
     */
    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id) {
        communityActivityService.deleteById(id);
        return Result.success();
    }

    /**
     * 批量删除
     */
    @DeleteMapping("/delete/batch")
    public Result deleteBatch(@RequestBody List<Integer> ids) {
        communityActivityService.deleteBatch(ids);
        return Result.success();
    }

    /**
     * 更新
     */
    @PutMapping("/update")
    public Result update(@RequestBody CommunityActivity activity) {
        communityActivityService.updateById(activity);
        return Result.success();
    }

    /**
     * 查询单个
     */
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        CommunityActivity activity = communityActivityService.selectById(id);
        return Result.success(activity);
    }

    /**
     * 查询所有
     */
    @GetMapping("/selectAll")
    public Result selectAll(CommunityActivity activity) {
        List<CommunityActivity> list = communityActivityService.selectAll(activity);
        return Result.success(list);
    }

    /**
     * 分页查询
     */
    @GetMapping("/selectPage")
    public Result selectPage(
            CommunityActivity activity,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<CommunityActivity> pageInfo = communityActivityService.selectPage(activity, pageNum, pageSize);
        return Result.success(pageInfo);
    }
} 