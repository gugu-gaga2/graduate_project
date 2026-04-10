package com.example.smcom.service;

import com.example.smcom.pojo.Building;
import java.util.List;

public interface BuildingService {
    Building create(Building building);
    Building getById(Long id);
    List<Building> getByCommunityId(Long communityId);
    List<Building> getAll();
    void update(Building building);
    void delete(Long id);
}
