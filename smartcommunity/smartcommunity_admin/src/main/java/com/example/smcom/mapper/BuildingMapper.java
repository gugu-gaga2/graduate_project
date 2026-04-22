package com.example.smcom.mapper;

import com.example.smcom.pojo.Building;
import java.util.List;

public interface BuildingMapper {
    int insertSelective(Building record);
    int updateByPrimaryKeySelective(Building record);
    int deleteByPrimaryKey(Long id);
    Building selectByPrimaryKey(Long id);
    List<Building> selectByCommunityId(Long communityId);
    List<Building> selectAll();
    Building selectByCommunityIdAndNo(Long communityId, String buildingNo);
}
