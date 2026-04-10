package com.example.smcom.service.impl;

import com.example.smcom.mapper.UnitMapper;
import com.example.smcom.pojo.Unit;
import com.example.smcom.service.UnitService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UnitServiceImpl implements UnitService {

    @Autowired
    private UnitMapper unitMapper;

    @Override
    @Transactional
    public Unit create(Unit unit) {
        unitMapper.insertSelective(unit);
        return unit;
    }

    @Override
    public Unit getById(Long id) {
        return unitMapper.selectByPrimaryKey(id);
    }

    @Override
    public List<Unit> getByBuildingId(Long buildingId) {
        return unitMapper.selectByBuildingId(buildingId);
    }

    @Override
    public List<Unit> getAll() {
        return unitMapper.selectAll();
    }

    @Override
    @Transactional
    public void update(Unit unit) {
        unitMapper.updateByPrimaryKeySelective(unit);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        unitMapper.deleteByPrimaryKey(id);
    }
}
