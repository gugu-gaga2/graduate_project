package com.example.smcom.service.impl;

import com.example.smcom.dto.LoginRequest;
import com.example.smcom.dto.LoginResponse;
import com.example.smcom.dto.RegisterRequest;
import com.example.smcom.dto.RegisterResponse;
import com.example.smcom.exception.BusinessException;
import com.example.smcom.mapper.AdminMapper;
import com.example.smcom.pojo.Admin;
import com.example.smcom.service.AdminService;
import com.example.smcom.util.JwtUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

/**
 * 管理员服务实现类
 */
@Service
public class AdminServiceImpl implements AdminService {

    @Autowired
    private AdminMapper adminMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public LoginResponse login(LoginRequest request) {
        // 1. 查询用户
        Admin admin = adminMapper.selectByUserName(request.getUserName());
        if (admin == null) {
            throw new BusinessException(400, "用户名或密码错误");
        }

        // 2. 校验密码
        if (!passwordEncoder.matches(request.getPassword(), admin.getPassword())) {
            throw new BusinessException(400, "用户名或密码错误");
        }

        // 3. 校验状态
        if (admin.getStatus() == null || admin.getStatus() != 1) {
            throw new BusinessException(400, "账号已被禁用");
        }

        // 4. 生成Token
        String token = jwtUtil.generateToken(admin.getId(), admin.getUserName(), admin.getRole());

        // 5. 构建响应
        LoginResponse.UserInfo userInfo = LoginResponse.UserInfo.builder()
                .id(admin.getId())
                .username(admin.getUserName())
                .realName(admin.getRealName())
                .phone(admin.getPhone())
                .email(admin.getEmail())
                .role(admin.getRole())
                .userType("admin")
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
        Admin existAdmin = adminMapper.selectByUserName(request.getUserName());
        if (existAdmin != null) {
            throw new BusinessException(400, "用户名已存在");
        }

        // 2. 创建管理员
        Admin admin = new Admin();
        BeanUtils.copyProperties(request, admin);
        admin.setPassword(passwordEncoder.encode(request.getPassword()));
        admin.setStatus(1);
        admin.setRole("admin");  // 设置默认角色
        admin.setCreateTime(new Date());

        adminMapper.insertSelective(admin);

        // 3. 构建响应
        return RegisterResponse.builder()
                .id(admin.getId())
                .userName(admin.getUserName())
                .realName(admin.getRealName())
                .phone(admin.getPhone())
                .email(admin.getEmail())
                .role(admin.getRole())
                .userType("admin")
                .build();
    }

    @Override
    public Admin getByUserName(String userName) {
        return adminMapper.selectByUserName(userName);
    }

    @Override
    public Admin getById(Long id) {
        return adminMapper.selectByPrimaryKey(id);
    }

    @Override
    @Transactional
    public void update(Admin admin) {
        adminMapper.updateByPrimaryKeySelective(admin);
    }

    @Override
    @Transactional
    public void updatePassword(Long id, String oldPassword, String newPassword) {
        Admin admin = adminMapper.selectByPrimaryKey(id);
        if (admin == null) {
            throw new BusinessException(404, "用户不存在");
        }
        if (!passwordEncoder.matches(oldPassword, admin.getPassword())) {
            throw new BusinessException(400, "原密码错误");
        }
        admin.setPassword(passwordEncoder.encode(newPassword));
        adminMapper.updateByPrimaryKeySelective(admin);
    }
}
