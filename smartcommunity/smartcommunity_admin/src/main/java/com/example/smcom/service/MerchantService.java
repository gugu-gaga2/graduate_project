package com.example.smcom.service;

import com.example.smcom.pojo.Merchant;
import java.math.BigDecimal;
import java.util.List;

public interface MerchantService {
    Merchant create(Merchant merchant);
    Merchant getById(Long id);
    List<Merchant> getByCategoryId(Long categoryId);
    List<Merchant> getByStatus(Integer status);
    List<Merchant> getAll();
    List<Merchant> getByKeyword(String keyword);
    
    /**
     * 根据位置查询周边服务（用户端使用）
     * @param longitude 用户经度
     * @param latitude 用户纬度
     * @param radius 搜索半径（米）
     * @param categoryId 分类ID（可选）
     * @param keyword 关键词（可选）
     * @return 商家列表（包含距离信息）
     */
    List<Merchant> getNearbyServices(BigDecimal longitude, BigDecimal latitude, 
                                      Integer radius, Long categoryId, String keyword);
    
    /**
     * 计算两点之间的距离（米）
     */
    double calculateDistance(BigDecimal lon1, BigDecimal lat1, 
                            BigDecimal lon2, BigDecimal lat2);
    
    /**
     * 格式化距离文本
     */
    String formatDistance(Double distance);
    
    void update(Merchant merchant);
    void updateStatus(Long id, Integer status);
    void delete(Long id);
}
