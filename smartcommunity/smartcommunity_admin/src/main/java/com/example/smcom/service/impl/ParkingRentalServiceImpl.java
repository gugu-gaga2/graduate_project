package com.example.smcom.service.impl;

import com.example.smcom.exception.BusinessException;
import com.example.smcom.mapper.ParkingRentalMapper;
import com.example.smcom.mapper.ParkingSpaceMapper;
import com.example.smcom.pojo.ParkingRental;
import com.example.smcom.pojo.ParkingSpace;
import com.example.smcom.service.ParkingRentalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ParkingRentalServiceImpl implements ParkingRentalService {

    @Autowired
    private ParkingRentalMapper parkingRentalMapper;

    @Autowired
    private ParkingSpaceMapper parkingSpaceMapper;

    @Override
    @Transactional
    public ParkingRental create(ParkingRental rental) {
        ParkingSpace space = parkingSpaceMapper.selectByPrimaryKey(rental.getSpaceId());
        if (space == null) {
            throw new BusinessException(404, "车位不存在");
        }
        if (space.getStatus() != 0) {
            throw new BusinessException(400, "该车位不可租买");
        }
        
        // 根据交易类型校验并设置价格
        if (rental.getDealType() == 1) {
            // 租赁
            if (space.getRentPrice() == null || space.getRentPrice().compareTo(java.math.BigDecimal.ZERO) <= 0) {
                throw new BusinessException(400, "该车位不支持租赁");
            }
            rental.setDealPrice(space.getRentPrice().multiply(new java.math.BigDecimal(rental.getMonths() != null ? rental.getMonths() : 1)));
        } else if (rental.getDealType() == 2) {
            // 购买
            if (space.getPrice() == null || space.getPrice().compareTo(java.math.BigDecimal.ZERO) <= 0) {
                throw new BusinessException(400, "该车位不支持购买");
            }
            rental.setDealPrice(space.getPrice());
        } else {
            throw new BusinessException(400, "无效的交易类型");
        }
        
        rental.setContractNo("CT" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 4));
        rental.setStatus(0); // 待审核
        rental.setSpaceNo(space.getSpaceNo());
        rental.setPaymentStatus(0); // 未支付
        parkingRentalMapper.insertSelective(rental);
        return rental;
    }

    @Override
    public ParkingRental getById(Long id) {
        return parkingRentalMapper.selectByPrimaryKey(id);
    }

    @Override
    public ParkingRental getByContractNo(String contractNo) {
        return parkingRentalMapper.selectByContractNo(contractNo);
    }

    @Override
    public List<ParkingRental> getByCustomerId(Long customerId) {
        return parkingRentalMapper.selectByCustomerId(customerId);
    }

    @Override
    public List<ParkingRental> getBySpaceId(Long spaceId) {
        return parkingRentalMapper.selectBySpaceId(spaceId);
    }

    @Override
    public List<ParkingRental> getByStatus(Integer status) {
        return parkingRentalMapper.selectByStatus(status);
    }

    @Override
    public List<ParkingRental> getAll() {
        return parkingRentalMapper.selectAll();
    }

    @Override
    @Transactional
    public void update(ParkingRental rental) {
        parkingRentalMapper.updateByPrimaryKeySelective(rental);
    }

    @Override
    @Transactional
    public void approve(Long id, Long adminId, String adminName) {
        ParkingRental rental = getById(id);
        if (rental == null) {
            throw new BusinessException(404, "租买记录不存在");
        }
        if (rental.getStatus() != 0) {
            throw new BusinessException(400, "该申请已处理");
        }
        
        // 更新申请记录状态
        rental.setStatus(1); // 已通过
        rental.setAdminId(adminId);
        rental.setAdminName(adminName);
        parkingRentalMapper.updateByPrimaryKeySelective(rental);
        
        // 更新车位状态和拥有者信息
        ParkingSpace space = parkingSpaceMapper.selectByPrimaryKey(rental.getSpaceId());
        if (space != null) {
            // 根据交易类型设置车位状态：租赁=1，购买=2
            space.setStatus(rental.getDealType() == 1 ? 1 : 2);
            space.setOwnerId(rental.getCustomerId());
            space.setOwnerName(rental.getCustomerName());
            space.setOwnerPhone(rental.getCustomerPhone());
            parkingSpaceMapper.updateByPrimaryKeySelective(space);
        }
    }

    @Override
    @Transactional
    public void reject(Long id, Long adminId, String adminName, String rejectReason) {
        ParkingRental rental = getById(id);
        if (rental == null) {
            throw new BusinessException(404, "租买记录不存在");
        }
        if (rental.getStatus() != 0) {
            throw new BusinessException(400, "该申请已处理");
        }
        
        // 更新申请记录状态为已拒绝(4)
        rental.setStatus(4); // 已拒绝
        rental.setAdminId(adminId);
        rental.setAdminName(adminName);
        rental.setRemark(rejectReason);
        parkingRentalMapper.updateByPrimaryKeySelective(rental);
    }

    @Override
    @Transactional
    public void cancel(Long id) {
        ParkingRental rental = getById(id);
        if (rental == null) {
            throw new BusinessException(404, "租买记录不存在");
        }
        rental.setStatus(3);
        parkingRentalMapper.updateByPrimaryKeySelective(rental);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        parkingRentalMapper.deleteByPrimaryKey(id);
    }
}
