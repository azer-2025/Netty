package com.azer.nettydemo.netty.handler.impl;

import com.alibaba.fastjson2.JSONObject;
import com.alibaba.fastjson2.JSON;
import com.azer.nettydemo.entity.Sender;
import com.azer.nettydemo.mapper.SenderMapper;
import com.azer.nettydemo.netty.WebSocketServerHandler;
import com.azer.nettydemo.netty.handler.WebSocketMessageHandler;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 私聊消息处理器
 * 处理用户之间的私聊消息，只发送给指定的目标用户
 */
@Component
public class PrivateChatMessageHandler implements WebSocketMessageHandler {

    @Resource
    private SenderMapper senderMapper;

    @Override
    public void handle(ChannelHandlerContext ctx, JSONObject jsonObject) {
        String username = WebSocketServerHandler.channelUsers.get(ctx.channel());
        if (username == null) {
            return;
        }

        String targetUser = jsonObject.getString("targetUser");
        String content = jsonObject.getString("content");

        // 保存私聊消息到数据库
        Sender sender = new Sender();
        sender.setSender(username);
        sender.setUsername(targetUser);
        sender.setContent(content);
        sender.setCreateTime(LocalDateTime.now());
        senderMapper.insert(sender);

        // 发送给目标用户
        Channel targetChannel = WebSocketServerHandler.userChannels.get(targetUser);
        Map<String, Object> privateChatMap = new HashMap<>();
        privateChatMap.put("type", "PRIVATE_CHAT");
        privateChatMap.put("sender", username);
        privateChatMap.put("targetUser", targetUser);
        privateChatMap.put("content", content);
        privateChatMap.put("createTime", LocalDateTime.now());
        if (targetChannel != null && targetChannel.isActive()) {

            targetChannel.writeAndFlush(new TextWebSocketFrame(JSON.toJSONString(privateChatMap)));
        }

        ctx.channel().writeAndFlush(new TextWebSocketFrame(JSON.toJSONString(privateChatMap)));
    }
}
