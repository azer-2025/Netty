<template>
  <div class="chat-container">
    <!-- 聊天室头部 -->
    <div class="chat-header">
      <div class="header-info">
        <h2>{{ currentChatType === 'public' ? '公共聊天室' : `与 ${privateChatTarget} 的私聊` }}</h2>
        <span>欢迎, {{ username }}!</span>
      </div>
      <div class="header-actions">
        <button @click="switchToPublicChat" :class="{ active: currentChatType === 'public' }">
          公共聊天
        </button>
        <button @click="handleLogout">退出登录</button>
      </div>
    </div>

    <!-- 在线用户列表 -->
    <div class="online-users">
      <h3>在线用户 ({{ onlineUsers.length }})</h3>
      <ul>
        <li v-for="user in onlineUsers" :key="user" @click="startPrivateChat(user)"
          :class="{ active: privateChatTarget === user, self: user === username }">
          {{ user }}
          <span v-if="user === username">(我)</span>
        </li>
      </ul>
    </div>

    <!-- 消息显示区域 -->
    <div class="messages" ref="messagesContainer">
      <div v-for="message in messages" :key="message.id" :class="[
        'message',
        getMessageClass(message)
      ]">
        <!-- 系统消息 -->
        <div v-if="message.type === 'JOIN' || message.type === 'LEAVE'" class="system-message">
          {{ message.content }}
        </div>

        <!-- 公共聊天消息 -->
        <div v-else-if="message.type === 'CHAT'" class="chat-message">
          <div class="message-header">
            <span class="sender">{{ message.sender }}</span>
            <span class="time">{{ formatTime(message.createTime) }}</span>
          </div>
          <div class="content">{{ message.content }}</div>
        </div>

        <!-- 私聊消息 -->
        <div v-else-if="message.type === 'PRIVATE_CHAT'" class="private-message">
          <div class="message-header">
            <span class="sender">{{ message.sender }}</span>
            <span class="target-user" v-if="message.targetUser && message.targetUser !== username">
              → {{ message.targetUser }}
            </span>
            <span class="time">{{ formatTime(message.createTime) }}</span>
          </div>
          <div class="content">{{ message.content }}</div>
        </div>
      </div>
    </div>

    <!-- 输入区域 -->
    <div class="input-container">
      <input v-model="inputMessage" @keyup.enter="sendMessage" :disabled="!isConnected" placeholder="输入消息..." />
      <button @click="sendMessage" :disabled="!isConnected || !inputMessage.trim()">发送</button>
    </div>

    <!-- 连接状态 -->
    <div :class="['connection-status', connectionStatus]">
      {{ getConnectionStatusText() }}
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'

// 定义组件属性
const props = defineProps({
  username: {
    type: String,
    required: true
  }
})

// 定义事件
const emit = defineEmits(['logout'])

// 状态变量
const websocket = ref(null)
const isConnected = ref(false)
const connectionStatus = ref('connecting')
const messages = ref([])
const inputMessage = ref('')
const onlineUsers = ref([])
const messagesContainer = ref(null)
const heartbeatInterval = ref(null) // 心跳定时器

// 聊天相关状态
const currentChatType = ref('public') // 'public' 或 'private'
const privateChatTarget = ref('')

// 重连相关变量
const reconnectAttempts = ref(0)
const maxReconnectAttempts = ref(5)
const reconnectDelay = ref(3000)

// 创建WebSocket连接
const connect = () => {
  // 获取Netty WebSocket服务器端口
  const nettyPort = 8090 // 根据实际情况调整

  websocket.value = new WebSocket(`ws://localhost:${nettyPort}/ws`)

  websocket.value.onopen = () => {
    console.log('WebSocket连接已建立')
    isConnected.value = true
    connectionStatus.value = 'connected'
    reconnectAttempts.value = 0 // 重置重连次数

    // 发送登录消息
    const loginMessage = {
      type: 'LOGIN',
      username: props.username
    }
    websocket.value.send(JSON.stringify(loginMessage))
  }

  websocket.value.onmessage = (event) => {
    const data = JSON.parse(event.data)
    handleWebSocketMessage(data)
  }

  websocket.value.onclose = () => {
    console.log('WebSocket连接已关闭')
    isConnected.value = false
    connectionStatus.value = 'disconnected'

    // 尝试重连
    if (reconnectAttempts.value < maxReconnectAttempts.value) {
      reconnectAttempts.value++
      connectionStatus.value = 'connecting'
      console.log(`尝试重连 (${reconnectAttempts.value}/${maxReconnectAttempts.value})...`)

      // 延迟重连
      setTimeout(() => {
        connect()
      }, reconnectDelay.value)
    } else {
      console.log('达到最大重连次数，停止重连')
    }
  }

  websocket.value.onerror = (error) => {
    console.error('WebSocket错误:', error)
    connectionStatus.value = 'disconnected'
  }
}

// 处理WebSocket消息
const handleWebSocketMessage = (data) => {
  switch (data.type) {
    case 'LOGIN_RESULT':
      if (data.success) {
        console.log('登录成功')
      } else {
        console.error('登录失败:', data.message)
        // 登录失败，返回登录页面
        emit('logout')
      }
      break

    case 'JOIN':
    case 'LEAVE':
      // 更新在线用户列表
      if (data.onlineUsers) {
        onlineUsers.value = data.onlineUsers
      }
      // 添加系统消息
      addMessage({
        ...data,
        id: Date.now(),
        timestamp: new Date()
      })
      break

    case 'CHAT':
      // 公共聊天消息
      addMessage({
        ...data,
        id: Date.now(),
        timestamp: new Date()
      })
      break

    case 'PRIVATE_CHAT':
      // 私聊消息
      addMessage({
        ...data,
        id: Date.now(),
        timestamp: new Date()
      })
      break

    case 'PING':
      // 处理服务端发送的心跳检测请求
      console.log('收到服务端心跳检测请求');
      // 回复PONG消息
      if (websocket.value && websocket.value.readyState === WebSocket.OPEN) {
        websocket.value.send(JSON.stringify({ type: 'PONG' }));
      }
      break;
    case 'PONG':
      // 处理服务端发送的心跳检测请求
      console.log('收到服务端心跳回复PONG');
  }

  // 滚动到最新消息
  scrollToBottom()
}

// 添加消息到消息列表
const addMessage = (message) => {
  messages.value.push(message)
}

// 发送消息
const sendMessage = () => {
  if (!inputMessage.value.trim() || !isConnected.value) {
    return
  }

  const message = {
    content: inputMessage.value.trim()
  }

  if (currentChatType.value === 'public') {
    // 公共聊天
    message.type = 'CHAT'
  } else {
    // 私聊
    message.type = 'PRIVATE_CHAT'
    message.targetUser = privateChatTarget.value
  }

  websocket.value.send(JSON.stringify(message))
  inputMessage.value = ''
}

// 开始私聊
const startPrivateChat = (user) => {
  if (user === props.username) {
    return
  }

  currentChatType.value = 'private'
  privateChatTarget.value = user
}

// 切换到公共聊天
const switchToPublicChat = () => {
  currentChatType.value = 'public'
  privateChatTarget.value = ''
}

// 退出登录
const handleLogout = () => {
  // 重置重连尝试次数以防止退出后继续重连
  reconnectAttempts.value = maxReconnectAttempts.value;

  // 发送退出消息到服务器
  if (websocket.value && websocket.value.readyState === WebSocket.OPEN) {
    const logoutMessage = {
      type: 'LOGOUT'
    }
    websocket.value.send(JSON.stringify(logoutMessage))
  }

  // 关闭WebSocket连接
  if (websocket.value) {
    websocket.value.close()
  }

  // 触发父组件的登出事件
  emit('logout')
}

// 获取连接状态文本
const getConnectionStatusText = () => {
  switch (connectionStatus.value) {
    case 'connected':
      return '已连接'
    case 'connecting':
      if (reconnectAttempts.value > 0) {
        return `重连中... (${reconnectAttempts.value}/${maxReconnectAttempts.value})`
      }
      return '连接中...'
    case 'disconnected':
      if (reconnectAttempts.value >= maxReconnectAttempts.value) {
        return '连接已断开（重连失败）'
      }
      return '连接已断开'
    default:
      return '未知状态'
  }
}

// 格式化时间
const formatTime = (time) => {
  if (!time) return ''

  const date = new Date(time)
  return date.toLocaleTimeString('zh-CN', {
    hour: '2-digit',
    minute: '2-digit'
  })
}

// 获取消息样式类
const getMessageClass = (message) => {
  const classes = ['message-item']

  if (message.type === 'JOIN' || message.type === 'LEAVE') {
    classes.push('system')
  } else if (message.type === 'CHAT') {
    classes.push('chat')
    if (message.sender === props.username) {
      classes.push('own')
    }
  } else if (message.type === 'PRIVATE_CHAT') {
    classes.push('private')
    if (message.sender === props.username) {
      classes.push('own')
    }
  }

  return classes
}

// 滚动到底部
const scrollToBottom = () => {
  nextTick(() => {
    if (messagesContainer.value) {
      messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
    }
  })
}

// 组件挂载时连接WebSocket
onMounted(() => {
  connect()
})

// 组件卸载时关闭WebSocket
onUnmounted(() => {
  if (websocket.value) {
    websocket.value.close()
  }
})
</script>

<style scoped>
.chat-container {
  display: grid;
  grid-template-areas:
    "header header"
    "users messages"
    "input messages"
    "status status";
  grid-template-columns: 250px 1fr;
  grid-template-rows: auto 1fr auto auto;
  height: 100vh;
  max-width: 1200px;
  margin: 0 auto;
  border: 1px solid #ddd;
  background-color: #f9f9f9;
}

.chat-header {
  grid-area: header;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1rem;
  background-color: #409eff;
  color: white;
  border-bottom: 1px solid #ddd;
}

.header-info h2 {
  margin: 0;
  font-size: 1.2rem;
}

.header-info span {
  font-size: 0.9rem;
  opacity: 0.9;
}

.header-actions {
  display: flex;
  gap: 0.5rem;
}

.header-actions button {
  padding: 0.5rem 1rem;
  background-color: rgba(255, 255, 255, 0.2);
  color: white;
  border: 1px solid rgba(255, 255, 255, 0.3);
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.header-actions button:hover:not(:disabled) {
  background-color: rgba(255, 255, 255, 0.3);
}

.header-actions button.active {
  background-color: white;
  color: #409eff;
}

.online-users {
  grid-area: users;
  padding: 1rem;
  border-right: 1px solid #eee;
  background-color: white;
  overflow-y: auto;
}

.online-users h3 {
  margin-top: 0;
  margin-bottom: 1rem;
  font-size: 1rem;
  color: #333;
}

.online-users ul {
  list-style: none;
  padding: 0;
  margin: 0;
}

.online-users li {
  padding: 0.5rem;
  margin-bottom: 0.5rem;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.2s;
}

.online-users li:hover {
  background-color: #f0f0f0;
}

.online-users li.active {
  background-color: #409eff;
  color: white;
}

.online-users li.self {
  font-weight: bold;
}

.messages {
  grid-area: messages;
  padding: 1rem;
  overflow-y: auto;
  background-color: white;
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.message-item {
  padding: 0.5rem;
  border-radius: 4px;
}

.message-item.system {
  background-color: #e8f5e9;
  text-align: center;
  color: #4caf50;
  font-style: italic;
}

.message-item.chat {
  background-color: #f5f5f5;
}

.message-item.chat.own {
  background-color: #e3f2fd;
  margin-left: 20%;
}

.message-item.private {
  background-color: #fff3e0;
  border-left: 3px solid #ff9800;
}

.message-item.private.own {
  background-color: #fce4ec;
  border-left: 3px solid #e91e63;
}

.message-header {
  display: flex;
  gap: 0.5rem;
  margin-bottom: 0.25rem;
  font-size: 0.85rem;
}

.sender {
  font-weight: bold;
  color: #1976d2;
}

.target-user {
  color: #ff9800;
}

.time {
  color: #999;
}

.content {
  word-wrap: break-word;
}

.input-container {
  grid-area: input;
  display: flex;
  padding: 1rem;
  background-color: white;
  border-top: 1px solid #eee;
}

.input-container input {
  flex: 1;
  padding: 0.75rem;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 1rem;
  margin-right: 0.5rem;
}

.input-container input:focus {
  outline: none;
  border-color: #409eff;
}

.input-container button {
  padding: 0.75rem 1.5rem;
  background-color: #409eff;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

.input-container button:hover:not(:disabled) {
  background-color: #66b1ff;
}

.input-container button:disabled {
  background-color: #a0cfff;
  cursor: not-allowed;
}

.connection-status {
  grid-area: status;
  padding: 0.5rem;
  text-align: center;
  font-size: 0.85rem;
}

.connection-status.connected {
  background-color: #e8f5e9;
  color: #4caf50;
}

.connection-status.connecting {
  background-color: #fff3e0;
  color: #ff9800;
}

.connection-status.disconnected {
  background-color: #ffebee;
  color: #f44336;
}
</style>