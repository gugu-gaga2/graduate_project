package com.example.smcom.controller;

import com.example.smcom.common.Result;
import com.example.smcom.exception.BusinessException;
import com.example.smcom.pojo.HouseRental;
import com.example.smcom.service.HouseRentalService;
import com.example.smcom.util.JwtUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/house/rental")
public class HouseRentalController {

    @Autowired
    private HouseRentalService houseRentalService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping
    public Result<HouseRental> create(@RequestBody HouseRental rental,
                                       @RequestHeader(value = "Authorization", required = false) String token) {
        // 从token中获取当前登录用户信息
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        if (token == null || !jwtUtil.validateToken(token)) {
            throw new BusinessException(401, "请先登录");
        }
        Long customerId = jwtUtil.getUserIdFromToken(token);
        String customerName = jwtUtil.getUserNameFromToken(token);

        // 设置用户信息
        rental.setCustomerId(customerId);
        rental.setCustomerName(customerName);

        // 设置租期和价格
        if (rental.getDealType() == 1 && rental.getMonths() != null) {
            Date startDate = new Date();
            Calendar cal = Calendar.getInstance();
            cal.setTime(startDate);
            cal.add(Calendar.MONTH, rental.getMonths());
            Date endDate = cal.getTime();
            rental.setStartDate(startDate);
            rental.setEndDate(endDate);
        }
        if (rental.getAmount() != null) {
            rental.setDealPrice(new BigDecimal(rental.getAmount()));
        }

        HouseRental created = houseRentalService.create(rental);
        return Result.success("申请提交成功，请等待审核", created);
    }

    @GetMapping("/{id}")
    public Result<HouseRental> getById(@PathVariable Long id) {
        HouseRental rental = houseRentalService.getById(id);
        if (rental == null) {
            return Result.error("租买记录不存在");
        }
        return Result.success(rental);
    }

    @GetMapping("/list")
    public Result<PageInfo<HouseRental>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) Long houseId,
            @RequestParam(required = false) Long communityId) {
        PageHelper.startPage(pageNum, pageSize);
        List<HouseRental> rentals;
        if (status != null) {
            rentals = houseRentalService.getByStatus(status);
        } else if (customerId != null) {
            rentals = houseRentalService.getByCustomerId(customerId);
        } else if (houseId != null) {
            rentals = houseRentalService.getByHouseId(houseId);
        } else if (communityId != null) {
            rentals = houseRentalService.getByCommunityId(communityId);
        } else {
            rentals = houseRentalService.getAll();
        }
        return Result.success(new PageInfo<>(rentals));
    }

    /**
     * 获取当前用户的申请记录（普通用户使用）
     */
    @GetMapping("/my-list")
    public Result<PageInfo<HouseRental>> getMyList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestHeader(value = "Authorization", required = false) String token) {
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        if (token == null || !jwtUtil.validateToken(token)) {
            throw new BusinessException(401, "请先登录");
        }
        Long customerId = jwtUtil.getUserIdFromToken(token);

        PageHelper.startPage(pageNum, pageSize);
        List<HouseRental> rentals = houseRentalService.getByCustomerId(customerId);
        return Result.success(new PageInfo<>(rentals));
    }

    @PutMapping("/{id}")
    public Result<String> update(@PathVariable Long id, @RequestBody HouseRental rental) {
        rental.setId(id);
        houseRentalService.update(rental);
        return Result.success("更新成功");
    }

    @PutMapping("/{id}/approve")
    public Result<String> approve(@PathVariable Long id,
                                  @RequestParam Long adminId,
                                  @RequestParam String adminName) {
        houseRentalService.approve(id, adminId, adminName);
        return Result.success("审核通过");
    }

    @PutMapping("/{id}/reject")
    public Result<String> reject(@PathVariable Long id,
                                 @RequestParam Long adminId,
                                 @RequestParam String adminName,
                                 @RequestParam(required = false) String rejectReason) {
        houseRentalService.reject(id, adminId, adminName, rejectReason);
        return Result.success("已拒绝");
    }

    @PutMapping("/{id}/cancel")
    public Result<String> cancel(@PathVariable Long id) {
        houseRentalService.cancel(id);
        return Result.success("已取消");
    }

    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        houseRentalService.delete(id);
        return Result.success("删除成功");
    }
}