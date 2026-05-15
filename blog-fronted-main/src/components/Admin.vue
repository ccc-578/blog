<template>
  <div>
    <h2>管理员控制台</h2>
    <div>
      <h3>欢迎，{{ currentUsername }}!</h3>
    </div>
    <!-- 导航菜单 -->
    <div>
      <button @click="showUsers = true; showArticles = false">用户管理</button>
      <button @click="showUsers = false; showArticles = true">文章管理</button>
    </div>
    
    <!-- 用户管理部分 -->
    <div v-if="showUsers">
      <UserManagement 
        :current-user-role="currentUserRole" 
        @update-message="handleMessage"
        ref="userManagementRef"
      />
    </div>
    
    <!-- 文章管理部分 -->
    <div v-if="showArticles">
      <ArticleManagement 
        :current-user-role="currentUserRole" 
        @update-message="handleMessage"
        ref="articleManagementRef"
      />
    </div>

    <button @click="logout">退出登录</button>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import UserManagement from './UserManagement.vue';
import ArticleManagement from './ArticleManagement.vue';

const router = useRouter();
const showUsers = ref<boolean>(true);
const showArticles = ref<boolean>(false);
const message = ref<string>('');
const userManagementRef = ref<InstanceType<typeof UserManagement> | null>(null);
const articleManagementRef = ref<InstanceType<typeof ArticleManagement> | null>(null);

// 从localStorage获取当前用户角色
const currentUsername: string = localStorage.getItem('username') || '';
const currentUserRole: string = localStorage.getItem('userRole') || '';

// 处理子组件传来的消息
const handleMessage = (msg: string) => {
  message.value = msg;
};

// 退出登录
const logout = () => {
  localStorage.removeItem('userRole');
  localStorage.removeItem('username');
  localStorage.removeItem('userId');
  router.push('/login');
};

// 刷新数据
const refreshData = () => {
  if (showUsers.value && userManagementRef.value) {
    userManagementRef.value.fetchUsers();
  } else if (showArticles.value && articleManagementRef.value) {
    articleManagementRef.value.fetchData();
  }
};

// 页面加载时获取数据
onMounted(() => {
  refreshData();
});
</script>
