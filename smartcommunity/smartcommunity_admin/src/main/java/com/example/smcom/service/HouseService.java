package com.example.smcom.service;

import com.example.smcom.pojo.House;
import java.util.List;

public interface HouseService {
    House create(House house);
    House getById(Long id);
    List<House> getByUnitId(Long unitId);
    List<House> getByBuildingId(Long buildingId);
    List<House> getByCommunityId(Long communityId);
    List<House> getByOwnerId(Long ownerId);
    List<House> getAll();
    List<House> getAvailable();
    void update(House house);
    void delete(Long id);
}
