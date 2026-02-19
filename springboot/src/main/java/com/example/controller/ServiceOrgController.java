package com.example.controller;

import com.github.pagehelper.PageInfo;
import com.example.common.Result;
import com.example.entity.ServiceOrg;
import com.example.service.ServiceOrgService;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * 描述：服务机构相关接口
 */
@RestController
@RequestMapping("/serviceOrg")
public class ServiceOrgController {

    @Resource
    private ServiceOrgService serviceOrgService;

    /**
     * 新增
     */
    @PostMapping("/add")
    public Result add(@RequestBody ServiceOrg serviceOrg) {
        serviceOrgService.add(serviceOrg);
        return Result.success();
    }

    /**
     * 删除
     */
    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id) {
        serviceOrgService.deleteById(id);
        return Result.success();
    }

    /**
     * 批量删除
     */
    @DeleteMapping("/delete/batch")
    public Result deleteBatch(@RequestBody List<Integer> ids) {
        serviceOrgService.deleteBatch(ids);
        return Result.success();
    }

    /**
     * 修改
     */
    @PutMapping("/update")
    public Result update(@RequestBody ServiceOrg serviceOrg) {
        serviceOrgService.updateById(serviceOrg);
        return Result.success();
    }

    /**
     * 根据ID查询
     */
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        ServiceOrg serviceOrg = serviceOrgService.selectById(id);
        return Result.success(serviceOrg);
    }

    /**
     * 查询所有
     */
    @GetMapping("/selectAll")
    public Result selectAll(ServiceOrg serviceOrg) {
        List<ServiceOrg> list = serviceOrgService.selectAll(serviceOrg);
        return Result.success(list);
    }

    /**
     * 分页查询
     */
    @GetMapping("/selectPage")
    public Result selectPage(ServiceOrg serviceOrg,
                           @RequestParam(defaultValue = "1") Integer pageNum,
                           @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<ServiceOrg> pageInfo = serviceOrgService.selectPage(serviceOrg, pageNum, pageSize);
        return Result.success(pageInfo);
    }
} 