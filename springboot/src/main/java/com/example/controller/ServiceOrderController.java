package com.example.controller;

import com.example.common.Result;
import com.github.pagehelper.PageInfo;
import com.example.entity.ServiceOrder;
import com.example.service.ServiceOrderService;
import org.springframework.web.bind.annotation.*;
import jakarta.annotation.Resource;
import java.util.List;

/**
 * 描述：服务订单相关接口
 */
@RestController
@RequestMapping("/service-order")
public class ServiceOrderController {

    @Resource
    ServiceOrderService serviceOrderService;

    /**
     * 新增
     */
    @PostMapping("/add")
    public Result add(@RequestBody ServiceOrder serviceOrder) {
        serviceOrderService.add(serviceOrder);
        return Result.success();
    }

    /**
     * 删除
     */
    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id) {
        serviceOrderService.deleteById(id);
        return Result.success();
    }

    /**
     * 批量删除
     */
    @DeleteMapping("/delete/batch")
    public Result delete(@RequestBody List<Integer> ids) {
        serviceOrderService.deleteBatch(ids);
        return Result.success();
    }

    /**
     * 更新
     */
    @PutMapping("/update")
    public Result update(@RequestBody ServiceOrder serviceOrder) {
        serviceOrderService.updateById(serviceOrder);
        return Result.success();
    }

    /**
     * 查询单个
     */
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        ServiceOrder serviceOrder = serviceOrderService.selectById(id);
        return Result.success(serviceOrder);
    }

    /**
     * 查询所有
     */
    @GetMapping("/selectAll")
    public Result selectAll(ServiceOrder serviceOrder) {
        List<ServiceOrder> list = serviceOrderService.selectAll(serviceOrder);
        return Result.success(list);
    }

    /**
     * 分页查询
     */
    @GetMapping("/selectPage")
    public Result selectPage(
            ServiceOrder serviceOrder,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<ServiceOrder> pageInfo = serviceOrderService.selectPage(serviceOrder, pageNum, pageSize);
        return Result.success(pageInfo);
    }
} 