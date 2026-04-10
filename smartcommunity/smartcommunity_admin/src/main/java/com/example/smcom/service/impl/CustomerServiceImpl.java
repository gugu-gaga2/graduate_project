package com.example.smcom.service.impl;

import com.example.smcom.dto.LoginRequest;
import com.example.smcom.dto.LoginResponse;
import com.example.smcom.dto.RegisterRequest;
import com.example.smcom.dto.RegisterResponse;
import com.example.smcom.exception.BusinessException;
import com.example.smcom.mapper.CustomerMapper;
import com.example.smcom.pojo.Customer;
import com.example.smcom.service.CustomerService;
import com.example.smcom.util.JwtUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * 普通用户服务实现类
 */
@Service
public class CustomerServiceImpl implements CustomerService {

    @Autowired
    private CustomerMapper customerMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public LoginResponse login(LoginRequest request) {
        // 1. 查询用户
        Customer customer = customerMapper.selectByUserName(request.getUserName());
        if (customer == null) {
            throw new BusinessException(400, "用户名或密码错误");
        }

        // 2. 校验密码
        if (!passwordEncoder.matches(request.getPassword(), customer.getPassword())) {
            throw new BusinessException(400, "用户名或密码错误");
        }

        // 3. 校验状态
        if (customer.getStatus() == null || customer.getStatus() != 1) {
            throw new BusinessException(400, "账号已被禁用");
        }

        // 4. 生成Token
        String token = jwtUtil.generateToken(customer.getId(), customer.getUserName(), customer.getRole());

        // 5. 构建响应
        LoginResponse.UserInfo userInfo = LoginResponse.UserInfo.builder()
                .id(customer.getId())
                .username(customer.getUserName())
                .realName(customer.getRealName())
                .phone(customer.getPhone())
                .email(customer.getEmail())
                .role(customer.getRole())
                .userType("customer")
                .build();

        return LoginResponse.builder()
                .token(token)
                .user(userInfo)
                .build();
    }

    @Override
    @Transactional
    public RegisterResponse register(RegisterRequest request) {
        // 1. 校验用户名是否已存在
        Customer existCustomer = customerMapper.selectByUserName(request.getUserName());
        if (existCustomer != null) {
            throw new BusinessException(400, "用户名已存在");
        }

        // 2. 创建用户
        Customer customer = new Customer();
        BeanUtils.copyProperties(request, customer);
        customer.setPassword(passwordEncoder.encode(request.getPassword()));
        customer.setStatus(1);
        customer.setRole("user");  // 设置默认角色为普通用户
        customer.setCreateTime(new Date());

        customerMapper.insertSelective(customer);

        // 3. 构建响应
        return RegisterResponse.builder()
                .id(customer.getId())
                .userName(customer.getUserName())
                .realName(customer.getRealName())
                .phone(customer.getPhone())
                .email(customer.getEmail())
                .role(customer.getRole())
                .userType("customer")
                .build();
    }

    @Override
    public Customer getByUserName(String userName) {
        return customerMapper.selectByUserName(userName);
    }

    @Override
    public Customer getById(Long id) {
        return customerMapper.selectByPrimaryKey(id);
    }

    @Override
    public List<Customer> getAll() {
        return customerMapper.selectAll();
    }

    @Override
    public List<Customer> selectByKeyword(String keyword) {
        return customerMapper.selectByKeyword(keyword);
    }

    @Override
    @Transactional
    public void update(Customer customer) {
        customerMapper.updateByPrimaryKeySelective(customer);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        customerMapper.deleteByPrimaryKey(id);
    }

    @Override
    @Transactional
    public void updatePassword(Long id, String oldPassword, String newPassword) {
        Customer customer = customerMapper.selectByPrimaryKey(id);
        if (customer == null) {
            throw new BusinessException(404, "用户不存在");
        }
        if (!passwordEncoder.matches(oldPassword, customer.getPassword())) {
            throw new BusinessException(400, "原密码错误");
        }
        customer.setPassword(passwordEncoder.encode(newPassword));
        customerMapper.updateByPrimaryKeySelective(customer);
    }
}
