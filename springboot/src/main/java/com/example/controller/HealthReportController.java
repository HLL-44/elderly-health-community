package com.example.controller;

import com.example.common.Result;
import com.example.dto.HealthReportGenerationResult;
import com.example.entity.HealthRecord;
import com.example.entity.HealthReport;
import com.example.service.HealthRecordService;
import com.example.service.HealthReportJobManager;
import com.example.service.HealthReportJobManager.JobStatus;
import com.example.service.HealthReportService;
import com.github.pagehelper.PageInfo;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/health-record")
public class HealthReportController {

    @Resource
    private HealthReportService healthReportService;

    @Resource
    private HealthRecordService healthRecordService;

    @Resource
    private HealthReportJobManager jobManager;

    @GetMapping("/selectByUserId")
    public Result selectByUserId(@RequestParam(required = false) Integer userId) {
        if (userId == null) {
            return Result.error("用户ID不能为空");
        }
        List<HealthRecord> records = healthRecordService.selectByUserId(userId);
        return Result.success(records);
    }

    @GetMapping("/getLatestByUserId")
    public Result getLatestByUserId(@RequestParam(required = false) Integer userId) {
        if (userId == null) {
            return Result.error("用户ID不能为空");
        }
        HealthRecord latestRecord = healthRecordService.getLatestByUserId(userId);
        return Result.success(latestRecord);
    }

    @GetMapping("/generateReport")
    public Result generateReport(@RequestParam(required = false) Integer userId) {
        if (userId == null) {
            return Result.error("用户ID不能为空");
        }
        String jobId = jobManager.createJob(userId);
        healthReportService.generateReportAsync(userId, jobId);
        Map<String, Object> payload = new HashMap<>();
        payload.put("jobId", jobId);
        payload.put("message", "生成任务已提交，稍后请刷新查看");
        return Result.success(payload);
    }

    @GetMapping("/generateReport/status")
    public Result getGenerateReportStatus(@RequestParam String jobId) {
        if (jobId == null || jobId.isBlank()) {
            return Result.error("任务ID不能为空");
        }
        return jobManager.getStatus(jobId)
                .map(Result::success)
                .orElse(Result.error("任务不存在或已过期"));
    }

    @GetMapping("/getAllReports")
    public Result getAllReports(@RequestParam(required = false) Integer userId) {
        if (userId == null) {
            return Result.error("用户ID不能为空");
        }
        List<HealthReport> reports = healthReportService.getAllReports(userId);
        return Result.success(reports);
    }

    @PostMapping("/saveReport")
    public Result saveReport(@RequestBody HealthReport report) {
        if (report.getUserId() == null) {
            return Result.error("用户ID不能为空");
        }
        report.setRecordTime(new Date());
        healthReportService.saveReport(report);
        return Result.success();
    }

    @GetMapping("/getLatestReport")
    public Result getLatestReport(@RequestParam(required = false) Integer userId) {
        if (userId == null) {
            return Result.error("用户ID不能为空");
        }
        HealthReport latestReport = healthReportService.getLatestReport(userId);
        return Result.success(latestReport);
    }

    /**
     * 分页查询健康报告
     */
    @GetMapping("/selectPage01")
    public Result selectPage(
            HealthReport healthReport,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<HealthReport> pageInfo = healthReportService.selectPage(healthReport, pageNum, pageSize);
        return Result.success(pageInfo);
    }
} 