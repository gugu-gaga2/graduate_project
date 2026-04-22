package com.example.smcom.service;

import com.example.smcom.dto.CommunityCreateRequest;
import com.example.smcom.pojo.Community;
import java.util.List;

public interface CommunityService {
    Community create(Community community);
    Community createWithBuildings(CommunityCreateRequest request);
    Community getById(Long id);
    Community getByCode(String code);
    List<Community> getByStatus(Integer status);
    List<Community> getAll();
    void update(Community community);
    void updateStatus(Long id, Integer status);
    void delete(Long id);
}
