package com.azer.nettydemo.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @PROJECT_NAME azer
 * @Author Azer
 * @DESCRIPTION
 * @Date 2023-12-28 16:08
 */
@Getter
@AllArgsConstructor
public enum ImMsgCodeEnum {

    IM_LOGIN_MSG(1,"登陆消息包"),

    IM_LOGOUT_MSG(2,"登出消息包"),

    IM_BIZ_MSG(3,"业务消息包"),

    IM_HEARTBEAT_MSG(4,"心跳消息包"),
    
    JOIN("JOIN", "加入聊天"),
    
    CHAT("CHAT", "聊天消息"),
    
    LEAVE("LEAVE", "离开聊天");

    private final int code;
    
    private final String desc;
    
    private String type;
    private String message;

    ImMsgCodeEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
        this.type = "";
        this.message = "";
    }

    ImMsgCodeEnum(String type, String message) {
        this.type = type;
        this.message = message;
        this.code = 0;
        this.desc = "";
    }

    public String getType() {
        return type;
    }

    public String getMessage() {
        return message;
    }
}