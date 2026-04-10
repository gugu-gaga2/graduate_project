package com.example.smcom.mapper;

import com.example.smcom.pojo.House;
import java.util.List;

public interface HouseMapper {
    int insertSelective(House record);
    int updateByPrimaryKeySelective(House record);
    int deleteByPrimaryKey(Long id);
    House selectByPrimaryKey(Long id);
    List<House> selectByUnitId(Long unitId);
    List<House> selectByBuildingId(Long buildingId);
    List<House> selectByCommunityId(Long communityId);
    List<House> selectByOwnerId(Long ownerId);
    List<House> selectAll();
    List<House> selectAvailable();
}
