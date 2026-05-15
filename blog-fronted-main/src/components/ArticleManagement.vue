<template>
  <div>
    <h3>文章管理</h3>
    
    <!-- 添加文章表单 (所有用户都可以添加自己的文章) -->
    <div>
      <h4>添加新文章</h4>
      <form @submit.prevent="submitArticle">
        <div>
          <label for="title">标题:</label>
          <input type="text" id="title" v-model="newArticle.title" required />
        </div>
        <div>
          <label for="content">内容:</label>
          <textarea id="content" v-model="newArticle.content" rows="5" required></textarea>
        </div>
        <input type="hidden" v-model="newArticle.authorId" />
        <button type="submit">添加文章</button>
      </form>
    </div>
    
    <!-- 文章列表 -->
    <div>
      <h4>{{ currentUserRole === 'admin' ? '所有文章' : '我的文章' }}</h4>
      <table>
        <thead>
          <tr>
            <th>ID</th>
            <th>标题</th>
            <th>作者ID</th>
            <th>创建时间</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="article in articles" :key="article.id">
            <td>{{ article.id }}</td>
            <td>{{ article.title }}</td>
            <td>{{ article.authorId }}</td>
            <td>{{ formatDate(article.createdAt) }}</td>
            <td>
              <button @click="editArticle(article)" v-if="canEdit(article)">编辑</button>
              <button @click="deleteArticle(article.id)" v-if="canDelete(article)">删除</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
    
    <!-- 编辑文章模态框 -->
    <div v-if="editingArticle" style="position: fixed; top: 0; left: 0; width: 100%; height: 100%; background: rgba(0,0,0,0.5);">
      <div style="position: absolute; top: 50%; left: 50%; transform: translate(-50%, -50%); background: white; padding: 20px;">
        <h3>编辑文章</h3>
        <form @submit.prevent="updateArticle">
          <div>
            <label for="editTitle">标题:</label>
            <input type="text" id="editTitle" v-model="editingArticle.title" required />
          </div>
          <div>
            <label for="editContent">内容:</label>
            <textarea id="editContent" v-model="editingArticle.content" rows="5" required></textarea>
          </div>
          <button type="submit">保存</button>
          <button type="button" @click="cancelEdit">取消</button>
        </form>
      </div>
    </div>
    
    <div>{{ message }}</div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue';
import * as articleApi from '../api/articles';

interface Article {
  id: number;
  title: string;
  content: string;
  authorId: number;
  createdAt: string;
  updatedAt: string;
}

interface NewArticleData {
  title: string;
  content: string;
  authorId: number;
}

// 定义props接收消息状态
const props = defineProps({
  currentUserRole: {
    type: String,
    required: true
  }
});

// 定义emits用于向父组件传递消息
const emit = defineEmits<{ 'update-message': [message: string] }>();

const articles = ref<Article[]>([]);
const newArticle = ref<NewArticleData>({ title: '', content: '', authorId: 0 }); // 初始化为默认值
const editingArticle = ref<Article | null>(null);
const message = ref<string>('');

// 从localStorage获取当前登录用户的ID
const userId = computed<number>(() => {
  return parseInt(localStorage.getItem('userId') || '0');
});

// 在组件挂载后设置authorId
onMounted(() => {
  newArticle.value.authorId = userId.value;
  fetchData();
});

// 根据用户角色获取文章
const fetchData = async () => {
  try {
    let response;
    if (props.currentUserRole === 'admin') {
      // 管理员获取所有文章
      response = await articleApi.getAllArticles();
    } else {
      // 普通用户获取自己的文章
      response = await articleApi.getArticlesByAuthorId(userId.value);
    }
    
    if (response.success) {
      if (response.data && Array.isArray(response.data)) {
        articles.value = response.data as Article[];
      } else if (response.articles && Array.isArray(response.articles)) {
        articles.value = response.articles as unknown as Article[];
      } else {
        // 最后的安全兜底
        articles.value = [];
      }
      console.log('获取到的文章数据:', articles.value); // 添加调试日志
    } else {
      message.value = '获取文章失败';
      emit('update-message', message.value);
    }
  } catch (error) {
    message.value = '获取文章失败，请检查网络连接';
    emit('update-message', message.value);
    console.error('获取文章错误:', error);
  }
};

// 添加文章
const submitArticle = async () => {
  try {
    // 确保 authorId 是数字类型
    newArticle.value.authorId = userId.value;
    const response = await articleApi.addArticle(newArticle.value);
    if (response.success) {
      message.value = '文章添加成功';
      emit('update-message', message.value);
      newArticle.value = { title: '', content: '', authorId: userId.value };
      fetchData(); // 重新获取文章列表
    } else {
      message.value = '文章添加失败';
    }
  } catch (error) {
    message.value = '文章添加失败，请检查网络连接';
    emit('update-message', message.value);
    console.error('添加文章错误:', error);
  }
};

// 编辑文章
const editArticle = (article: Article) => {
  editingArticle.value = { ...article };
};

// 更新文章
const updateArticle = async () => {
  try {
    if (!editingArticle.value) return;
    const response = await articleApi.updateArticle(editingArticle.value.id, editingArticle.value);
    if (response.success) {
      message.value = '文章更新成功';
      emit('update-message', message.value);
      editingArticle.value = null;
      fetchData(); // 重新获取文章列表
    } else {
      message.value = '文章更新失败';
    }
  } catch (error) {
    message.value = '文章更新失败，请检查网络连接';
    emit('update-message', message.value);
    console.error('更新文章错误:', error);
  }
};

// 取消编辑
const cancelEdit = () => {
  editingArticle.value = null;
};

// 删除文章
const deleteArticle = async (id: number) => {
  if (confirm('确定要删除这篇文章吗？')) {
    try {
      const response = await articleApi.deleteArticle(id);
      if (response.success) {
        message.value = '文章删除成功';
        emit('update-message', message.value);
        fetchData(); // 重新获取文章列表
      } else {
        message.value = '文章删除失败';
      }
    } catch (error) {
      message.value = '文章删除失败，请检查网络连接';
      emit('update-message', message.value);
      console.error('删除文章错误:', error);
    }
  }
};

// 判断用户是否有权限编辑文章
const canEdit = (article: Article) => {
  // 管理员可以编辑任何文章，普通用户只能编辑自己的文章
  return props.currentUserRole === 'admin' || article.authorId === userId.value;
};

// 判断用户是否有权限删除文章
const canDelete = (article: Article) => {
  // 管理员可以删除任何文章，普通用户只能删除自己的文章
  return props.currentUserRole === 'admin' || article.authorId === userId.value;
};

// 格式化日期显示
const formatDate = (dateString: string) => {
  if (!dateString) return '未知时间';
  const date = new Date(dateString);
  if (isNaN(date.getTime())) return '无效日期';
  return date.toLocaleString('zh-CN');
};

// 暴露方法给父组件
defineExpose({
  fetchData
});
</script>