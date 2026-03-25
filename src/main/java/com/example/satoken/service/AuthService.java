package com.example.satoken.service;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.satoken.entity.User;
import com.example.satoken.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    @Autowired
    private UserMapper userMapper;

    public User login(String username, String password) {
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq("username", username).eq("password", password);
        User user = userMapper.selectOne(wrapper);

        if (user != null) {
            // 登录并绑定租户信息到sa-token
            StpUtil.login(user.getId());
            StpUtil.getSession().set("tenantId", user.getTenantId());
            StpUtil.getSession().set("username", user.getUsername());
            StpUtil.getSession().set("role", user.getRole());
        }

        return user;
    }
}
