package com.example.controller;

import com.example.common.Result;
import com.github.pagehelper.PageInfo;
import com.example.entity.ActivityRegistration;
import com.example.service.ActivityRegistrationService;
import org.springframework.web.bind.annotation.*;
import jakarta.annotation.Resource;
import java.util.List;

/**
 * 描述：活动报名相关接口
 */
@RestController
@RequestMapping("/activity-registration")
public class ActivityRegistrationController {

    @Resource
    private ActivityRegistrationService activityRegistrationService;

    /**
     * 检查用户是否已报名
     */
    @GetMapping("/check")
    public Result check(@RequestParam Integer activityId, @RequestParam Integer userId) {
        ActivityRegistration params = new ActivityRegistration();
        params.setActivityId(activityId);
        params.setUserId(userId);
        List<ActivityRegistration> list = activityRegistrationService.selectAll(params);
        return Result.success(!list.isEmpty());
    }

    /**
     * 新增
     */
    @PostMapping("/add")
    public Result add(@RequestBody ActivityRegistration activityRegistration) {
        activityRegistrationService.add(activityRegistration);
        return Result.success();
    }

    /**
     * 删除
     */
    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id) {
        activityRegistrationService.deleteById(id);
        return Result.success();
    }

    /**
     * 批量删除
     */
    @DeleteMapping("/delete/batch")
    public Result deleteBatch(@RequestBody List<Integer> ids) {
        activityRegistrationService.deleteBatch(ids);
        return Result.success();
    }

    /**
     * 更新
     */
    @PutMapping("/update")
    public Result update(@RequestBody ActivityRegistration activityRegistration) {
        activityRegistrationService.updateById(activityRegistration);
        return Result.success();
    }

    /**
     * 查询单个
     */
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        ActivityRegistration activityRegistration = activityRegistrationService.selectById(id);
        return Result.success(activityRegistration);
    }

    /**
     * 查询所有
     */
    @GetMapping("/selectAll")
    public Result selectAll(ActivityRegistration activityRegistration) {
        List<ActivityRegistration> list = activityRegistrationService.selectAll(activityRegistration);
        return Result.success(list);
    }

    /**
     * 分页查询
     */
    @GetMapping("/selectPage")
    public Result selectPage(
            ActivityRegistration activityRegistration,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<ActivityRegistration> pageInfo = activityRegistrationService.selectPage(activityRegistration, pageNum, pageSize);
        return Result.success(pageInfo);
    }
} 