package com.example.smcom.controller;

import com.example.smcom.common.Result;
import com.example.smcom.exception.BusinessException;
import com.example.smcom.pojo.ParkingRental;
import com.example.smcom.service.ParkingRentalService;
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
@RequestMapping("/api/parking/rental")
public class ParkingRentalController {

    @Autowired
    private ParkingRentalService parkingRentalService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping
    public Result<ParkingRental> create(@RequestBody ParkingRental rental,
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
            // 租赁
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
        
        ParkingRental created = parkingRentalService.create(rental);
        return Result.success("申请提交成功，请等待审核", created);
    }

    @GetMapping("/{id}")
    public Result<ParkingRental> getById(@PathVariable Long id) {
        ParkingRental rental = parkingRentalService.getById(id);
        if (rental == null) {
            return Result.error("租买记录不存在");
        }
        return Result.success(rental);
    }

    @GetMapping("/list")
    public Result<PageInfo<ParkingRental>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) Long spaceId) {
        PageHelper.startPage(pageNum, pageSize);
        List<ParkingRental> rentals;
        if (status != null) {
            rentals = parkingRentalService.getByStatus(status);
        } else if (customerId != null) {
            rentals = parkingRentalService.getByCustomerId(customerId);
        } else if (spaceId != null) {
            rentals = parkingRentalService.getBySpaceId(spaceId);
        } else {
            rentals = parkingRentalService.getAll();
        }
        return Result.success(new PageInfo<>(rentals));
    }

    /**
     * 获取当前用户的申请记录（普通用户使用）
     */
    @GetMapping("/my-list")
    public Result<PageInfo<ParkingRental>> getMyList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestHeader(value = "Authorization", required = false) String token) {
        // 从token中获取当前登录用户ID
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        if (token == null || !jwtUtil.validateToken(token)) {
            throw new BusinessException(401, "请先登录");
        }
        Long customerId = jwtUtil.getUserIdFromToken(token);
        
        PageHelper.startPage(pageNum, pageSize);
        List<ParkingRental> rentals = parkingRentalService.getByCustomerId(customerId);
        return Result.success(new PageInfo<>(rentals));
    }

    @PutMapping("/{id}")
    public Result<String> update(@PathVariable Long id, @RequestBody ParkingRental rental) {
        rental.setId(id);
        parkingRentalService.update(rental);
        return Result.success("更新成功");
    }

    @PutMapping("/{id}/approve")
    public Result<String> approve(@PathVariable Long id,
                                   @RequestParam Long adminId,
                                   @RequestParam String adminName) {
        parkingRentalService.approve(id, adminId, adminName);
        return Result.success("审核通过");
    }

    @PutMapping("/{id}/reject")
    public Result<String> reject(@PathVariable Long id,
                                  @RequestParam Long adminId,
                                  @RequestParam String adminName,
                                  @RequestParam(required = false) String rejectReason) {
        parkingRentalService.reject(id, adminId, adminName, rejectReason);
        return Result.success("已拒绝");
    }

    @PutMapping("/{id}/cancel")
    public Result<String> cancel(@PathVariable Long id) {
        parkingRentalService.cancel(id);
        return Result.success("已取消");
    }

    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        parkingRentalService.delete(id);
        return Result.success("删除成功");
    }
}
