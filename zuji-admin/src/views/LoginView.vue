<template>
  <div class="login-wrap">
    <!-- 背景图 -->
    <div class="login-bg" :style="bgStyle"></div>

    <div class="login-card">
      <!-- Logo -->
      <div class="login-logo">
        <div class="logo-icon">🗺️</div>
        <div class="logo-text">
          <span class="logo-title">足迹</span>
          <span class="logo-sub">管理控制台</span>
        </div>
      </div>

      <h2 class="login-greeting">欢迎回来 👋</h2>
      <p class="login-hint">请使用管理员账号登录</p>

      <form @submit.prevent="doLogin" class="login-form">
        <div class="field">
          <label>用户名</label>
          <div class="input-wrap">
            <span class="input-icon">👤</span>
            <input
              v-model="form.username"
              placeholder="请输入管理员账号"
              autocomplete="username"
            />
          </div>
        </div>

        <div class="field">
          <label>密码</label>
          <div class="input-wrap">
            <span class="input-icon">🔒</span>
            <input
              v-model="form.password"
              :type="showPwd ? 'text' : 'password'"
              placeholder="请输入密码"
              autocomplete="current-password"
            />
            <span class="eye" @click="showPwd = !showPwd">
              {{ showPwd ? '🙈' : '👁️' }}
            </span>
          </div>
        </div>

        <div v-if="errMsg" class="err-tip">{{ errMsg }}</div>

        <button type="submit" class="btn btn-primary login-btn" :disabled="loading">
          <span v-if="loading" class="btn-spinner"></span>
          {{ loading ? '登录中…' : '登 录' }}
        </button>
      </form>

      <p class="login-footer">足迹 App · 管理端 v1.0</p>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth.js'
import bgImage from '../bg.jpg'

const router  = useRouter()
const auth    = useAuthStore()
const bgStyle = computed(() => ({
  backgroundImage: `url(${bgImage})`,
  backgroundSize: 'cover',
  backgroundPosition: 'center',
}))

const form    = reactive({ username: '', password: '' })
const loading = ref(false)
const errMsg  = ref('')
const showPwd = ref(false)

async function doLogin() {
  errMsg.value = ''
  if (!form.username.trim()) { errMsg.value = '请输入用户名'; return }
  if (!form.password)        { errMsg.value = '请输入密码';   return }
  loading.value = true
  try {
    await auth.login(form.username.trim(), form.password)
    router.push('/')
  } catch (e) {
    errMsg.value = typeof e === 'string' ? e : '登录失败，请检查账号密码'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-wrap {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--pink-pale);
  position: relative;
  overflow: hidden;
}

/* ── 背景区 ──────────────────────────────────────────────────────────────── */
.login-bg {
  position: absolute;
  inset: 0;
  /* background-image / size / position 由 :style 绑定注入，此处不设置 */
}

/* 装饰圆 */
.login-bg::before {
  content: '';
  position: absolute;
  width: 400px; height: 400px;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(244,145,154,0.15) 0%, transparent 70%);
  top: -100px; right: -100px;
}
.login-bg::after {
  content: '';
  position: absolute;
  width: 300px; height: 300px;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(244,145,154,0.10) 0%, transparent 70%);
  bottom: -80px; left: -80px;
}

/* ── 登录卡片 ─────────────────────────────────────────────────────────────── */
.login-card {
  position: relative;
  z-index: 1;
  width: 380px;
  background: rgba(255,255,255,0.92);
  backdrop-filter: blur(12px);
  border-radius: 20px;
  padding: 36px 36px 28px;
  box-shadow: 0 8px 40px rgba(244,145,154,0.18);
}

.login-logo {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 24px;
}
.logo-icon {
  width: 44px; height: 44px;
  background: linear-gradient(135deg, #F4919A, #F5C0CC);
  border-radius: 12px;
  display: flex; align-items: center; justify-content: center;
  font-size: 22px;
}
.logo-title { font-size: 18px; font-weight: 700; color: var(--text); display: block; }
.logo-sub   { font-size: 12px; color: var(--text-sec); }

.login-greeting {
  font-size: 22px;
  font-weight: 700;
  color: var(--text);
  margin-bottom: 4px;
}
.login-hint { font-size: 13px; color: var(--text-sec); margin-bottom: 24px; }

.login-form { display: flex; flex-direction: column; gap: 16px; }

.field label {
  display: block;
  font-size: 13px;
  font-weight: 500;
  color: var(--text-sec);
  margin-bottom: 6px;
}
.input-wrap {
  position: relative;
  display: flex;
  align-items: center;
}
.input-icon {
  position: absolute;
  left: 12px;
  font-size: 16px;
  pointer-events: none;
}
.input-wrap input {
  width: 100%;
  padding: 10px 40px 10px 38px;
  border: 1.5px solid var(--pink-border);
  border-radius: 12px;
  font-size: 14px;
  outline: none;
  background: var(--white);
  color: var(--text);
  transition: border-color .2s, box-shadow .2s;
}
.input-wrap input:focus {
  border-color: var(--pink);
  box-shadow: 0 0 0 3px rgba(244,145,154,0.15);
}
.eye {
  position: absolute;
  right: 12px;
  cursor: pointer;
  font-size: 16px;
  user-select: none;
}

.err-tip {
  background: #fff1f0;
  color: #cf1322;
  font-size: 13px;
  padding: 8px 12px;
  border-radius: 8px;
  border-left: 3px solid #ff4d4f;
}

.login-btn {
  width: 100%;
  height: 44px;
  justify-content: center;
  font-size: 15px;
  border-radius: 12px;
  background: linear-gradient(135deg, #F4919A, #E8899A);
  margin-top: 4px;
}
.login-btn:hover { background: linear-gradient(135deg, #e88190, #de7888); }

.btn-spinner {
  width: 14px; height: 14px;
  border: 2px solid rgba(255,255,255,0.4);
  border-top-color: white;
  border-radius: 50%;
  animation: spin .6s linear infinite;
}

.login-footer {
  text-align: center;
  font-size: 11.5px;
  color: var(--text-muted);
  margin-top: 20px;
}
</style>
