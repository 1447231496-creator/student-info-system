<template>
  <div class="login-page">
    <div class="login-shell">
      <section class="login-hero">
        <div>
          <div class="hero-brand">
            <span class="hero-mark">SI</span>
            <span class="hero-brand-text">Student Information</span>
          </div>

          <p class="hero-kicker">FULL-STACK COURSE PROJECT</p>
          <h1>把学生信息<br />管理得清清楚楚</h1>
          <p class="hero-copy">
            一个从数据库设计到前后端联调的完整练习：清晰的接口、可验证的权限、
            以及真正能跑起来的管理系统。
          </p>

          <ul class="hero-points">
            <li>
              <span class="point-icon"><i class="el-icon-lock"></i></span>
              <div>
                <strong>登录与角色权限</strong>
                <small>管理员可编辑，只读账号仅可查看。</small>
              </div>
            </li>
            <li>
              <span class="point-icon"><i class="el-icon-search"></i></span>
              <div>
                <strong>分页与条件检索</strong>
                <small>按学号或姓名搜索，按专业与状态筛选。</small>
              </div>
            </li>
            <li>
              <span class="point-icon"><i class="el-icon-s-grid"></i></span>
              <div>
                <strong>前后端分离</strong>
                <small>Vue + Element UI 调用 Spring Boot REST API。</small>
              </div>
            </li>
          </ul>
        </div>

        <div class="hero-footer">
          <span>Spring Boot</span>
          <span>MyBatis</span>
          <span>MySQL</span>
          <span>Vue 2.7</span>
          <span>Element UI</span>
        </div>
      </section>

      <section class="login-panel">
        <div class="login-box">
          <div class="login-mobile-brand">
            <span class="hero-mark">SI</span>
            <span>学生信息管理系统</span>
          </div>

          <p class="panel-kicker">WELCOME BACK</p>
          <h2>登录系统</h2>
          <p class="panel-copy">使用演示账号进入学生信息管理系统</p>

          <el-form
            ref="loginForm"
            :model="form"
            :rules="rules"
            class="login-form"
            @submit.native.prevent
          >
            <el-form-item prop="username">
              <el-input
                v-model.trim="form.username"
                prefix-icon="el-icon-user"
                placeholder="请输入用户名"
                size="large"
                autocomplete="username"
                @keyup.enter.native="handleLogin"
              />
            </el-form-item>
            <el-form-item prop="password">
              <el-input
                v-model="form.password"
                prefix-icon="el-icon-lock"
                placeholder="请输入密码"
                type="password"
                show-password
                size="large"
                autocomplete="current-password"
                @keyup.enter.native="handleLogin"
              />
            </el-form-item>
            <el-button
              type="primary"
              class="login-submit"
              size="large"
              :loading="loading"
              @click="handleLogin"
            >
              登 录
            </el-button>
          </el-form>

          <div class="demo-box">
            <div class="demo-title">
              <span>演示账号</span>
              <small>点击自动填充</small>
            </div>
            <button
              type="button"
              class="demo-option"
              @click="fillAccount('admin', 'Admin@123')"
            >
              <span class="demo-role">管理员</span>
              <code>admin / Admin@123</code>
            </button>
            <button
              type="button"
              class="demo-option"
              @click="fillAccount('viewer', 'Viewer@123')"
            >
              <span class="demo-role demo-role--readonly">只读</span>
              <code>viewer / Viewer@123</code>
            </button>
          </div>

          <p class="login-note">
            <i class="el-icon-info"></i>
            只读账号可查看列表，不能新增、修改或删除。
          </p>
        </div>
      </section>
    </div>

    <div class="login-copyright">课程全栈项目 · 本地演示环境</div>
  </div>
</template>

<script>
import { login } from '@/store/auth';

export default {
  name: 'Login',
  data() {
    return {
      loading: false,
      form: {
        username: '',
        password: ''
      },
      rules: {
        username: [
          { required: true, message: '请输入用户名', trigger: 'blur' },
          { min: 3, max: 30, message: '用户名长度为 3-30 位', trigger: 'blur' }
        ],
        password: [
          { required: true, message: '请输入密码', trigger: 'blur' },
          { min: 6, max: 30, message: '密码长度为 6-30 位', trigger: 'blur' }
        ]
      }
    };
  },
  methods: {
    fillAccount(username, password) {
      this.form.username = username;
      this.form.password = password;
      this.$nextTick(() => {
        if (this.$refs.loginForm) {
          this.$refs.loginForm.clearValidate();
        }
      });
    },
    handleLogin() {
      this.$refs.loginForm.validate(async (valid) => {
        if (!valid) {
          return;
        }
        this.loading = true;
        try {
          await login({
            username: this.form.username,
            password: this.form.password
          });
          this.$message.success('登录成功');
          const redirect = this.$route.query.redirect;
          const target = typeof redirect === 'string' && redirect.startsWith('/')
            ? redirect
            : '/students';
          this.$router.replace(target).catch(() => {});
        } catch (error) {
          // The Axios interceptor already shows the server's error message.
        } finally {
          this.loading = false;
        }
      });
    }
  }
};
</script>

<style scoped>
.login-page {
  position: relative;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 18px;
  padding: 28px;
  overflow: hidden;
  background:
    radial-gradient(circle at 15% 18%, rgba(63, 116, 255, 0.3), transparent 38%),
    radial-gradient(circle at 85% 80%, rgba(38, 92, 210, 0.22), transparent 40%),
    linear-gradient(140deg, #0a1831 0%, #122747 55%, #1a3766 100%);
}

.login-page::before,
.login-page::after {
  content: "";
  position: absolute;
  border-radius: 50%;
  pointer-events: none;
}

.login-page::before {
  width: 520px;
  height: 520px;
  top: -220px;
  right: -160px;
  background: radial-gradient(circle, rgba(91, 149, 255, 0.3), transparent 66%);
}

.login-page::after {
  width: 460px;
  height: 460px;
  bottom: -240px;
  left: -180px;
  background: radial-gradient(circle, rgba(47, 111, 237, 0.22), transparent 68%);
}

.login-shell {
  position: relative;
  z-index: 1;
  width: min(1100px, 100%);
  min-height: 610px;
  display: flex;
  overflow: hidden;
  border-radius: 28px;
  background: #ffffff;
  box-shadow: 0 32px 90px rgba(2, 9, 27, 0.35);
}

.login-hero {
  position: relative;
  flex: 1.08;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  padding: 48px 50px;
  color: #ffffff;
  overflow: hidden;
  background: linear-gradient(160deg, #163463 0%, #0e2348 56%, #0a1a33 100%);
}

.login-hero::after {
  content: "";
  position: absolute;
  width: 330px;
  height: 330px;
  right: -110px;
  top: 70px;
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 50%;
  box-shadow:
    0 0 0 36px rgba(255, 255, 255, 0.03),
    0 0 0 72px rgba(255, 255, 255, 0.02);
  pointer-events: none;
}

.login-hero > * {
  position: relative;
  z-index: 1;
}

.hero-brand {
  display: flex;
  align-items: center;
  gap: 12px;
}

.hero-mark {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 42px;
  height: 42px;
  border-radius: 13px;
  color: #ffffff;
  font-size: 15px;
  font-weight: 700;
  letter-spacing: 0.5px;
  background: linear-gradient(135deg, #5b95ff, #2459c9);
  box-shadow: 0 10px 24px rgba(37, 89, 201, 0.4);
}

.hero-brand-text {
  color: rgba(255, 255, 255, 0.86);
  font-size: 14px;
  letter-spacing: 0.02em;
}

.hero-kicker {
  margin: 44px 0 14px;
  color: #8eb6ff;
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 0.16em;
}

.login-hero h1 {
  margin: 0;
  font-size: 42px;
  font-weight: 700;
  line-height: 1.24;
  letter-spacing: -0.02em;
}

.hero-copy {
  max-width: 420px;
  margin: 20px 0 0;
  color: rgba(255, 255, 255, 0.68);
  font-size: 14px;
  line-height: 1.85;
}

.hero-points {
  margin: 32px 0 0;
  padding: 0;
  list-style: none;
}

.hero-points li {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  margin-top: 18px;
}

.hero-points li:first-child {
  margin-top: 0;
}

.point-icon {
  flex: 0 0 34px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 34px;
  height: 34px;
  border-radius: 10px;
  color: #9dc0ff;
  font-size: 16px;
  background: rgba(255, 255, 255, 0.07);
  border: 1px solid rgba(255, 255, 255, 0.08);
}

.hero-points strong {
  display: block;
  color: rgba(255, 255, 255, 0.92);
  font-size: 14px;
  font-weight: 600;
}

.hero-points small {
  display: block;
  margin-top: 4px;
  color: rgba(255, 255, 255, 0.55);
  font-size: 12px;
  line-height: 1.5;
}

.hero-footer {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 32px;
}

.hero-footer span {
  padding: 5px 10px;
  border: 1px solid rgba(255, 255, 255, 0.12);
  border-radius: 999px;
  color: rgba(255, 255, 255, 0.6);
  font-size: 11px;
  background: rgba(255, 255, 255, 0.04);
}

.login-panel {
  flex: 0.92;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 42px 50px;
  background: #ffffff;
}

.login-box {
  width: 100%;
  max-width: 360px;
}

.login-mobile-brand {
  display: none;
  align-items: center;
  gap: 10px;
  margin-bottom: 26px;
  color: #1e293b;
  font-size: 14px;
  font-weight: 600;
}

.panel-kicker {
  margin: 0 0 10px;
  color: #2f6fed;
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 0.16em;
}

.login-box h2 {
  margin: 0;
  color: #10213f;
  font-size: 30px;
  font-weight: 700;
  letter-spacing: -0.02em;
}

.panel-copy {
  margin: 10px 0 26px;
  color: #64748b;
  font-size: 13px;
}

.login-submit {
  width: 100%;
  height: 46px;
  border-radius: 9px;
  font-size: 15px;
  font-weight: 600;
  letter-spacing: 0.15em;
}

.demo-box {
  margin-top: 24px;
  padding: 14px;
  border: 1px solid #e8eef8;
  border-radius: 12px;
  background: #f8faff;
}

.demo-title {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 8px;
  color: #475569;
  font-size: 12px;
  font-weight: 600;
}

.demo-title small {
  color: #94a3b8;
  font-size: 11px;
  font-weight: 400;
}

.demo-option {
  display: flex;
  width: 100%;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  margin-top: 8px;
  padding: 9px 10px;
  border: 1px solid #e4ebf6;
  border-radius: 9px;
  color: #334155;
  background: #ffffff;
  cursor: pointer;
  transition: border-color 0.2s ease, box-shadow 0.2s ease, transform 0.2s ease;
}

.demo-option:hover {
  border-color: #9ebcff;
  box-shadow: 0 4px 14px rgba(47, 111, 237, 0.1);
  transform: translateY(-1px);
}

.demo-option code {
  color: #1f3f82;
  font-family: ui-monospace, SFMono-Regular, Menlo, Consolas, monospace;
  font-size: 11px;
}

.demo-role {
  flex: 0 0 auto;
  padding: 2px 8px;
  border-radius: 999px;
  color: #2f6fed;
  background: #edf4ff;
  font-size: 11px;
  font-weight: 600;
}

.demo-role--readonly {
  color: #64748b;
  background: #eef2f7;
}

.login-note {
  display: flex;
  align-items: flex-start;
  gap: 6px;
  margin: 16px 0 0;
  color: #94a3b8;
  font-size: 12px;
  line-height: 1.6;
}

.login-note i {
  margin-top: 2px;
  color: #7f9cc8;
}

.login-copyright {
  position: relative;
  z-index: 1;
  color: rgba(255, 255, 255, 0.38);
  font-size: 12px;
  letter-spacing: 0.02em;
}

@media (max-width: 900px) {
  .login-shell {
    max-width: 470px;
    min-height: auto;
  }

  .login-hero {
    display: none;
  }

  .login-panel {
    padding: 36px 32px;
  }

  .login-mobile-brand {
    display: flex;
  }
}

@media (max-width: 480px) {
  .login-page {
    padding: 16px;
  }

  .login-panel {
    padding: 28px 22px;
  }

  .login-box h2 {
    font-size: 26px;
  }

  .demo-option {
    align-items: flex-start;
    flex-direction: column;
  }
}
</style>
