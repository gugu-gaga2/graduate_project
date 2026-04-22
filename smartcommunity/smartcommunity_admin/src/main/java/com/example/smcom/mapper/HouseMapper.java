package com.example.smcom.mapper;

import com.example.smcom.pojo.House;
import java.util.List;

public interface HouseMapper {
    int insertSelective(House record);
    int updateByPrimaryKeySelective(House record);
    int deleteByPrimaryKey(Long id);
    House selectByPrimaryKey(Long id);
    List<House> selectByBuildingId(Long buildingId);
    List<House> selectByCommunityId(Long communityId);
    List<House> selectByOwnerId(Long ownerId);
    List<House> selectAll();
    List<House> selectAvailable();
    /**
     * 带筛选条件的查询
     * @param house 包含筛选条件的房屋对象
     * @return 符合条件的房屋列表
     */
    List<House> selectByFilters(House house);
}
