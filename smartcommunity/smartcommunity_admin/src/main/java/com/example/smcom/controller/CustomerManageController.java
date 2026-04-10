package com.example.smcom.controller;

import com.example.smcom.common.Result;
import com.example.smcom.pojo.Customer;
import com.example.smcom.service.CustomerService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 客户管理控制器
 */
@RestController
@RequestMapping("/api/customer")
public class CustomerManageController {

    @Autowired
    private CustomerService customerService;

    /**
     * 获取某个客户详情
     * @param id
     * @return
     */
    @GetMapping("/{id}")
    public Result<Customer> getById(@PathVariable Long id) {
        Customer customer = customerService.getById(id);
        if (customer == null) {
            return Result.error("客户不存在");
        }
        return Result.success(customer);
    }

    /**
     * 获取客户列表
     * @param pageNum
     * @param pageSize
     * @param status
     * @param keyword
     * @return
     */
    @GetMapping("/list")
    public Result<PageInfo<Customer>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword) {
        PageHelper.startPage(pageNum, pageSize);
        List<Customer> customers;
        if (keyword != null && !keyword.isEmpty()) {
            customers = customerService.selectByKeyword(keyword);
        } else {
            customers = customerService.getAll();
        }
        return Result.success(new PageInfo<>(customers));
    }

    /**
     * 更新客户信息
     * @param id
     * @param customer
     * @return
     */
    @PutMapping("/{id}")
    public Result<String> update(@PathVariable Long id, @RequestBody Customer customer) {
        customer.setId(id);
        customerService.update(customer);
        return Result.success("更新成功");
    }

    /**
     * 更新客户状态 0-禁用 1-启用
     * @param id
     * @param status
     * @return
     */
    @PutMapping("/{id}/status")
    public Result<String> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        Customer customer = customerService.getById(id);
        if (customer == null) {
            return Result.error("客户不存在");
        }
        customer.setStatus(status);
        customerService.update(customer);
        return Result.success("状态更新成功");
    }

    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        customerService.deleteById(id);
        return Result.success("删除成功");
    }
}
