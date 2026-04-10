package com.example.smcom.service.impl;

import com.example.smcom.mapper.HouseMapper;
import com.example.smcom.pojo.House;
import com.example.smcom.service.HouseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class HouseServiceImpl implements HouseService {

    @Autowired
    private HouseMapper houseMapper;

    @Override
    @Transactional
    public House create(House house) {
        houseMapper.insertSelective(house);
        return house;
    }

    @Override
    public House getById(Long id) {
        return houseMapper.selectByPrimaryKey(id);
    }

    @Override
    public List<House> getByUnitId(Long unitId) {
        return houseMapper.selectByUnitId(unitId);
    }

    @Override
    public List<House> getByBuildingId(Long buildingId) {
        return houseMapper.selectByBuildingId(buildingId);
    }

    @Override
    public List<House> getByCommunityId(Long communityId) {
        return houseMapper.selectByCommunityId(communityId);
    }

    @Override
    public List<House> getByOwnerId(Long ownerId) {
        return houseMapper.selectByOwnerId(ownerId);
    }

    @Override
    public List<House> getAll() {
        return houseMapper.selectAll();
    }

    @Override
    public List<House> getAvailable() {
        return houseMapper.selectAvailable();
    }

    @Override
    @Transactional
    public void update(House house) {
        houseMapper.updateByPrimaryKeySelective(house);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        houseMapper.deleteByPrimaryKey(id);
    }
}
