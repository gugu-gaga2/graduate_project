package com.example.smcom.controller;

import com.example.smcom.common.Result;
import com.example.smcom.pojo.Merchant;
import com.example.smcom.pojo.ServiceCategory;
import com.example.smcom.service.MerchantService;
import com.example.smcom.service.ServiceCategoryService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户端 - 周边服务模块控制器
 */
@RestController
@RequestMapping("/api/nearby")
public class NearbyServiceController {

    @Autowired
    private MerchantService merchantService;

    @Autowired
    private ServiceCategoryService categoryService;

    /**
     * 获取服务分类列表
     * @return 分类列表
     */
    @GetMapping("/categories")
    public Result<List<ServiceCategory>> getCategories() {
        List<ServiceCategory> categories = categoryService.getByStatus(1);
        return Result.success(categories);
    }

    /**
     * 获取周边服务列表（支持位置筛选）
     * @param longitude 用户经度
     * @param latitude 用户纬度
     * @param radius 搜索半径（米），默认5000米
     * @param categoryId 分类ID（可选）
     * @param keyword 关键词（可选）
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @return 服务列表（包含距离信息）
     */
    @GetMapping("/services")
    public Result<Map<String, Object>> getNearbyServices(
            @RequestParam BigDecimal longitude,
            @RequestParam BigDecimal latitude,
            @RequestParam(defaultValue = "5000") Integer radius,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "20") Integer pageSize) {

        // 获取周边服务列表
        List<Merchant> merchants = merchantService.getNearbyServices(
            longitude, latitude, radius, categoryId, keyword
        );

        // 分页处理（内存分页，因为已经计算了距离）
        int total = merchants.size();
        int startIndex = (pageNum - 1) * pageSize;
        int endIndex = Math.min(startIndex + pageSize, total);
        
        List<Merchant> pageList = merchants.subList(startIndex, endIndex);

        // 返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("total", total);
        result.put("list", pageList);
        result.put("pageNum", pageNum);
        result.put("pageSize", pageSize);
        result.put("radius", radius);

        return Result.success(result);
    }

    /**
     * 获取服务详情
     * @param id 服务ID
     * @param longitude 用户经度（可选）
     * @param latitude 用户纬度（可选）
     * @return 服务详情
     */
    @GetMapping("/services/{id}")
    public Result<Merchant> getServiceDetail(
            @PathVariable Long id,
            @RequestParam(required = false) BigDecimal longitude,
            @RequestParam(required = false) BigDecimal latitude) {

        Merchant merchant = merchantService.getById(id);
        if (merchant == null) {
            return Result.error("服务不存在");
        }

        // 如果提供了用户位置，计算距离
        if (longitude != null && latitude != null && 
            merchant.getLongitude() != null && merchant.getLatitude() != null) {
            double distance = merchantService.calculateDistance(
                longitude, latitude,
                merchant.getLongitude(), merchant.getLatitude()
            );
            merchant.setDistance(distance);
            merchant.setDistanceText(merchantService.formatDistance(distance));
        }

        return Result.success(merchant);
    }

    /**
     * 搜索服务（按名称或地址）
     * @param keyword 搜索关键词
     * @param longitude 用户经度（可选）
     * @param latitude 用户纬度（可选）
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @return 搜索结果列表
     */
    @GetMapping("/search")
    public Result<Map<String, Object>> searchServices(
            @RequestParam String keyword,
            @RequestParam(required = false) BigDecimal longitude,
            @RequestParam(required = false) BigDecimal latitude,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "20") Integer pageSize) {

        // 搜索服务
        List<Merchant> merchants = merchantService.getByKeyword(keyword);

        // 如果提供了位置，计算距离并排序
        if (longitude != null && latitude != null) {
            for (Merchant merchant : merchants) {
                if (merchant.getLongitude() != null && merchant.getLatitude() != null) {
                    double distance = merchantService.calculateDistance(
                        longitude, latitude,
                        merchant.getLongitude(), merchant.getLatitude()
                    );
                    merchant.setDistance(distance);
                    merchant.setDistanceText(merchantService.formatDistance(distance));
                }
            }
            // 按距离排序
            merchants.sort((m1, m2) -> {
                if (m1.getDistance() == null) return 1;
                if (m2.getDistance() == null) return -1;
                return Double.compare(m1.getDistance(), m2.getDistance());
            });
        }

        // 分页处理
        int total = merchants.size();
        int startIndex = (pageNum - 1) * pageSize;
        int endIndex = Math.min(startIndex + pageSize, total);
        
        List<Merchant> pageList = merchants.subList(startIndex, endIndex);

        Map<String, Object> result = new HashMap<>();
        result.put("total", total);
        result.put("list", pageList);
        result.put("keyword", keyword);

        return Result.success(result);
    }

    /**
     * 获取推荐服务（按评分排序）
     * @param longitude 用户经度（可选）
     * @param latitude 用户纬度（可选）
     * @param limit 返回数量，默认10
     * @return 推荐服务列表
     */
    @GetMapping("/recommend")
    public Result<List<Merchant>> getRecommendedServices(
            @RequestParam(required = false) BigDecimal longitude,
            @RequestParam(required = false) BigDecimal latitude,
            @RequestParam(defaultValue = "10") Integer limit) {

        // 获取启用状态的商家，按评分排序
        List<Merchant> merchants = merchantService.getByStatus(1);
        
        // 限制返回数量
        if (merchants.size() > limit) {
            merchants = merchants.subList(0, limit);
        }

        // 如果提供了位置，计算距离
        if (longitude != null && latitude != null) {
            for (Merchant merchant : merchants) {
                if (merchant.getLongitude() != null && merchant.getLatitude() != null) {
                    double distance = merchantService.calculateDistance(
                        longitude, latitude,
                        merchant.getLongitude(), merchant.getLatitude()
                    );
                    merchant.setDistance(distance);
                    merchant.setDistanceText(merchantService.formatDistance(distance));
                }
            }
        }

        return Result.success(merchants);
    }

    /**
     * 获取距离范围内所有服务的分类统计
     * @param longitude 用户经度
     * @param latitude 用户纬度
     * @param radius 搜索半径（米）
     * @return 分类统计信息
     */
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getServiceStatistics(
            @RequestParam BigDecimal longitude,
            @RequestParam BigDecimal latitude,
            @RequestParam(defaultValue = "5000") Integer radius) {

        // 获取范围内的所有服务
        List<Merchant> merchants = merchantService.getNearbyServices(
            longitude, latitude, radius, null, null
        );

        // 按分类统计
        Map<String, Long> categoryCount = new HashMap<>();
        for (Merchant merchant : merchants) {
            String categoryName = merchant.getCategoryName();
            if (categoryName != null) {
                categoryCount.merge(categoryName, 1L, Long::sum);
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("totalServices", merchants.size());
        result.put("categoryStats", categoryCount);
        result.put("radius", radius);

        return Result.success(result);
    }
}