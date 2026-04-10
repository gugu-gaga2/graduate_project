package com.example.smcom.service.impl;

import com.example.smcom.exception.BusinessException;
import com.example.smcom.mapper.BuildingMapper;
import com.example.smcom.pojo.Building;
import com.example.smcom.service.BuildingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BuildingServiceImpl implements BuildingService {

    @Autowired
    private BuildingMapper buildingMapper;

    @Override
    @Transactional
    public Building create(Building building) {
        buildingMapper.insertSelective(building);
        return building;
    }

    @Override
    public Building getById(Long id) {
        return buildingMapper.selectByPrimaryKey(id);
    }

    @Override
    public List<Building> getByCommunityId(Long communityId) {
        return buildingMapper.selectByCommunityId(communityId);
    }

    @Override
    public List<Building> getAll() {
        return buildingMapper.selectAll();
    }

    @Override
    @Transactional
    public void update(Building building) {
        buildingMapper.updateByPrimaryKeySelective(building);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        buildingMapper.deleteByPrimaryKey(id);
    }
}
