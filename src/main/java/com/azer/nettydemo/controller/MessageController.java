package com.azer.nettydemo.controller;

import com.azer.nettydemo.entity.Message;
import com.azer.nettydemo.mapper.MessageMapper;
import com.azer.nettydemo.utils.ResponseResult;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/message")
public class MessageController {

    @Resource
    private MessageMapper messageMapper;

    /**
     * 获取所有公共聊天消息
     * @return 消息列表
     */
    @GetMapping("/public")
    public ResponseResult getPublicMessages() {
        List<Message> messages = messageMapper.selectList(null);
        return ResponseResult.okResult(messages);
    }
}
