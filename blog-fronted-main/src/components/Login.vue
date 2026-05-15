<template>
  <div>
    <h2>登录</h2>
    <form>
      <div>
        <label for="username">用户名:</label>
        <input type="text" id="username" v-model="formData.username" />
      </div>
      <div>
        <label for="password">密码:</label>
        <input type="password" id="password" v-model="formData.password" />
      </div>
      <button type="submit" @click.prevent="submitForm">提交</button>
    </form>
    <div v-if="message" style="color: red;">{{ message }}</div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue';
import { useRouter } from 'vue-router';
import { login, LoginResponse } from '../api/auth';

interface FormData {
  username: string;
  password: string;
}

const router = useRouter();
const formData = reactive<FormData>({
  username: '',
  password: ''
});

const message = ref<string | null>(null);

const submitForm = async () => {
  try {
    const response: LoginResponse = await login(formData);
    if (response.success) {
      // 保存用户信息到localStorage
      localStorage.setItem('userRole', response.user?.role || 'user'); // 使用后端返回的角色信息
      localStorage.setItem('username', formData.username);
      if(response.user) {
        localStorage.setItem('userId', response.user.id.toString());
      }
      // 根据后端返回的用户角色自动跳转到相应页面
      if (response.user?.role === 'admin') {
        router.push('/admin');
      } else {
        router.push('/user');
      }
    } else {
      message.value = response.message || '登录失败';
    }
  } catch (error) {
    message.value = '登录失败，请检查网络连接';
    console.error('登录错误:', error);
  }
};
</script>