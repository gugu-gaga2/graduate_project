package com.example.smcom.service.impl;

import com.example.smcom.exception.BusinessException;
import com.example.smcom.mapper.CustomerMapper;
import com.example.smcom.mapper.HouseMapper;
import com.example.smcom.mapper.HouseRentalMapper;
import com.example.smcom.mapper.ResidentMapper;
import com.example.smcom.pojo.Customer;
import com.example.smcom.pojo.House;
import com.example.smcom.pojo.HouseRental;
import com.example.smcom.pojo.Resident;
import com.example.smcom.service.HouseRentalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
public class HouseRentalServiceImpl implements HouseRentalService {

    @Autowired
    private HouseRentalMapper houseRentalMapper;

    @Autowired
    private HouseMapper houseMapper;

    @Autowired
    private ResidentMapper residentMapper;

    @Autowired
    private CustomerMapper customerMapper;

    @Override
    @Transactional
    public HouseRental create(HouseRental rental) {
        House house = houseMapper.selectByPrimaryKey(rental.getHouseId());
        if (house == null) {
            throw new BusinessException(404, "房屋不存在");
        }
        if (house.getStatus() != 0) {
            throw new BusinessException(400, "该房屋不可租买");
        }

        // 根据交易类型校验并设置价格
        if (rental.getDealType() == 1) {
            // 租赁
            if (house.getRentPrice() == null || house.getRentPrice().compareTo(BigDecimal.ZERO) <= 0) {
                throw new BusinessException(400, "该房屋不支持租赁");
            }
            int months = rental.getMonths() != null ? rental.getMonths() : 1;
            rental.setDealPrice(house.getRentPrice().multiply(new BigDecimal(months)));
        } else if (rental.getDealType() == 2) {
            // 购买
            if (house.getSalePrice() == null || house.getSalePrice().compareTo(BigDecimal.ZERO) <= 0) {
                throw new BusinessException(400, "该房屋不支持购买");
            }
            rental.setDealPrice(house.getSalePrice());
        } else {
            throw new BusinessException(400, "无效的交易类型");
        }

        // 生成合同编号
        rental.setContractNo("HR" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 4));
        rental.setStatus(0); // 待审核
        rental.setHouseNo(house.getHouseNo());
        rental.setCommunityId(house.getCommunityId());
        rental.setPaymentStatus(0); // 未支付

        // 从Customer表查询真实姓名
        if (rental.getCustomerId() != null) {
            Customer customer = customerMapper.selectByPrimaryKey(rental.getCustomerId());
            if (customer != null && customer.getRealName() != null) {
                rental.setCustomerName(customer.getRealName());
            }
        }

        houseRentalMapper.insertSelective(rental);
        return rental;
    }

    @Override
    public HouseRental getById(Long id) {
        return houseRentalMapper.selectByPrimaryKey(id);
    }

    @Override
    public HouseRental getByContractNo(String contractNo) {
        return houseRentalMapper.selectByContractNo(contractNo);
    }

    @Override
    public List<HouseRental> getByCustomerId(Long customerId) {
        return houseRentalMapper.selectByCustomerId(customerId);
    }

    @Override
    public List<HouseRental> getByHouseId(Long houseId) {
        return houseRentalMapper.selectByHouseId(houseId);
    }

    @Override
    public List<HouseRental> getByCommunityId(Long communityId) {
        return houseRentalMapper.selectByCommunityId(communityId);
    }

    @Override
    public List<HouseRental> getByStatus(Integer status) {
        return houseRentalMapper.selectByStatus(status);
    }

    @Override
    public List<HouseRental> getAll() {
        return houseRentalMapper.selectAll();
    }

    @Override
    @Transactional
    public void update(HouseRental rental) {
        houseRentalMapper.updateByPrimaryKeySelective(rental);
    }

    @Override
    @Transactional
    public void approve(Long id, Long adminId, String adminName) {
        HouseRental rental = getById(id);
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
        houseRentalMapper.updateByPrimaryKeySelective(rental);

        // 更新房屋状态和拥有者信息
        House house = houseMapper.selectByPrimaryKey(rental.getHouseId());
        if (house != null) {
            // 根据交易类型设置房屋状态：租赁=3，购买=2
            house.setStatus(rental.getDealType() == 1 ? 3 : 2);
            house.setOwnerId(rental.getCustomerId());
            house.setOwnerName(rental.getCustomerName());
            house.setOwnerPhone(rental.getCustomerPhone());
            houseMapper.updateByPrimaryKeySelective(house);

            // 自动将用户添加到居民列表
            addCustomerToResident(rental, house);
        }

        // 更新用户类型为居民（userType=1）
        updateCustomerToResident(rental.getCustomerId());
    }

    @Override
    @Transactional
    public void reject(Long id, Long adminId, String adminName, String rejectReason) {
        HouseRental rental = getById(id);
        if (rental == null) {
            throw new BusinessException(404, "租买记录不存在");
        }
        if (rental.getStatus() != 0) {
            throw new BusinessException(400, "该申请已处理");
        }

        rental.setStatus(4); // 已拒绝
        rental.setAdminId(adminId);
        rental.setAdminName(adminName);
        rental.setRemark(rejectReason);
        houseRentalMapper.updateByPrimaryKeySelective(rental);
    }

    @Override
    @Transactional
    public void cancel(Long id) {
        HouseRental rental = getById(id);
        if (rental == null) {
            throw new BusinessException(404, "租买记录不存在");
        }
        rental.setStatus(3);
        houseRentalMapper.updateByPrimaryKeySelective(rental);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        houseRentalMapper.deleteByPrimaryKey(id);
    }

    /**
     * 将用户自动添加到居民列表
     */
    private void addCustomerToResident(HouseRental rental, House house) {
        // 检查该用户是否已经是该房屋的居民
        List<Resident> existingResidents = residentMapper.selectByHouseId(house.getId());
        for (Resident r : existingResidents) {
            // 如果已存在同名居民，不重复添加
            if (rental.getCustomerName() != null && rental.getCustomerName().equals(r.getName())) {
                return;
            }
        }

        // 创建新的居民记录
        Resident resident = new Resident();
        resident.setCommunityId(house.getCommunityId());
        resident.setHouseId(house.getId());
        resident.setName(rental.getCustomerName());
        resident.setPhone(rental.getCustomerPhone());

        // 根据交易类型设置居住类型：购买=业主，租赁=租户
        if (rental.getDealType() == 2) {
            resident.setResidentType(1); // 业主
            resident.setIsOwner(1);
        } else {
            resident.setResidentType(2); // 租户
            resident.setIsOwner(0);
        }

        resident.setMoveInDate(new Date());
        resident.setStatus(1); // 居住中
        resident.setRemark("通过房屋租买系统自动录入");

        residentMapper.insertSelective(resident);
    }

    /**
     * 更新用户类型为居民（userType=1）
     */
    private void updateCustomerToResident(Long customerId) {
        if (customerId == null) return;
        Customer customer = customerMapper.selectByPrimaryKey(customerId);
        if (customer != null) {
            // 只有非工作人员才更新为居民（工作人员保持userType=2）
            if (customer.getUserType() == null || customer.getUserType() != 2) {
                customer.setUserType(1);
                customerMapper.updateByPrimaryKeySelective(customer);
            }
        }
    }
}