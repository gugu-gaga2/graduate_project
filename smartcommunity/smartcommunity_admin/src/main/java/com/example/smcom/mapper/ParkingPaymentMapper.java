package com.example.smcom.mapper;

import com.example.smcom.pojo.ParkingPayment;
import java.util.List;

public interface ParkingPaymentMapper {
    int insertSelective(ParkingPayment record);
    int updateByPrimaryKeySelective(ParkingPayment record);
    int deleteByPrimaryKey(Long id);
    ParkingPayment selectByPrimaryKey(Long id);
    ParkingPayment selectByPaymentNo(String paymentNo);
    List<ParkingPayment> selectByRentalId(Long rentalId);
}
