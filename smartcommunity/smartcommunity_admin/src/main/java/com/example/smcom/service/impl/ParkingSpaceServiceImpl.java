package com.example.smcom.service.impl;

import com.example.smcom.exception.BusinessException;
import com.example.smcom.mapper.ParkingSpaceMapper;
import com.example.smcom.pojo.ParkingSpace;
import com.example.smcom.service.ParkingSpaceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ParkingSpaceServiceImpl implements ParkingSpaceService {

    @Autowired
    private ParkingSpaceMapper parkingSpaceMapper;

    @Override
    @Transactional
    public ParkingSpace create(ParkingSpace space) {
        ParkingSpace exist = parkingSpaceMapper.selectBySpaceNo(space.getSpaceNo());
        if (exist != null) {
            throw new BusinessException(400, "车位编号已存在");
        }
        parkingSpaceMapper.insertSelective(space);
        return space;
    }

    @Override
    public ParkingSpace getById(Long id) {
        return parkingSpaceMapper.selectByPrimaryKey(id);
    }

    @Override
    public ParkingSpace getBySpaceNo(String spaceNo) {
        return parkingSpaceMapper.selectBySpaceNo(spaceNo);
    }

    @Override
    public List<ParkingSpace> getByStatus(Integer status) {
        return parkingSpaceMapper.selectByStatus(status);
    }

    @Override
    public List<ParkingSpace> getByOwnerId(Long ownerId) {
        return parkingSpaceMapper.selectByOwnerId(ownerId);
    }

    @Override
    public List<ParkingSpace> getAll() {
        return parkingSpaceMapper.selectAll();
    }

    @Override
    @Transactional
    public void update(ParkingSpace space) {
        parkingSpaceMapper.updateByPrimaryKeySelective(space);
    }

    @Override
    @Transactional
    public void updateStatus(Long id, Integer status) {
        parkingSpaceMapper.updateStatus(id, status);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        parkingSpaceMapper.deleteByPrimaryKey(id);
    }

    @Override
    public int countByStatus(Integer status) {
        return parkingSpaceMapper.countByStatus(status);
    }
}
