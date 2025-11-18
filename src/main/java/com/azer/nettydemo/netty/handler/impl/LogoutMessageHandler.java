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
 * 退出消息处理器
 * 处理用户退出请求，清理用户相关信息
 */
@Component
public class LogoutMessageHandler implements WebSocketMessageHandler {

    @Override
    public void handle(ChannelHandlerContext ctx, JSONObject jsonObject) {
        // 获取要退出的用户
        String username = WebSocketServerHandler.channelUsers.get(ctx.channel());
        
        if (username != null) {
            // 清理用户信息
            WebSocketServerHandler.userChannels.remove(username);
            WebSocketServerHandler.channelUsers.remove(ctx.channel());
            
            // 通知其他用户有人离开
            Map<String, Object> leaveMessage = new HashMap<>();
            leaveMessage.put("type", "LEAVE");
            leaveMessage.put("username", username);
            leaveMessage.put("onlineUsers", WebSocketServerHandler.userChannels.keySet());
            
            WebSocketServerHandler.channels.writeAndFlush(
                    new TextWebSocketFrame(com.alibaba.fastjson2.JSON.toJSONString(leaveMessage))
            );
            
            System.out.println("用户退出: " + username);
        }
    }
}
