package com.example.satoken.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.satoken.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
