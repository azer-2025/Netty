package com.azer.nettydemo.config;

import com.azer.nettydemo.netty.WebSocketServer;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class NettyConfig {

    @Value("${netty.port}")
    private int port;

    @Autowired
    private WebSocketServer webSocketServer;

    @PostConstruct
    public void startNettyServer() {
        new Thread(() -> {
            try {
                webSocketServer.start(port);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    @PreDestroy
    public void stopNettyServer() throws InterruptedException {
        webSocketServer.stop();
    }
}


































