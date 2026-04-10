package com.example.smcom.service;

import com.example.smcom.pojo.ParkingSpace;
import java.util.List;

public interface ParkingSpaceService {
    ParkingSpace create(ParkingSpace space);
    ParkingSpace getById(Long id);
    ParkingSpace getBySpaceNo(String spaceNo);
    List<ParkingSpace> getByStatus(Integer status);
    List<ParkingSpace> getByOwnerId(Long ownerId);
    List<ParkingSpace> getAll();
    void update(ParkingSpace space);
    void updateStatus(Long id, Integer status);
    void delete(Long id);
    int countByStatus(Integer status);
}
