package com.azer.nettydemo.netty.handler.impl;

import com.alibaba.fastjson2.JSONObject;
import com.azer.nettydemo.netty.WebSocketServerHandler;
import com.azer.nettydemo.netty.handler.WebSocketMessageHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 登录消息处理器
 * 处理用户登录请求，验证用户身份并建立用户与通道的关联
 */
@Component
public class LoginMessageHandler implements WebSocketMessageHandler {

    @Override
    public void handle(ChannelHandlerContext ctx, JSONObject jsonObject) {
        String username = jsonObject.getString("username");
        Map<String, Object> result = new HashMap<>();

        if (username != null && !username.trim().isEmpty()) {
            // 检查用户是否已经登录
            if (WebSocketServerHandler.userChannels.containsKey(username)) {
                result.put("type", "LOGIN_RESULT");
                result.put("success", false);
                result.put("message", "用户已在其他地方登录");
            } else {
                // 将用户与通道关联
                WebSocketServerHandler.userChannels.put(username, ctx.channel());
                WebSocketServerHandler.channelUsers.put(ctx.channel(), username);

                result.put("type", "LOGIN_RESULT");
                result.put("success", true);
                result.put("message", "登录成功");

                // 通知其他用户有新用户加入
                Map<String, Object> joinMessage = new HashMap<>();
                joinMessage.put("type", "JOIN");
                joinMessage.put("username", username);
                joinMessage.put("onlineUsers", WebSocketServerHandler.userChannels.keySet());

                WebSocketServerHandler.channels.writeAndFlush(
                        new TextWebSocketFrame(com.alibaba.fastjson2.JSON.toJSONString(joinMessage))
                );
                
                System.out.println("用户登录成功: " + username);
            }
        } else {
            result.put("type", "LOGIN_RESULT");
            result.put("success", false);
            result.put("message", "用户名不能为空");
        }

        // 发送登录结果给客户端
        ctx.channel().writeAndFlush(new TextWebSocketFrame(com.alibaba.fastjson2.JSON.toJSONString(result)));
    }
}
