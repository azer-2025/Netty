package com.azer.nettydemo.service;

import com.azer.nettydemo.entity.User;
import com.azer.nettydemo.mapper.UserMapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Resource
    private UserMapper userMapper;

    /**
     * 根据用户名查找用户
     * @param username 用户名
     * @return 用户对象，如果不存在返回null
     */
    public User findByUsername(String username) {
        return userMapper.selectOne(new QueryWrapper<User>()
                .eq("username", username));
    }

    /**
     * 检查用户是否存在
     * @param username 用户名
     * @return 存在返回true，否则返回false
     */
    public boolean existsByUsername(String username) {
        return userMapper.selectCount(new QueryWrapper<User>()
                .eq("username", username)) > 0;
    }
}
