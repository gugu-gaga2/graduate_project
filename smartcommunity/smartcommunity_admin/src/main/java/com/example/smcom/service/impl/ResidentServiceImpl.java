package com.example.smcom.service.impl;

import com.example.smcom.exception.BusinessException;
import com.example.smcom.mapper.ResidentMapper;
import com.example.smcom.pojo.Resident;
import com.example.smcom.service.ResidentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ResidentServiceImpl implements ResidentService {

    @Autowired
    private ResidentMapper residentMapper;

    @Override
    @Transactional
    public Resident create(Resident resident) {
        if (resident.getIdCard() != null) {
            Resident exist = residentMapper.selectByIdCard(resident.getIdCard());
            if (exist != null) {
                throw new BusinessException(400, "该身份证号已登记");
            }
        }
        residentMapper.insertSelective(resident);
        return resident;
    }

    @Override
    public Resident getById(Long id) {
        return residentMapper.selectByPrimaryKey(id);
    }

    @Override
    public Resident getByIdCard(String idCard) {
        return residentMapper.selectByIdCard(idCard);
    }

    @Override
    public List<Resident> getByCommunityId(Long communityId) {
        return residentMapper.selectByCommunityId(communityId);
    }

    @Override
    public List<Resident> getByHouseId(Long houseId) {
        return residentMapper.selectByHouseId(houseId);
    }

    @Override
    public List<Resident> getByName(String name) {
        return residentMapper.selectByName(name);
    }

    @Override
    public List<Resident> getAll() {
        return residentMapper.selectAll();
    }

    @Override
    @Transactional
    public void update(Resident resident) {
        residentMapper.updateByPrimaryKeySelective(resident);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        residentMapper.deleteByPrimaryKey(id);
    }
}
