package com.example.controller;

import com.example.common.Result;
import com.github.pagehelper.PageInfo;
import com.example.entity.Appointment;
import com.example.service.AppointmentService;
import org.springframework.web.bind.annotation.*;
import jakarta.annotation.Resource;
import java.util.List;

/**
 * 预约记录相关接口
 */
@RestController
@RequestMapping("/appointment")
public class AppointmentController {

    @Resource
    private AppointmentService appointmentService;

    /**
     * 新增
     */
    @PostMapping("/add")
    public Result add(@RequestBody Appointment appointment) {
        appointmentService.add(appointment);
        return Result.success();
    }

    /**
     * 删除
     */
    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id) {
        appointmentService.deleteById(id);
        return Result.success();
    }

    /**
     * 批量删除
     */
    @DeleteMapping("/delete/batch")
    public Result deleteBatch(@RequestBody List<Integer> ids) {
        appointmentService.deleteBatch(ids);
        return Result.success();
    }

    /**
     * 更新
     */
    @PutMapping("/update")
    public Result update(@RequestBody Appointment appointment) {
        appointmentService.updateById(appointment);
        return Result.success();
    }

    /**
     * 查询单个
     */
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        Appointment appointment = appointmentService.selectById(id);
        return Result.success(appointment);
    }

    /**
     * 查询所有
     */
    @GetMapping("/selectAll")
    public Result selectAll(Appointment appointment) {
        List<Appointment> list = appointmentService.selectAll(appointment);
        return Result.success(list);
    }

    /**
     * 分页查询
     */
    @GetMapping("/selectPage")
    public Result selectPage(
            Appointment appointment,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<Appointment> pageInfo = appointmentService.selectPage(appointment, pageNum, pageSize);
        return Result.success(pageInfo);
    }
} 