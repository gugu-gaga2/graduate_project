package com.example.smcom.service;

import com.example.smcom.pojo.HouseRental;
import java.util.List;

public interface HouseRentalService {
    HouseRental create(HouseRental rental);
    HouseRental getById(Long id);
    HouseRental getByContractNo(String contractNo);
    List<HouseRental> getByCustomerId(Long customerId);
    List<HouseRental> getByHouseId(Long houseId);
    List<HouseRental> getByCommunityId(Long communityId);
    List<HouseRental> getByStatus(Integer status);
    List<HouseRental> getAll();
    void update(HouseRental rental);
    void approve(Long id, Long adminId, String adminName);
    void reject(Long id, Long adminId, String adminName, String rejectReason);
    void cancel(Long id);
    void delete(Long id);
}