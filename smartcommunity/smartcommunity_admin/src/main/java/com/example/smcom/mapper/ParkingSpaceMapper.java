package com.example.smcom.mapper;

import com.example.smcom.pojo.ParkingSpace;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface ParkingSpaceMapper {
    int insertSelective(ParkingSpace record);
    int updateByPrimaryKeySelective(ParkingSpace record);
    int deleteByPrimaryKey(Long id);
    ParkingSpace selectByPrimaryKey(Long id);
    ParkingSpace selectBySpaceNo(String spaceNo);
    List<ParkingSpace> selectByStatus(Integer status);
    List<ParkingSpace> selectByOwnerId(Long ownerId);
    List<ParkingSpace> selectAll();
    int countByStatus(Integer status);
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
}
