package com.example.smcom.service.impl;

import com.example.smcom.dto.CommunityCreateRequest;
import com.example.smcom.exception.BusinessException;
import com.example.smcom.mapper.BuildingMapper;
import com.example.smcom.mapper.CommunityMapper;
import com.example.smcom.pojo.Building;
import com.example.smcom.pojo.Community;
import com.example.smcom.service.CommunityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CommunityServiceImpl implements CommunityService {

    @Autowired
    private CommunityMapper communityMapper;

    @Autowired
    private BuildingMapper buildingMapper;

    @Override
    @Transactional
    public Community create(Community community) {
        Community exist = communityMapper.selectByCode(community.getCode());
        if (exist != null) {
            throw new BusinessException(400, "社区编码已存在");
        }
        communityMapper.insertSelective(community);
        return community;
    }

    @Override
    @Transactional
    public Community createWithBuildings(CommunityCreateRequest request) {
        // 1. 创建社区
        Community community = new Community();
        community.setName(request.getName());
        community.setCode(request.getCode());
        community.setAddress(request.getAddress());
        community.setTotalArea(request.getTotalArea());
        community.setDeveloper(request.getDeveloper());
        community.setPropertyCompany(request.getPropertyCompany());
        community.setContactPhone(request.getContactPhone());
        community.setDescription(request.getDescription());
        community.setStatus(request.getStatus() != null ? request.getStatus() : 1);
        
        // 检查编码唯一性
        Community exist = communityMapper.selectByCode(community.getCode());
        if (exist != null) {
            throw new BusinessException(400, "社区编码已存在");
        }
        
        communityMapper.insertSelective(community);
        
        // 2. 批量创建楼栋
        if (request.getBuildings() != null && !request.getBuildings().isEmpty()) {
            int totalBuildings = 0;
            int totalHouseholds = 0;
            
            for (CommunityCreateRequest.BuildingInfo buildingInfo : request.getBuildings()) {
                Building building = new Building();
                building.setCommunityId(community.getId());
                building.setBuildingNo(buildingInfo.getBuildingNo());
                building.setBuildingName(buildingInfo.getBuildingName());
                building.setBuildingType(buildingInfo.getBuildingType() != null ? buildingInfo.getBuildingType() : 1);
                building.setTotalFloors(buildingInfo.getTotalFloors());
                building.setTotalUnits(buildingInfo.getTotalUnits());
                
                // 计算楼栋总户数 = 楼层数 × 单元数 × 每层户数
                int floors = buildingInfo.getTotalFloors() != null ? buildingInfo.getTotalFloors() : 0;
                int units = buildingInfo.getTotalUnits() != null ? buildingInfo.getTotalUnits() : 0;
                int householdsPerFloor = buildingInfo.getHouseholdsPerFloor() != null ? buildingInfo.getHouseholdsPerFloor() : 0;
                int buildingHouseholds = floors * units * householdsPerFloor;
                
                building.setTotalHouseholds(buildingHouseholds);
                building.setBuildYear(buildingInfo.getBuildYear());
                building.setStatus(1);
                
                buildingMapper.insertSelective(building);
                
                totalBuildings++;
                totalHouseholds += buildingHouseholds;
            }
            
            // 3. 更新社区统计信息
            community.setTotalBuildings(totalBuildings);
            community.setTotalHouseholds(totalHouseholds);
            communityMapper.updateByPrimaryKeySelective(community);
        }
        
        return community;
    }

    @Override
    public Community getById(Long id) {
        return communityMapper.selectByPrimaryKey(id);
    }

    @Override
    public Community getByCode(String code) {
        return communityMapper.selectByCode(code);
    }

    @Override
    public List<Community> getByStatus(Integer status) {
        return communityMapper.selectByStatus(status);
    }

    @Override
    public List<Community> getAll() {
        return communityMapper.selectAll();
    }

    @Override
    @Transactional
    public void update(Community community) {
        communityMapper.updateByPrimaryKeySelective(community);
    }

    @Override
    @Transactional
    public void updateStatus(Long id, Integer status) {
        Community community = getById(id);
        if (community == null) {
            throw new BusinessException(404, "社区不存在");
        }
        community.setStatus(status);
        communityMapper.updateByPrimaryKeySelective(community);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        communityMapper.deleteByPrimaryKey(id);
    }
}
