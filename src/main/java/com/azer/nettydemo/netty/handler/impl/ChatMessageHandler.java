package com.azer.nettydemo.netty.handler.impl;

import com.alibaba.fastjson2.JSONObject;
import com.alibaba.fastjson2.JSON;
import com.azer.nettydemo.entity.Message;
import com.azer.nettydemo.enums.ImMsgCodeEnum;
import com.azer.nettydemo.mapper.MessageMapper;
import com.azer.nettydemo.netty.WebSocketServerHandler;
import com.azer.nettydemo.netty.handler.WebSocketMessageHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 公共聊天消息处理器
 * 处理公共聊天消息，保存消息到数据库并向所有在线用户广播
 */
@Component
public class ChatMessageHandler implements WebSocketMessageHandler {

    @Resource
    private MessageMapper messageMapper;

    @Override
    public void handle(ChannelHandlerContext ctx, JSONObject jsonObject) {
        String username = WebSocketServerHandler.channelUsers.get(ctx.channel());
        if (username == null) {
            return;
        }

        String content = jsonObject.getString("content");

        // 保存消息到数据库
        Message message = new Message();
        message.setSender(username);
        message.setContent(content);
        message.setType(ImMsgCodeEnum.CHAT.getType());
        message.setCreateTime(LocalDateTime.now());
        messageMapper.insert(message);

        // 广播消息给所有用户
        Map<String, Object> chatMap = new HashMap<>();
        chatMap.put("type", ImMsgCodeEnum.CHAT.getType());
        chatMap.put("sender", username);
        chatMap.put("content", content);
        chatMap.put("createTime", LocalDateTime.now());

        broadcast(JSON.toJSONString(chatMap));
    }

    /**
     * 广播消息给所有在线用户
     */
    private void broadcast(String message) {
        WebSocketServerHandler.channels.writeAndFlush(new TextWebSocketFrame(message));
    }
}
