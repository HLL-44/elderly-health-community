package com.example.controller;

import com.example.common.Result;
import com.example.entity.HealthRecord;
import com.example.service.HealthRecordService;
import com.github.pagehelper.PageInfo;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * 健康记录相关接口
 */
@RestController
@RequestMapping("/health-record")
public class HealthRecordController {

    @Resource
    private HealthRecordService healthRecordService;

    /**
     * 新增
     */
    @PostMapping("/add")
    public Result add(@RequestBody HealthRecord healthRecord) {
        healthRecordService.add(healthRecord);
        return Result.success();
    }

    /**
     * 删除
     */
    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id) {
        healthRecordService.deleteById(id);
        return Result.success();
    }

    /**
     * 批量删除
     */
    @DeleteMapping("/delete/batch")
    public Result deleteBatch(@RequestBody List<Integer> ids) {
        healthRecordService.deleteBatch(ids);
        return Result.success();
    }

    /**
     * 更新
     */
    @PutMapping("/update")
    public Result update(@RequestBody HealthRecord healthRecord) {
        healthRecordService.updateById(healthRecord);
        return Result.success();
    }

    /**
     * 查询单个
     */
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        HealthRecord healthRecord = healthRecordService.selectById(id);
        return Result.success(healthRecord);
    }

    /**
     * 查询所有
     */
    @GetMapping("/selectAll")
    public Result selectAll(HealthRecord healthRecord) {
        List<HealthRecord> list = healthRecordService.selectAll(healthRecord);
        return Result.success(list);
    }

    /**
     * 分页查询
     */
    @GetMapping("/selectPage")
    public Result selectPage(
            HealthRecord healthRecord,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<HealthRecord> pageInfo = healthRecordService.selectPage(healthRecord, pageNum, pageSize);
        return Result.success(pageInfo);
    }

    /**
     * 获取用户最新的健康记录
     */
    @GetMapping("/latest")
    public Result getLatestRecord(@RequestParam Integer userId) {
        HealthRecord latestRecord = healthRecordService.getLatestByUserId(userId);
        return Result.success(latestRecord);
    }
} 