package com.example.smcom.mapper;

import com.example.smcom.pojo.HouseRental;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface HouseRentalMapper {
    int insertSelective(HouseRental record);
    int updateByPrimaryKeySelective(HouseRental record);
    int deleteByPrimaryKey(Long id);
    HouseRental selectByPrimaryKey(Long id);
    HouseRental selectByContractNo(String contractNo);
    List<HouseRental> selectByCustomerId(Long customerId);
    List<HouseRental> selectByHouseId(Long houseId);
    List<HouseRental> selectByCommunityId(Long communityId);
    List<HouseRental> selectByStatus(Integer status);
    List<HouseRental> selectAll();
}