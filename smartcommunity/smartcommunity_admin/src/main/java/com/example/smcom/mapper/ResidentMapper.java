package com.example.smcom.mapper;

import com.example.smcom.pojo.Resident;
import java.util.List;

public interface ResidentMapper {
    int insertSelective(Resident record);
    int updateByPrimaryKeySelective(Resident record);
    int deleteByPrimaryKey(Long id);
    Resident selectByPrimaryKey(Long id);
    Resident selectByIdCard(String idCard);
    List<Resident> selectByCommunityId(Long communityId);
    List<Resident> selectByHouseId(Long houseId);
    List<Resident> selectByName(String name);
    List<Resident> selectAll();
}
