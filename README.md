# Netty WebSocket 最佳实践示例项目

本项目是一个基于 Spring Boot 和 Netty 实现的 WebSocket 即时通讯应用示例，展示了如何在企业级项目中合理运用 Netty 构建高性能 WebSocket 服务。

## 目录结构

```
netty-demo/
├── src/                  # 后端代码
│   ├── main/
│   │   ├── java/
│   │   │   └── com/azer/nettydemo/
│   │   │       ├── config/           # 配置类
│   │   │       ├── controller/       # REST 控制器
│   │   │       ├── entity/           # 数据实体类
│   │   │       ├── enums/            # 枚举类
│   │   │       ├── mapper/           # MyBatis 映射器
│   │   │       ├── netty/            # Netty 核心实现
│   │   │       ├── service/          # 业务逻辑层
│   │   │       └── utils/            # 工具类
│   │   └── resources/                # 资源文件
│   └── test/                         # 测试代码
├── nettydemo/            # 前端 Vue 代码
├── pom.xml               # Maven 配置文件
└── README.md             # 本文档
```

## 后端实现 (Java + Netty)

### 核心组件说明

#### 1. WebSocketServer 类
位于: `src/main/java/com/azer/nettydemo/netty/WebSocketServer.java`

功能：
- 初始化并启动 Netty WebSocket 服务器
- 配置 Netty 线程模型（BossGroup 和 WorkerGroup）
- 设置 ChannelPipeline 处理链
- 管理服务器生命周期（启动、停止）

关键方法：
- `start(int port)`：启动 WebSocket 服务器
- `stop()`：优雅地停止服务器

#### 2. WebSocketServerHandler 类
位于: `src/main/java/com/azer/nettydemo/netty/WebSocketServerHandler.java`

功能：
- 处理所有 WebSocket 连接和消息
- 管理在线用户和连接状态
- 分发消息到具体的处理器

关键方法：
- `handlerAdded(ChannelHandlerContext ctx)`：当客户端连接添加时调用
- `channelActive(ChannelHandlerContext ctx)`：当客户端连接激活时调用
- `channelInactive(ChannelHandlerContext ctx)`：当客户端连接断开时调用
- `channelRead0(ChannelHandlerContext ctx, TextWebSocketFrame msg)`：处理客户端消息
- `userEventTriggered(ChannelHandlerContext ctx, Object evt)`：处理用户事件（如心跳）
- `exceptionCaught(ChannelHandlerContext ctx, Throwable cause)`：处理异常情况

静态成员：
- `channels`: 存储所有连接的 ChannelGroup
- `userChannels`: 存储用户名与 Channel 的映射关系
- `channelUsers`: 存储 Channel 与用户名的映射关系

#### 3. 消息处理器工厂模式
位于: `src/main/java/com/azer/nettydemo/netty/handler/factory/WebSocketMessageHandlerFactory.java`

功能：
- 根据消息类型分发到不同的处理器
- 实现可扩展的消息处理机制

关键方法：
- `init()`: 初始化消息类型与处理器的映射关系
- `getHandler(String messageType)`: 获取指定类型的消息处理器

#### 4. 具体消息处理器

##### PingMessageHandler
位置: `src/main/java/com/azer/nettydemo/netty/handler/impl/PingMessageHandler.java`

功能：处理客户端心跳消息，回复 PONG 消息确认连接正常。

##### LoginMessageHandler
位置: `src/main/java/com/azer/nettydemo/netty/handler/impl/LoginMessageHandler.java`

功能：处理用户登录请求，验证用户身份并建立用户与通道的关联。

##### ChatMessageHandler
位置: `src/main/java/com/azer/nettydemo/netty/handler/impl/ChatMessageHandler.java`

功能：处理公共聊天消息，保存消息到数据库并向所有在线用户广播。

##### PrivateChatMessageHandler
位置: `src/main/java/com/azer/nettydemo/netty/handler/impl/PrivateChatMessageHandler.java`

功能：处理用户之间的私聊消息，只发送给指定的目标用户。

##### LogoutMessageHandler
位置: `src/main/java/com/azer/nettydemo/netty/handler/impl/LogoutMessageHandler.java`

功能：处理用户退出请求，清理用户相关信息。

### 最佳实践总结

#### 1. 线程模型优化
- 合理配置 BossGroup 和 WorkerGroup 线程数
- 利用 Netty 的事件驱动模型提升并发性能

#### 2. 连接管理
- 使用 ChannelGroup 管理所有活动连接
- 建立用户与 Channel 的双向映射关系便于消息路由
- 在连接断开时及时清理资源

#### 3. 消息处理架构
- 使用工厂模式实现消息类型的动态分发
- 不同类型消息由专门的处理器处理，职责清晰
- 支持方便地扩展新的消息类型

#### 4. 心跳检测机制
- 实现了读写空闲检测
- 自动关闭长时间无响应的连接
- 减少无效连接占用资源

#### 5. 异常处理
- 统一异常捕获和处理机制
- 连接异常时自动清理相关资源
- 记录详细日志便于问题排查

#### 6. 与 Spring Boot 集成
- 使用 Spring 管理 Netty 组件的生命周期
- 通过依赖注入方式整合业务组件（如数据库访问）
- 实现了 Handler 的共享（添加 @Sharable 注解）

## 前端实现 (Vue 3 + Vite)

### 核心组件

#### 1. Login.vue 登录组件
位置: `nettydemo/src/components/Login.vue`

功能：
- 提供用户登录界面
- 调用后端 REST API 验证用户
- 登录成功后进入聊天室

关键特性：
- 表单验证
- 加载状态提示
- 错误信息展示

#### 2. ChatRoom.vue 聊天室组件
位置: `nettydemo/src/components/ChatRoom.vue`

功能：
- 管理 WebSocket 连接
- 显示公共聊天和私聊消息
- 展示在线用户列表
- 处理用户交互

关键方法：
- `connect()`: 建立 WebSocket 连接
- `handleWebSocketMessage(data)`: 处理来自服务端的消息
- `sendMessage()`: 发送消息到服务端
- `handleLogout()`: 处理用户退出

主要功能模块：
- 公共聊天室
- 私聊功能
- 在线用户列表
- 心跳检测机制
- 自动重连机制

### 最佳实践总结

#### 1. WebSocket 连接管理
- 实现了完整的连接生命周期管理
- 包含连接、断开、重连机制
- 状态监控和可视化反馈

#### 2. 消息处理
- 按照消息类型分类处理
- 支持多种消息格式（系统消息、聊天消息、私聊消息）
- 消息实时渲染和滚动

#### 3. 用户体验优化
- 响应式布局适配不同屏幕尺寸
- 消息气泡区分发送者和接收者
- 实时更新在线用户列表

#### 4. 错误处理和恢复
- 网络异常自动重连
- 重连次数限制防止无限重试
- 用户友好的状态提示

## 部署和运行

### 后端服务
```bash
# 编译项目
mvn clean package

# 运行 jar 包
java -jar target/netty-demo-0.0.1-SNAPSHOT.jar
```

### 前端应用
```bash
# 安装依赖
npm install

# 开发模式运行
npm run dev

# 构建生产版本
npm run build
```

## 总结

本项目展示了以下 Netty 最佳实践：

1. 合理的线程模型设计
2. 高效的连接管理和资源释放
3. 可扩展的消息处理架构
4. 完善的心跳检测机制
5. 优雅的异常处理
6. 与 Spring Boot 的良好集成
7. 前后端分离的良好实践

通过这些实践，构建了一个高性能、稳定可靠的 WebSocket 即时通讯系统。
