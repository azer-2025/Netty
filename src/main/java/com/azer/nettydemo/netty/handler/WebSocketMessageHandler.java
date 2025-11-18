package com.azer.nettydemo.netty.handler;

import com.alibaba.fastjson2.JSONObject;
import io.netty.channel.ChannelHandlerContext;

/**
 * WebSocket消息处理器接口
 * 定义处理不同类型WebSocket消息的统一接口
 */
public interface WebSocketMessageHandler {
    /**
     * 处理WebSocket消息
     *
     * @param ctx ChannelHandlerContext上下文
     * @param jsonObject 解析后的JSON消息对象
     */
    void handle(ChannelHandlerContext ctx, JSONObject jsonObject);
}
