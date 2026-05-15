<template>
  <div>
    <h3>用户管理</h3>
    
    <!-- 添加用户表单 -->
    <div>
      <h4>添加新用户</h4>
      <form @submit.prevent="submitUser">
        <div>
          <label for="username">用户名:</label>
          <input type="text" id="username" v-model="newUser.username" required />
        </div>
        <div>
          <label for="password">密码:</label>
          <input type="password" id="password" v-model="newUser.password" required />
        </div>
        <div>
          <label for="role">角色:</label>
          <select id="role" v-model="newUser.role">
            <option value="user">用户</option>
            <option value="admin">管理员</option>
          </select>
        </div>
        <button type="submit">添加用户</button>
      </form>
    </div>
    
    <!-- 用户列表 -->
    <div>
      <h4>所有用户</h4>
      <table>
        <thead>
          <tr>
            <th>ID</th>
            <th>用户名</th>
            <th>角色</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="user in users" :key="user.id">
            <td>{{ user.id }}</td>
            <td>{{ user.username }}</td>
            <td>{{ user.role }}</td>
            <td>
              <button @click="editUser(user)">编辑</button>
              <button @click="deleteUser(user.id)">删除</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
    
    <!-- 编辑用户模态框 -->
    <div v-if="editingUser" style="position: fixed; top: 0; left: 0; width: 100%; height: 100%; background: rgba(0,0,0,0.5);">
      <div style="position: absolute; top: 50%; left: 50%; transform: translate(-50%, -50%); background: white; padding: 20px;">
        <h4>编辑用户</h4>
        <form @submit.prevent="updateUser">
          <div>
            <label for="editUsername">用户名:</label>
            <input type="text" id="editUsername" v-model="editingUser.username" required />
          </div>
          <div>
            <label for="editPassword">密码:</label>
            <input type="password" id="editPassword" v-model="editingUser.password" required />
          </div>
          <div>
            <label for="editRole">角色:</label>
            <select id="editRole" v-model="editingUser.role">
            <option value="user">用户</option>
            <option value="admin">管理员</option>
          </select>
          </div>
          <button type="submit">保存</button>
          <button type="button" @click="cancelEditUser">取消</button>
        </form>
      </div>
    </div>
    
    <div>{{ message }}</div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import * as userApi from '../api/users';

interface User {
  id: number;
  username: string;
  password: string;
  role: string;
}

interface NewUserData {
  username: string;
  password: string;
  role: string;
}

// 定义props接收消息状态
defineProps({
  currentUserRole: {
    type: String,
    required: true
  }
});

// 定义emits用于向父组件传递消息
const emit = defineEmits<{ 'update-message': [message: string] }>();

const users = ref<User[]>([]);
const newUser = ref<NewUserData>({ username: '', password: '', role: 'user' });
const editingUser = ref<User | null>(null);
const message = ref<string>('');

// 获取所有用户
const fetchUsers = async () => {
  try {
    const response = await userApi.getAllUsers();
    if (response.success) {
      if (response.data && Array.isArray(response.data)) {
        users.value = response.data as User[];
      } else if (response.users && Array.isArray(response.users)) {
        users.value = response.users as unknown as User[];
      } else {
        // 最后的安全兜底
        users.value = [];
      }
    } else {
      message.value = '获取用户失败';
      emit('update-message', message.value);
    }
  } catch (error) {
    message.value = '获取用户失败，请检查网络连接';
    emit('update-message', message.value);
    console.error('获取用户错误:', error);
  }
};

// 添加用户
const submitUser = async () => {
  try {
    const response = await userApi.addUser(newUser.value);
    if (response.success) {
      message.value = '用户添加成功';
      emit('update-message', message.value);
      newUser.value = { username: '', password: '', role: 'user' };
      fetchUsers(); // 重新获取用户列表
    } else {
      message.value = '用户添加失败';
    }
  } catch (error) {
    message.value = '用户添加失败，请检查网络连接';
    emit('update-message', message.value);
    console.error('添加用户错误:', error);
  }
};

// 编辑用户
const editUser = (user: User) => {
  editingUser.value = { ...user };
};

// 更新用户
const updateUser = async () => {
  try {
    if (!editingUser.value) return;
    const response = await userApi.updateUser(editingUser.value.id, editingUser.value);
    if (response.success) {
      message.value = '用户更新成功';
      emit('update-message', message.value);
      editingUser.value = null;
      fetchUsers(); // 重新获取用户列表
    } else {
      message.value = '用户更新失败';
    }
  } catch (error) {
    message.value = '用户更新失败，请检查网络连接';
    emit('update-message', message.value);
    console.error('更新用户错误:', error);
  }
};

// 取消编辑用户
const cancelEditUser = () => {
  editingUser.value = null;
};

// 删除用户
const deleteUser = async (id: number) => {
  if (confirm('确定要删除这个用户吗？')) {
    try {
      const response = await userApi.deleteUser(id);
      if (response.success) {
        message.value = '用户删除成功';
        emit('update-message', message.value);
        fetchUsers(); // 重新获取用户列表
      } else {
        message.value = '用户删除失败';
      }
    } catch (error) {
      message.value = '用户删除失败，请检查网络连接';
      emit('update-message', message.value);
      console.error('删除用户错误:', error);
    }
  }
};

// 页面加载时获取数据
onMounted(() => {
  fetchUsers();
});

// 暴露方法给父组件
defineExpose({
  fetchUsers
});
</script>