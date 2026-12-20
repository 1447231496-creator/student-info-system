<template>
  <div class="app-shell">
    <aside class="sidebar">
      <div class="brand-row">
        <span class="brand-mark">SI</span>
        <div class="brand-copy">
          <strong>学生信息</strong>
          <small>管理系统</small>
        </div>
      </div>

      <div class="nav-block">
        <p class="nav-label">工作台</p>
        <router-link to="/students" class="nav-item" active-class="is-active">
          <i class="el-icon-user"></i>
          <span>学生管理</span>
        </router-link>
      </div>

      <div class="sidebar-card">
        <i class="el-icon-collection"></i>
        <strong>前后端分离练习</strong>
        <small>Spring Boot + MyBatis + Vue + Element UI</small>
      </div>
    </aside>

    <div class="main-area">
      <header class="topbar">
        <div class="topbar-left">
          <div class="topbar-eyebrow">STUDENT INFORMATION</div>
          <h1>{{ currentTitle }}</h1>
        </div>

        <div class="topbar-right">
          <el-tag
            v-if="isAdmin"
            class="role-tag"
            type="success"
            effect="plain"
            size="small"
          >
            管理员 · 可编辑
          </el-tag>
          <el-tag v-else class="role-tag" type="info" effect="plain" size="small">
            只读账号
          </el-tag>

          <el-dropdown trigger="click" class="user-dropdown" @command="handleCommand">
            <span class="user-chip">
              <span class="avatar">{{ initials }}</span>
              <span class="user-meta">
                <strong>{{ user.displayName || user.username }}</strong>
                <small>@{{ user.username }}</small>
              </span>
              <i class="el-icon-arrow-down"></i>
            </span>
            <el-dropdown-menu slot="dropdown">
              <el-dropdown-item disabled>
                <span class="dropdown-role">当前角色：{{ roleText }}</span>
              </el-dropdown-item>
              <el-dropdown-item divided command="logout" icon="el-icon-switch-button">
                退出登录
              </el-dropdown-item>
            </el-dropdown-menu>
          </el-dropdown>
        </div>
      </header>

      <main class="page-body">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script>
import { authState, logout } from '@/store/auth';

export default {
  name: 'MainLayout',
  computed: {
    user() {
      return authState.user || { displayName: '访客', username: 'guest', role: '' };
    },
    isAdmin() {
      return this.user.role === 'ADMIN';
    },
    roleText() {
      if (this.isAdmin) {
        return '管理员';
      }
      return this.user.role === 'USER' ? '只读访客' : '未登录';
    },
    initials() {
      const name = this.user.displayName || this.user.username || 'U';
      return name.slice(0, 1).toUpperCase();
    },
    currentTitle() {
      return (this.$route.meta && this.$route.meta.title) || '工作台';
    }
  },
  methods: {
    handleCommand(command) {
      if (command !== 'logout') {
        return;
      }
      this.$confirm('退出后需要重新登录，确定退出吗？', '退出登录', {
        confirmButtonText: '退出',
        cancelButtonText: '取消',
        type: 'warning'
      })
        .then(async () => {
          await logout();
          this.$message.success('已退出登录');
          this.$router.replace('/login').catch(() => {});
        })
        .catch(() => {});
    }
  }
};
</script>

<style scoped>
.app-shell {
  min-height: 100vh;
  display: flex;
  background: #f3f6fb;
}

.sidebar {
  position: fixed;
  top: 0;
  bottom: 0;
  left: 0;
  z-index: 20;
  width: 232px;
  display: flex;
  flex-direction: column;
  padding: 24px 18px 20px;
  color: #ffffff;
  background:
    radial-gradient(circle at 0% 0%, rgba(65, 119, 255, 0.28), transparent 35%),
    linear-gradient(180deg, #12233f 0%, #0d1b33 100%);
}

.brand-row {
  display: flex;
  align-items: center;
  gap: 11px;
  padding: 0 6px;
}

.brand-mark {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
  border-radius: 12px;
  color: #ffffff;
  font-size: 14px;
  font-weight: 700;
  background: linear-gradient(135deg, #5b95ff, #2459c9);
  box-shadow: 0 8px 22px rgba(37, 89, 201, 0.35);
}

.brand-copy {
  display: flex;
  flex-direction: column;
  line-height: 1.25;
}

.brand-copy strong {
  font-size: 16px;
  font-weight: 600;
  letter-spacing: 0.02em;
}

.brand-copy small {
  margin-top: 4px;
  color: rgba(255, 255, 255, 0.46);
  font-size: 11px;
  letter-spacing: 0.08em;
}

.nav-block {
  margin-top: 48px;
}

.nav-label {
  margin: 0 0 10px;
  padding: 0 12px;
  color: rgba(255, 255, 255, 0.34);
  font-size: 10px;
  font-weight: 600;
  letter-spacing: 0.14em;
}

.nav-item {
  position: relative;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 14px;
  border-radius: 10px;
  color: rgba(255, 255, 255, 0.67);
  font-size: 14px;
  text-decoration: none;
  transition: color 0.2s ease, background 0.2s ease;
}

.nav-item i {
  font-size: 16px;
}

.nav-item:hover {
  color: #ffffff;
  background: rgba(255, 255, 255, 0.06);
}

.nav-item.is-active {
  color: #ffffff;
  background: linear-gradient(90deg, rgba(78, 137, 255, 0.34), rgba(78, 137, 255, 0.08));
  box-shadow: inset 3px 0 0 #6a9eff;
}

.sidebar-card {
  margin-top: auto;
  padding: 16px;
  border: 1px solid rgba(255, 255, 255, 0.07);
  border-radius: 14px;
  background: rgba(255, 255, 255, 0.045);
}

.sidebar-card i {
  display: block;
  margin-bottom: 12px;
  color: #82adff;
  font-size: 19px;
}

.sidebar-card strong {
  display: block;
  color: rgba(255, 255, 255, 0.83);
  font-size: 12px;
  font-weight: 600;
}

.sidebar-card small {
  display: block;
  margin-top: 6px;
  color: rgba(255, 255, 255, 0.42);
  font-size: 11px;
  line-height: 1.7;
}

.main-area {
  flex: 1;
  min-width: 0;
  margin-left: 232px;
}

.topbar {
  position: sticky;
  top: 0;
  z-index: 10;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  padding: 19px 32px;
  border-bottom: 1px solid #e9eef7;
  background: rgba(255, 255, 255, 0.95);
  box-shadow: 0 4px 18px rgba(15, 23, 42, 0.03);
  backdrop-filter: blur(10px);
}

.topbar-eyebrow {
  margin-bottom: 5px;
  color: #8aa3c8;
  font-size: 9px;
  font-weight: 700;
  letter-spacing: 0.16em;
}

.topbar-left h1 {
  margin: 0;
  color: #1e293b;
  font-size: 21px;
  font-weight: 600;
  letter-spacing: -0.01em;
}

.topbar-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.role-tag {
  border-radius: 999px;
}

.user-chip {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  padding: 5px 8px 5px 5px;
  border-radius: 12px;
  cursor: pointer;
  transition: background 0.2s ease;
}

.user-chip:hover {
  background: #f4f8ff;
}

.avatar {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  border-radius: 50%;
  color: #ffffff;
  font-size: 14px;
  font-weight: 600;
  background: linear-gradient(135deg, #2f6fed, #79a7ff);
  box-shadow: 0 5px 14px rgba(47, 111, 237, 0.24);
}

.user-meta {
  display: flex;
  flex-direction: column;
  line-height: 1.25;
}

.user-meta strong {
  color: #263449;
  font-size: 13px;
  font-weight: 600;
}

.user-meta small {
  margin-top: 4px;
  color: #94a3b8;
  font-size: 11px;
}

.user-chip > i {
  margin-left: 2px;
  color: #9aa9bf;
  font-size: 12px;
}

.dropdown-role {
  color: #64748b;
  font-size: 12px;
}

.page-body {
  width: 100%;
  max-width: 1440px;
  margin: 0 auto;
  padding: 28px 32px 44px;
}

@media (max-width: 980px) {
  .app-shell {
    flex-direction: column;
  }

  .sidebar {
    position: static;
    width: 100%;
    flex-direction: row;
    align-items: center;
    gap: 18px;
    padding: 13px 18px;
  }

  .brand-row {
    padding: 0;
  }

  .brand-copy small {
    display: none;
  }

  .nav-block {
    margin-top: 0;
    margin-left: auto;
  }

  .nav-label,
  .sidebar-card {
    display: none;
  }

  .nav-item {
    padding: 9px 12px;
  }

  .nav-item.is-active {
    box-shadow: inset 0 -2px 0 #6a9eff;
  }

  .main-area {
    margin-left: 0;
  }

  .topbar {
    padding: 15px 20px;
  }

  .page-body {
    padding: 20px 18px 32px;
  }
}

@media (max-width: 620px) {
  .topbar {
    align-items: flex-start;
    flex-direction: column;
    gap: 12px;
  }

  .topbar-right {
    width: 100%;
    justify-content: space-between;
  }

  .role-tag {
    order: 2;
  }

  .user-meta {
    display: none;
  }
}
</style>
