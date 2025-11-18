package com.azer.nettydemo.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("sender")
public class Sender {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String sender;

    private String username;

    private String content;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    // 添加targetUser字段，用于存储私聊目标用户
    @TableField(exist = false)
    private String targetUser;
}