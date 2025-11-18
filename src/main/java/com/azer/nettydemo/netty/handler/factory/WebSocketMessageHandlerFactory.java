package com.azer.nettydemo.netty.handler.factory;

import com.azer.nettydemo.netty.handler.WebSocketMessageHandler;
import com.azer.nettydemo.netty.handler.impl.ChatMessageHandler;
import com.azer.nettydemo.netty.handler.impl.LoginMessageHandler;
import com.azer.nettydemo.netty.handler.impl.LogoutMessageHandler;
import com.azer.nettydemo.netty.handler.impl.PingMessageHandler;
import com.azer.nettydemo.netty.handler.impl.PrivateChatMessageHandler;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * WebSocket消息处理器工厂
 * 根据消息类型创建对应的消息处理器实例
 */
@Component
public class WebSocketMessageHandlerFactory {

    @Resource
    private PingMessageHandler pingMessageHandler;

    @Resource
    private LoginMessageHandler loginMessageHandler;

    @Resource
    private ChatMessageHandler chatMessageHandler;

    @Resource
    private PrivateChatMessageHandler privateChatMessageHandler;

    @Resource
    private LogoutMessageHandler logoutMessageHandler;

    private final Map<String, WebSocketMessageHandler> handlers = new HashMap<>();

    @PostConstruct
    public void init() {
        handlers.put("PONG", pingMessageHandler);
        handlers.put("LOGIN", loginMessageHandler);
        handlers.put("CHAT", chatMessageHandler);
        handlers.put("PRIVATE_CHAT", privateChatMessageHandler);
        handlers.put("LOGOUT", logoutMessageHandler);
    }

    /**
     * 根据消息类型获取对应的消息处理器
     *
     * @param messageType 消息类型
     * @return 对应的消息处理器，如果找不到则返回null
     */
    public WebSocketMessageHandler getHandler(String messageType) {
        return handlers.get(messageType);
    }
}
