package com.example.smcom.service;

import com.example.smcom.pojo.Resident;
import java.util.List;

public interface ResidentService {
    Resident create(Resident resident);
    Resident getById(Long id);
    Resident getByIdCard(String idCard);
    List<Resident> getByCommunityId(Long communityId);
    List<Resident> getByHouseId(Long houseId);
    List<Resident> getByName(String name);
    List<Resident> getAll();
    void update(Resident resident);
    void delete(Long id);
}
