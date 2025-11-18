package com.azer.nettydemo.controller;

import com.azer.nettydemo.entity.User;
import com.azer.nettydemo.mapper.UserMapper;
import com.azer.nettydemo.service.UserService;
import com.azer.nettydemo.utils.ResponseResult;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Resource
    private UserMapper userMapper;

    @Resource
    private UserService userService;

    /**
     * 用户登录
     * @param username 用户名
     * @return 登录结果
     */
    @PostMapping("/login")
    public ResponseResult login(@RequestParam String username) {
        User user = userService.findByUsername(username);

        if (user == null) {
            return ResponseResult.errorResult(400, "用户不存在");
        }

        return ResponseResult.okResult(user);
    }

    /**
     * 获取所有用户
     * @return 用户列表
     */
    @GetMapping("/list")
    public ResponseResult getAllUsers() {
        List<User> users = userMapper.selectList(null);
        return ResponseResult.okResult(users);
    }
}
