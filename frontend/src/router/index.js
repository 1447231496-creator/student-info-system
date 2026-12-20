import Vue from 'vue';
import VueRouter from 'vue-router';
import { authState, ensureAuth } from '@/store/auth';
import Login from '@/views/Login.vue';
import MainLayout from '@/layouts/MainLayout.vue';
import Students from '@/views/Students.vue';

Vue.use(VueRouter);

const routes = [
  {
    path: '/login',
    name: 'login',
    component: Login,
    meta: { title: '登录' }
  },
  {
    path: '/',
    component: MainLayout,
    redirect: '/students',
    children: [
      {
        path: 'students',
        name: 'students',
        component: Students,
        meta: { title: '学生管理' }
      }
    ]
  },
  {
    path: '*',
    redirect: '/students'
  }
];

const router = new VueRouter({
  mode: 'hash',
  routes
});

router.beforeEach(async (to, from, next) => {
  if (to.path === '/login') {
    if (authState.user) {
      const authenticated = await ensureAuth();
      if (authenticated) {
        next({ path: '/students' });
        return;
      }
    }
    next();
    return;
  }

  if (!authState.user) {
    next({ path: '/login', query: { redirect: to.fullPath } });
    return;
  }

  const authenticated = await ensureAuth();
  if (!authenticated) {
    next({ path: '/login', query: { redirect: to.fullPath } });
    return;
  }
  next();
});

router.afterEach((to) => {
  document.title = to.meta && to.meta.title
    ? `${to.meta.title} - 学生信息管理系统`
    : '学生信息管理系统';
});

export default router;
