package com.example.smcom.service.impl;

import com.example.smcom.mapper.MerchantMapper;
import com.example.smcom.pojo.Merchant;
import com.example.smcom.service.MerchantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MerchantServiceImpl implements MerchantService {

    @Autowired
    private MerchantMapper merchantMapper;

    private static final double EARTH_RADIUS = 6371000; // 地球半径（米）

    @Override
    @Transactional
    public Merchant create(Merchant merchant) {
        merchantMapper.insertSelective(merchant);
        return merchant;
    }

    @Override
    public Merchant getById(Long id) {
        return merchantMapper.selectByPrimaryKey(id);
    }

    @Override
    public List<Merchant> getByCategoryId(Long categoryId) {
        return merchantMapper.selectByCategoryId(categoryId);
    }

    @Override
    public List<Merchant> getByStatus(Integer status) {
        return merchantMapper.selectByStatus(status);
    }

    @Override
    public List<Merchant> getAll() {
        return merchantMapper.selectAll();
    }

    @Override
    public List<Merchant> getByKeyword(String keyword) {
        return merchantMapper.selectByKeyword(keyword);
    }

    @Override
    public List<Merchant> getNearbyServices(BigDecimal longitude, BigDecimal latitude,
                                             Integer radius, Long categoryId, String keyword) {
        // 1. 查询符合条件的商家（状态为启用）
        List<Merchant> merchants;
        if (keyword != null && !keyword.trim().isEmpty()) {
            merchants = merchantMapper.selectByKeyword(keyword.trim());
        } else if (categoryId != null) {
            merchants = merchantMapper.selectByCategoryId(categoryId);
        } else {
            merchants = merchantMapper.selectByStatus(1); // 只返回启用状态的
        }

        // 2. 计算距离并筛选
        List<Merchant> nearbyMerchants = new ArrayList<>();
        for (Merchant merchant : merchants) {
            if (merchant.getLongitude() != null && merchant.getLatitude() != null) {
                double distance = calculateDistance(
                    longitude, latitude,
                    merchant.getLongitude(), merchant.getLatitude()
                );
                
                // 如果指定了半径，则只返回范围内的商家
                if (radius == null || distance <= radius) {
                    merchant.setDistance(distance);
                    merchant.setDistanceText(formatDistance(distance));
                    nearbyMerchants.add(merchant);
                }
            }
        }

        // 3. 按距离排序
        nearbyMerchants.sort(Comparator.comparing(Merchant::getDistance));

        return nearbyMerchants;
    }

    @Override
    public double calculateDistance(BigDecimal lon1, BigDecimal lat1, 
                                    BigDecimal lon2, BigDecimal lat2) {
        // 使用Haversine公式计算两点之间的距离
        double lat1Rad = Math.toRadians(lat1.doubleValue());
        double lat2Rad = Math.toRadians(lat2.doubleValue());
        double deltaLat = Math.toRadians(lat2.doubleValue() - lat1.doubleValue());
        double deltaLon = Math.toRadians(lon2.doubleValue() - lon1.doubleValue());

        double a = Math.sin(deltaLat / 2) * Math.sin(deltaLat / 2) +
                   Math.cos(lat1Rad) * Math.cos(lat2Rad) *
                   Math.sin(deltaLon / 2) * Math.sin(deltaLon / 2);
        
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        
        return EARTH_RADIUS * c;
    }

    @Override
    public String formatDistance(Double distance) {
        if (distance == null) {
            return "";
        }
        if (distance < 1000) {
            return String.format("%.0f米", distance);
        } else {
            return String.format("%.1f公里", distance / 1000);
        }
    }

    @Override
    @Transactional
    public void update(Merchant merchant) {
        merchantMapper.updateByPrimaryKeySelective(merchant);
    }

    @Override
    @Transactional
    public void updateStatus(Long id, Integer status) {
        Merchant merchant = getById(id);
        if (merchant != null) {
            merchant.setStatus(status);
            merchantMapper.updateByPrimaryKeySelective(merchant);
        }
    }

    @Override
    @Transactional
    public void delete(Long id) {
        merchantMapper.deleteByPrimaryKey(id);
    }
}
