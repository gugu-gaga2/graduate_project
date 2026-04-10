package com.example.smcom.mapper;

import com.example.smcom.pojo.ParkingRental;
import java.util.List;

public interface ParkingRentalMapper {
    int insertSelective(ParkingRental record);
    int updateByPrimaryKeySelective(ParkingRental record);
    int deleteByPrimaryKey(Long id);
    ParkingRental selectByPrimaryKey(Long id);
    ParkingRental selectByContractNo(String contractNo);
    List<ParkingRental> selectByCustomerId(Long customerId);
    List<ParkingRental> selectBySpaceId(Long spaceId);
    List<ParkingRental> selectByStatus(Integer status);
    List<ParkingRental> selectAll();
}
