<template>
  <div>
    <h2>用户控制台</h2>
    
    <!-- 显示当前用户的个人信息 -->
    <div>
      <h3>欢迎，{{ currentUsername }}!</h3>
    </div>
    
    <!-- 用户可以访问文章管理（所有文章） -->
    <div>
      <ArticleManagement :current-user-role="currentUserRole" />
    </div>
    
    <div>{{ message }}</div>
    <button @click="logout">退出登录</button>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import ArticleManagement from './ArticleManagement.vue';

const router = useRouter();
const message = ref<string>('');

// 从localStorage获取当前用户信息
const currentUsername: string = localStorage.getItem('username') || '';
const currentUserRole: string = localStorage.getItem('userRole') || '';

// 退出登录
const logout = () => {
  localStorage.removeItem('userRole');
  localStorage.removeItem('username');
  localStorage.removeItem('userId');
  router.push('/login');
};
</script>