package com.azer.nettydemo.controller;

import com.azer.nettydemo.entity.Sender;
import com.azer.nettydemo.mapper.SenderMapper;
import com.azer.nettydemo.utils.ResponseResult;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sender")
public class SenderController {

    @Resource
    private SenderMapper senderMapper;

    /**
     * 获取用户之间的私聊消息
     * @param user1 用户1
     * @param user2 用户2
     * @return 私聊消息列表
     */
    @GetMapping("/private")
    public ResponseResult getPrivateMessages(@RequestParam String user1, @RequestParam String user2) {
        List<Sender> messages = senderMapper.selectList(
            new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Sender>()
                .and(wrapper -> wrapper.eq("sender", user1).eq("username", user2))
                .or(wrapper -> wrapper.eq("sender", user2).eq("username", user1))
        );

        return ResponseResult.okResult(messages);
    }
}
