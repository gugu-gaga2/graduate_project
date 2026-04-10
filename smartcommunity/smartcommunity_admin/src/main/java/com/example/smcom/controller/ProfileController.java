package com.example.smcom.controller;

import com.example.smcom.common.Result;
import com.example.smcom.pojo.Admin;
import com.example.smcom.pojo.Customer;
import com.example.smcom.service.AdminService;
import com.example.smcom.service.CustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 个人信息控制器
 */
@RestController
@RequestMapping("/api/profile")
public class ProfileController {

    @Autowired
    private CustomerService customerService;

    @Autowired
    private AdminService adminService;

    /**
     * 获取用户个人信息
     */
    @GetMapping("/customer/{id}")
    public Result<Map<String, Object>> getCustomerProfile(@PathVariable Long id) {
        Customer customer = customerService.getById(id);
        if (customer == null) {
            return Result.error("用户不存在");
        }
        Map<String, Object> data = new HashMap<>();
        data.put("id", customer.getId());
        data.put("userName", customer.getUserName());
        data.put("realName", customer.getRealName());
        data.put("gender", customer.getGender());
        data.put("age", customer.getAge());
        data.put("phone", customer.getPhone());
        data.put("email", customer.getEmail());
        data.put("address", customer.getAddress());
        data.put("avatar", customer.getAvatar());
        data.put("houseInfo", customer.getHouseInfo());
        data.put("userType", "customer");
        return Result.success(data);
    }

    /**
     * 更新用户个人信息
     */
    @PutMapping("/customer/{id}")
    public Result<String> updateCustomerProfile(@PathVariable Long id, @RequestBody Customer customer) {
        Customer existCustomer = customerService.getById(id);
        if (existCustomer == null) {
            return Result.error("用户不存在");
        }
        // 只更新允许修改的字段
        existCustomer.setRealName(customer.getRealName());
        existCustomer.setGender(customer.getGender());
        existCustomer.setAge(customer.getAge());
        existCustomer.setPhone(customer.getPhone());
        existCustomer.setEmail(customer.getEmail());
        existCustomer.setAddress(customer.getAddress());
        existCustomer.setAvatar(customer.getAvatar());
        customerService.update(existCustomer);
        return Result.success("更新成功");
    }

    /**
     * 用户修改密码
     */
    @PutMapping("/customer/{id}/password")
    public Result<String> updateCustomerPassword(@PathVariable Long id, @RequestBody Map<String, String> params) {
        String oldPassword = params.get("oldPassword");
        String newPassword = params.get("newPassword");
        if (oldPassword == null || newPassword == null) {
            return Result.error("参数错误");
        }
        try {
            customerService.updatePassword(id, oldPassword, newPassword);
            return Result.success("密码修改成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取管理员个人信息
     */
    @GetMapping("/admin/{id}")
    public Result<Map<String, Object>> getAdminProfile(@PathVariable Long id) {
        Admin admin = adminService.getById(id);
        if (admin == null) {
            return Result.error("管理员不存在");
        }
        Map<String, Object> data = new HashMap<>();
        data.put("id", admin.getId());
        data.put("userName", admin.getUserName());
        data.put("realName", admin.getRealName());
        data.put("phone", admin.getPhone());
        data.put("email", admin.getEmail());
        data.put("role", admin.getRole());
        data.put("userType", "admin");
        return Result.success(data);
    }

    /**
     * 更新管理员个人信息
     */
    @PutMapping("/admin/{id}")
    public Result<String> updateAdminProfile(@PathVariable Long id, @RequestBody Admin admin) {
        Admin existAdmin = adminService.getById(id);
        if (existAdmin == null) {
            return Result.error("管理员不存在");
        }
        // 只更新允许修改的字段
        existAdmin.setRealName(admin.getRealName());
        existAdmin.setPhone(admin.getPhone());
        existAdmin.setEmail(admin.getEmail());
        adminService.update(existAdmin);
        return Result.success("更新成功");
    }

    /**
     * 管理员修改密码
     */
    @PutMapping("/admin/{id}/password")
    public Result<String> updateAdminPassword(@PathVariable Long id, @RequestBody Map<String, String> params) {
        String oldPassword = params.get("oldPassword");
        String newPassword = params.get("newPassword");
        if (oldPassword == null || newPassword == null) {
            return Result.error("参数错误");
        }
        try {
            adminService.updatePassword(id, oldPassword, newPassword);
            return Result.success("密码修改成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}