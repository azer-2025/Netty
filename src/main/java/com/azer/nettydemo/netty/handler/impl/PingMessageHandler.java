package com.azer.nettydemo.netty.handler.impl;

import com.alibaba.fastjson2.JSONObject;
import com.alibaba.fastjson2.JSON;
import com.azer.nettydemo.netty.handler.WebSocketMessageHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;

import java.util.Map;

import org.springframework.stereotype.Component;

/**
 * 心跳消息处理器
 * 处理客户端发送的心跳PING消息，回复PONG消息
 */
@Component
public class PingMessageHandler implements WebSocketMessageHandler {

    @Override
    public void handle(ChannelHandlerContext ctx, JSONObject jsonObject) {
        // 回复PONG消息表示服务端正常
        ctx.channel().writeAndFlush(new TextWebSocketFrame(JSON.toJSONString(
            Map.of("type", "PONG")
        )));
        System.out.println("收到客户端心跳包，已回复PONG");
    }
}