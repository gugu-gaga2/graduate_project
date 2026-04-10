package com.example.smcom.service;

import com.example.smcom.pojo.ParkingRental;
import java.util.List;

public interface ParkingRentalService {
    ParkingRental create(ParkingRental rental);
    ParkingRental getById(Long id);
    ParkingRental getByContractNo(String contractNo);
    List<ParkingRental> getByCustomerId(Long customerId);
    List<ParkingRental> getBySpaceId(Long spaceId);
    List<ParkingRental> getByStatus(Integer status);
    List<ParkingRental> getAll();
    void update(ParkingRental rental);
    void approve(Long id, Long adminId, String adminName);
    void reject(Long id, Long adminId, String adminName, String rejectReason);
    void cancel(Long id);
    void delete(Long id);
}
