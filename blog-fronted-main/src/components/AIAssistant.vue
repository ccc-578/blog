<template>
  <div v-if="!isVisible" class="floating-btn" @click="toggleVisibility">
    <span>🤖</span>
    <span v-if="hasUnread" class="unread-badge">!</span>
  </div>

  <div v-else class="ai-assistant-container">
    <div class="header">
      <h3>AI 助手</h3>
      <div class="status-indicator" :class="{ 'connected': isConnected }" :title="isConnected ? '实时通知已连接' : '实时通知已断开'"></div>
      <button class="close-btn" @click="toggleVisibility">✕</button>
    </div>

    <div class="chat-container" ref="chatContainer">
      <div
          v-for="(message, index) in messages"
          :key="index"
          :class="['message', message.sender]"
      >
        <div class="sender-icon">{{ message.sender === 'user' ? '👤' : '🤖' }}</div>
        <div class="message-content" :class="{ 'notification': message.isNotification }">
          {{ message.text }}
        </div>
      </div>
    </div>

    <div class="input-area">
      <textarea
          v-model="inputMessage"
          placeholder="输入消息..."
          @keydown.enter.exact.prevent="sendMessage"
          :disabled="isLoading"
      ></textarea>
      <button @click="sendMessage" :disabled="isLoading || !inputMessage.trim()">
        {{ isLoading ? '发送中...' : '发送' }}
      </button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, nextTick, onMounted, onUnmounted } from 'vue';
import aiApi from '../api/ai';

interface Message {
  sender: 'user' | 'ai';
  text: string;
  isNotification?: boolean;
}

const isVisible = ref<boolean>(false);
const messages = ref<Message[]>([
  { sender: 'ai', text: '您好！我是您的AI助手，有什么可以帮助您的吗？' }
]);
const inputMessage = ref<string>('');
const isLoading = ref<boolean>(false);
const chatContainer = ref<HTMLDivElement | null>(null);
const hasUnread = ref<boolean>(false);
const isConnected = ref<boolean>(false); // 实时连接状态
let eventSource: EventSource | null = null;
let reconnectTimer: any = null;

const toggleVisibility = () => {
  isVisible.value = !isVisible.value;
  if (isVisible.value) {
    hasUnread.value = false;
    nextTick(() => scrollToBottom());
  }
};

const sendMessage = () => {
  if (!inputMessage.value.trim() || isLoading.value) return;

  const userMessage: Message = { sender: 'user', text: inputMessage.value.trim() };
  messages.value.push(userMessage);
  const userInput = inputMessage.value.trim();
  inputMessage.value = '';
  nextTick(() => scrollToBottom());

  isLoading.value = true;
  aiApi.queryDatabase(userInput)
      .then(response => {
        messages.value.push({
          sender: 'ai',
          text: response.success ? (response.result || '操作完成') : ('错误: ' + response.error)
        });
        nextTick(() => scrollToBottom());
      })
      .catch(error => {
        console.error('请求失败:', error); // 【修复点】使用 error 变量，消除 TS6133 报错
        messages.value.push({ sender: 'ai', text: '服务器通信错误' });
        nextTick(() => scrollToBottom());
      })
      .finally(() => {
        isLoading.value = false;
      });
};

const scrollToBottom = () => {
  if (chatContainer.value) {
    chatContainer.value.scrollTop = chatContainer.value.scrollHeight;
  }
};

// --- SSE 实时通知逻辑 ---

const connectSSE = () => {
  // 确保这里的端口是后端端口 (例如 8080)
  const sseUrl = 'http://localhost:8080/api/ai/notifications/stream';

  if (eventSource) eventSource.close();

  eventSource = new EventSource(sseUrl);

  eventSource.onopen = () => {
    console.log('[SSE] 连接成功');
    isConnected.value = true;
  };

  // 监听后端发送的 db-change 事件
  eventSource.addEventListener('db-change', (event) => {
    console.log('[SSE] 收到通知:', event.data);
    messages.value.push({
      sender: 'ai',
      text: `🔔 ${event.data}`,
      isNotification: true
    });

    if (!isVisible.value) hasUnread.value = true;
    else nextTick(() => scrollToBottom());
  });

  eventSource.onerror = (err) => {
    console.warn('[SSE] 连接错误或断开', err);
    isConnected.value = false;
    eventSource?.close();

    // 3秒后尝试重连
    clearTimeout(reconnectTimer);
    reconnectTimer = setTimeout(connectSSE, 3000);
  };
};

onMounted(() => {
  connectSSE();
});

onUnmounted(() => {
  if (eventSource) eventSource.close();
  clearTimeout(reconnectTimer);
});
</script>

<style scoped>
.ai-assistant-container {
  position: fixed;
  bottom: 20px;
  right: 20px;
  width: 320px;
  height: 450px;
  border: 1px solid #ccc;
  background: white;
  display: flex;
  flex-direction: column;
  z-index: 10000;
  box-shadow: 0 4px 15px rgba(0,0,0,0.2);
  border-radius: 8px;
  overflow: hidden;
}

.header {
  padding: 10px 15px;
  background: #007bff;
  color: white;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.close-btn {
  background: none;
  border: none;
  color: white;
  cursor: pointer;
  font-size: 16px;
}

/* 连接状态指示灯 */
.status-indicator {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background-color: #ff4d4f; /* 默认红色断开 */
  margin-right: auto;
  margin-left: 10px;
  border: 1px solid rgba(255,255,255,0.5);
}
.status-indicator.connected {
  background-color: #52c41a; /* 绿色连接 */
  box-shadow: 0 0 5px #52c41a;
}

.chat-container {
  flex: 1;
  padding: 10px;
  overflow-y: auto;
  background-color: #f9f9f9;
}

.message {
  margin: 8px 0;
  display: flex;
}

.sender-icon {
  margin-right: 6px;
  font-size: 16px;
}

.message-content {
  padding: 8px 12px;
  border-radius: 6px;
  max-width: 80%;
  word-wrap: break-word;
  font-size: 14px;
}

/* AI消息样式 */
.message.ai .message-content {
  background: white;
  border: 1px solid #e0e0e0;
  color: #333;
}

/* 用户消息样式 */
.message.user .message-content {
  background: #007bff;
  color: white;
  margin-left: auto; /* 用户消息靠右 */
}
.message.user {
  flex-direction: row-reverse; /* 用户消息图标在右 */
}
.message.user .sender-icon {
  margin-right: 0;
  margin-left: 6px;
}

/* 通知特殊样式 */
.message-content.notification {
  background-color: #e6f7ff;
  border: 1px solid #91d5ff;
  color: #0050b3;
  width: 100%;
}

.input-area {
  padding: 10px;
  display: flex;
  background: white;
  border-top: 1px solid #eee;
}

.input-area textarea {
  flex: 1;
  padding: 8px;
  border: 1px solid #ddd;
  border-radius: 4px;
  resize: none;
  height: 40px;
  font-size: 13px;
}

.input-area button {
  margin-left: 8px;
  padding: 0 15px;
  background: #007bff;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-weight: bold;
}
.input-area button:disabled {
  background: #ccc;
}

.floating-btn {
  position: fixed;
  bottom: 20px;
  right: 20px;
  width: 50px;
  height: 50px;
  background: #007bff;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 24px;
  cursor: pointer;
  z-index: 10000;
  box-shadow: 0 4px 10px rgba(0,0,0,0.2);
}

.unread-badge {
  position: absolute;
  top: 0;
  right: 0;
  background-color: red;
  color: white;
  border-radius: 50%;
  width: 18px;
  height: 18px;
  font-size: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
  border: 2px solid white;
}
</style>