import { createRouter, createWebHistory } from 'vue-router';
import Login from '../components/Login.vue';
import Admin from '../components/Admin.vue';
import User from '../components/User.vue';


const routes = [
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/login',
    name: 'Login',
    component: Login
  },

  {
    path: '/admin',
    name: 'Admin',
    component: Admin,
    meta: { requiresAuth: true, role: 'admin' }
  },
  {
    path: '/user',
    name: 'User',
    component: User,
    meta: { requiresAuth: true, role: 'user' }
  }
];

const router = createRouter({
  history: createWebHistory(),
  routes
});

// 路由守卫
router.beforeEach((_to, _from, next) => {
  if (_to.matched.some(record => record.meta.requiresAuth)) {
    const userRole = localStorage.getItem('userRole');
    if (!userRole) {
      // 未登录，跳转到登录页
      next({
        path: '/login',
        query: { redirect: _to.fullPath }
      });
    } else {
      // 检查角色权限
      if (_to.meta.role === 'admin' && userRole !== 'admin') {
        // 普通用户访问管理员页面，跳转到文章页
        next('/articles');
      } else {
        // 有权限，继续访问
        next();
      }
    }
  } else {
    // 不需要登录的页面，直接访问
    next();
  }
});

export default router;