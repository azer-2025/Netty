<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue'
import Login from './components/Login.vue'
import ChatRoom from './components/ChatRoom.vue'

// 当前视图状态：'login' 或 'chat'
const currentView = ref('login')
const loggedInUser = ref('')

// 处理登录成功事件
const handleLoginSuccess = (username) => {
  loggedInUser.value = username
  currentView.value = 'chat'
}

// 处理退出登录事件
const handleLogout = () => {
  currentView.value = 'login'
  loggedInUser.value = ''
}
</script>

<template>
  <div id="app">
    <Login 
      v-if="currentView === 'login'" 
      @login-success="handleLoginSuccess"
    />
    <ChatRoom 
      v-else 
      :username="loggedInUser" 
      @logout="handleLogout"
    />
  </div>
</template>

<style scoped>
#app {
  height: 100vh;
  display: flex;
  flex-direction: column;
}
</style>