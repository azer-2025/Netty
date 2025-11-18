package com.azer.nettydemo.netty;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.azer.nettydemo.netty.handler.factory.WebSocketMessageHandlerFactory;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.channel.group.ChannelGroup;
import io.netty.channel.group.DefaultChannelGroup;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import io.netty.handler.timeout.IdleState;
import io.netty.handler.timeout.IdleStateEvent;
import io.netty.util.concurrent.GlobalEventExecutor;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
@ChannelHandler.Sharable
public class WebSocketServerHandler extends SimpleChannelInboundHandler<TextWebSocketFrame> {

    // 存储所有连接的通道
    public static ChannelGroup channels = new DefaultChannelGroup(GlobalEventExecutor.INSTANCE);

    // 存储用户与通道的映射关系
    public static Map<String, Channel> userChannels = new ConcurrentHashMap<>();

    // 存储通道与用户名的映射关系
    public static Map<Channel, String> channelUsers = new ConcurrentHashMap<>();

    // 注入消息处理器工厂
    @Resource
    private WebSocketMessageHandlerFactory handlerFactory;

    /**
     * 当客户端连接时触发
     */
    @Override
    public void handlerAdded(ChannelHandlerContext ctx) throws Exception {
        channels.add(ctx.channel());
        System.out.println("新的客户端连接已添加: " + ctx.channel().remoteAddress());
    }

    /**
     * 当客户端建立连接时触发
     */
    @Override
    public void channelActive(ChannelHandlerContext ctx) throws Exception {
        System.out.println("客户端建立连接: " + ctx.channel().remoteAddress());
    }

    /**
     * 当客户端断开连接时触发
     */
    @Override
    public void channelInactive(ChannelHandlerContext ctx) throws Exception {
        System.out.println("客户端断开连接: " + ctx.channel().remoteAddress());

        // 清理用户相关数据
        String username = channelUsers.remove(ctx.channel());
        if (username != null) {
            userChannels.remove(username);
            System.out.println("清理用户数据: " + username);

            // 通知其他用户有人离开
            Map<String, Object> leaveMessage = new HashMap<>();
            leaveMessage.put("type", "LEAVE");
            leaveMessage.put("username", username);
            leaveMessage.put("onlineUsers", userChannels.keySet());

            channels.writeAndFlush(
                    new TextWebSocketFrame(JSON.toJSONString(leaveMessage))
            );
        }

        // 从通道组中移除
        channels.remove(ctx.channel());
    }

    /**
     * 处理客户端发送的消息
     */
    @Override
    protected void channelRead0(ChannelHandlerContext ctx, TextWebSocketFrame msg) throws Exception {
        String request = msg.text();
        JSONObject jsonObject = JSON.parseObject(request);
        String type = jsonObject.getString("type");

        // 使用工厂模式获取并执行对应的处理器
        var handler = handlerFactory.getHandler(type);
        if (handler != null) {
            handler.handle(ctx, jsonObject);
        } else {
            ctx.channel().writeAndFlush(new TextWebSocketFrame("未知的消息类型: " + type));
        }
    }

    /**
     * 处理心跳超时事件
     */
    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) throws Exception {
        if (evt instanceof IdleStateEvent) {
            IdleStateEvent event = (IdleStateEvent) evt;
            if (event.state() == IdleState.READER_IDLE) {
                // 读空闲，关闭连接
                System.out.println("客户端读空闲，关闭连接: " + ctx.channel().remoteAddress());
                ctx.close();
            } else if (event.state() == IdleState.WRITER_IDLE) {
                // 写空闲，发送心跳
                ctx.writeAndFlush(new TextWebSocketFrame(JSON.toJSONString(
                    Map.of("type", "PING")
                )));
            }
        }
        super.userEventTriggered(ctx, evt);
    }

    /**
     * 异常处理
     */
    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        // 打印异常信息
        cause.printStackTrace();

        // 清理用户相关数据
        String username = channelUsers.remove(ctx.channel());
        if (username != null) {
            userChannels.remove(username);
            System.out.println("清理用户数据: " + username);
        }

        // 从通道组中移除
        channels.remove(ctx.channel());
        System.out.println("客户端连接异常，已清理相关数据: " + ctx.channel().remoteAddress());

        // 关闭连接
        ctx.close();
    }
}
