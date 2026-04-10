package com.example.smcom.controller;

import com.example.smcom.common.Result;
import com.example.smcom.pojo.Merchant;
import com.example.smcom.service.MerchantService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/merchant")
public class MerchantController {

    @Autowired
    private MerchantService merchantService;

    @PostMapping
    public Result<Merchant> create(@RequestBody Merchant merchant) {
        Merchant created = merchantService.create(merchant);
        return Result.success("创建成功", created);
    }

    @GetMapping("/{id}")
    public Result<Merchant> getById(@PathVariable Long id) {
        Merchant merchant = merchantService.getById(id);
        if (merchant == null) {
            return Result.error("商户不存在");
        }
        return Result.success(merchant);
    }

    @GetMapping("/list")
    public Result<PageInfo<Merchant>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword) {
        PageHelper.startPage(pageNum, pageSize);
        List<Merchant> merchants;
        if (keyword != null && !keyword.trim().isEmpty()) {
            merchants = merchantService.getByKeyword(keyword.trim());
        } else if (categoryId != null) {
            merchants = merchantService.getByCategoryId(categoryId);
        } else if (status != null) {
            merchants = merchantService.getByStatus(status);
        } else {
            merchants = merchantService.getAll();
        }
        return Result.success(new PageInfo<>(merchants));
    }

    @PutMapping("/{id}")
    public Result<String> update(@PathVariable Long id, @RequestBody Merchant merchant) {
        merchant.setId(id);
        merchantService.update(merchant);
        return Result.success("更新成功");
    }

    @PutMapping("/{id}/status")
    public Result<String> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        merchantService.updateStatus(id, status);
        return Result.success("状态更新成功");
    }

    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        merchantService.delete(id);
        return Result.success("删除成功");
    }
}
