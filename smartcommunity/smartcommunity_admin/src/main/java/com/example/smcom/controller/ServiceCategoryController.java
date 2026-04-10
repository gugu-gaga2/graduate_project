package com.example.smcom.controller;

import com.example.smcom.common.Result;
import com.example.smcom.pojo.ServiceCategory;
import com.example.smcom.service.ServiceCategoryService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/service/category")
public class ServiceCategoryController {

    @Autowired
    private ServiceCategoryService serviceCategoryService;

    @PostMapping
    public Result<ServiceCategory> create(@RequestBody ServiceCategory category) {
        ServiceCategory created = serviceCategoryService.create(category);
        return Result.success("创建成功", created);
    }

    @GetMapping("/{id}")
    public Result<ServiceCategory> getById(@PathVariable Long id) {
        ServiceCategory category = serviceCategoryService.getById(id);
        if (category == null) {
            return Result.error("分类不存在");
        }
        return Result.success(category);
    }

    @GetMapping("/list")
    public Result<PageInfo<ServiceCategory>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<ServiceCategory> categories;
        if (status != null) {
            categories = serviceCategoryService.getByStatus(status);
        } else {
            categories = serviceCategoryService.getAll();
        }
        return Result.success(new PageInfo<>(categories));
    }

    @PutMapping("/{id}")
    public Result<String> update(@PathVariable Long id, @RequestBody ServiceCategory category) {
        category.setId(id);
        serviceCategoryService.update(category);
        return Result.success("更新成功");
    }

    @PutMapping("/{id}/status")
    public Result<String> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        ServiceCategory category = new ServiceCategory();
        category.setId(id);
        category.setStatus(status);
        serviceCategoryService.update(category);
        return Result.success(status == 1 ? "启用成功" : "禁用成功");
    }

    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        serviceCategoryService.delete(id);
        return Result.success("删除成功");
    }
}
