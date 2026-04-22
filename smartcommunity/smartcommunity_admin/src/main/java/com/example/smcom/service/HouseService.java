package com.example.smcom.service;

import com.example.smcom.pojo.House;
import java.util.List;

public interface HouseService {
    House create(House house);
    House getById(Long id);
    List<House> getByBuildingId(Long buildingId);
    List<House> getByCommunityId(Long communityId);
    List<House> getByOwnerId(Long ownerId);
    List<House> getAll();
    List<House> getAvailable();
    void update(House house);
    void delete(Long id);
    /**
     * 根据楼栋信息批量生成房屋
     * @param buildingId 楼栋ID
     * @return 生成的房屋数量
     */
    int batchCreateByBuilding(Long buildingId);
    /**
     * 根据筛选条件查询房屋
     * @param house 包含筛选条件的房屋对象
     * @return 符合条件的房屋列表
     */
    List<House> getByFilters(House house);
}
