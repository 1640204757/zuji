<template>
  <div class="layout" :style="{ backgroundImage: `url(${bgImage})` }">
    <!-- ── 侧边栏 ─────────────────────────────────────────────────── -->
    <aside class="sidebar">
      <!-- Logo -->
      <div class="sidebar-logo">
        <div class="s-logo-icon">🗺️</div>
        <div>
          <div class="s-logo-name">足迹</div>
          <div class="s-logo-sub">管理控制台</div>
        </div>
      </div>

      <!-- 导航菜单 -->
      <nav class="sidebar-nav">
        <RouterLink
          v-for="item in menus"
          :key="item.path"
          :to="item.path"
          class="nav-item"
          :class="{ active: route.path === item.path }"
        >
          <span class="nav-icon">{{ item.icon }}</span>
          <span class="nav-label">{{ item.label }}</span>
          <span v-if="item.badge" class="nav-badge">{{ item.badge }}</span>
        </RouterLink>
      </nav>

      <!-- 底部引言 -->
      <div class="sidebar-footer">
        <p class="sidebar-quote">"每一处足迹，<br/>都是温柔的故事。"</p>
      </div>
    </aside>

    <!-- ── 主体 ──────────────────────────────────────────────────── -->
    <div class="main-wrap">
      <!-- 顶栏 -->
      <header class="topbar">
        <div class="topbar-title">{{ pageTitle }}</div>
        <div class="topbar-right">
          <div class="admin-badge" title="点击修改密码" @click="openChangePwd">
            <div class="admin-avatar">{{ avatarChar }}</div>
            <div class="admin-info">
              <span class="admin-name">{{ auth.adminInfo?.nickname || '管理员' }}</span>
              <span class="admin-role">{{ roleLabel }}</span>
            </div>
          </div>
          <button class="btn btn-ghost btn-sm" @click="doLogout">退出</button>
        </div>
      </header>

      <!-- 页面内容 -->
      <main class="content">
        <RouterView />
      </main>
    </div>
  </div>

  <!-- 修改密码弹窗 -->
  <div v-if="pwdModal.show" class="modal-mask" @click.self="closePwdModal">
    <div class="modal-box">
      <h3 class="modal-title">🔒 修改密码</h3>

      <div class="pwd-field">
        <label>原密码</label>
        <div class="pwd-input-wrap">
          <input
            v-model="pwdModal.oldPwd"
            :type="pwdModal.showOld ? 'text' : 'password'"
            placeholder="请输入当前密码"
            autocomplete="current-password"
          />
          <span class="eye" @click="pwdModal.showOld = !pwdModal.showOld">
            {{ pwdModal.showOld ? '🙈' : '👁️' }}
          </span>
        </div>
      </div>

      <div class="pwd-field">
        <label>新密码</label>
        <div class="pwd-input-wrap">
          <input
            v-model="pwdModal.newPwd"
            :type="pwdModal.showNew ? 'text' : 'password'"
            placeholder="6~32 位"
            autocomplete="new-password"
          />
          <span class="eye" @click="pwdModal.showNew = !pwdModal.showNew">
            {{ pwdModal.showNew ? '🙈' : '👁️' }}
          </span>
        </div>
      </div>

      <div class="pwd-field">
        <label>确认新密码</label>
        <div class="pwd-input-wrap">
          <input
            v-model="pwdModal.confirmPwd"
            :type="pwdModal.showConfirm ? 'text' : 'password'"
            placeholder="再次输入新密码"
            autocomplete="new-password"
          />
          <span class="eye" @click="pwdModal.showConfirm = !pwdModal.showConfirm">
            {{ pwdModal.showConfirm ? '🙈' : '👁️' }}
          </span>
        </div>
      </div>

      <div v-if="pwdModal.errMsg" class="pwd-err">{{ pwdModal.errMsg }}</div>

      <div class="modal-btns">
        <button class="btn btn-ghost" @click="closePwdModal">取消</button>
        <button
          class="btn btn-primary"
          :disabled="pwdModal.loading"
          @click="doChangePwd"
        >
          <span v-if="pwdModal.loading" class="btn-spinner"></span>
          确认修改
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, reactive } from 'vue'
import { RouterLink, RouterView, useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth.js'
import { authApi } from '../api/index.js'
import bgImage from '../bg.jpg'

const route  = useRoute()
const router = useRouter()
const auth   = useAuthStore()

const menus = [
  { path: '/checkin',     icon: '📋', label: '打卡审核' },
  { path: '/comment',     icon: '💬', label: '评论管理' },
  { path: '/reservation', icon: '📅', label: '预约管理' },
  { path: '/user-manage', icon: '👥', label: '用户管理' },
]

const pageTitle = computed(() => {
  const m = menus.find(m => route.path.startsWith(m.path))
  return m?.label || '足迹管理'
})

const avatarChar = computed(() => {
  const name = auth.adminInfo?.nickname || 'A'
  return name.slice(-1).toUpperCase()
})

const roleLabel = computed(() => {
  const r = auth.adminInfo?.role
  return r === 'SUPER_ADMIN' ? '超级管理员' : '管理员'
})

async function doLogout() {
  await auth.logout()
  router.push('/login')
}

// ── 修改密码 ──────────────────────────────────────────────────────────────────
const pwdModal = reactive({
  show: false,
  oldPwd: '', newPwd: '', confirmPwd: '',
  showOld: false, showNew: false, showConfirm: false,
  loading: false, errMsg: '',
})

function openChangePwd() {
  pwdModal.show       = true
  pwdModal.oldPwd     = ''
  pwdModal.newPwd     = ''
  pwdModal.confirmPwd = ''
  pwdModal.showOld    = false
  pwdModal.showNew    = false
  pwdModal.showConfirm = false
  pwdModal.loading    = false
  pwdModal.errMsg     = ''
}

function closePwdModal() {
  pwdModal.show = false
}

async function doChangePwd() {
  pwdModal.errMsg = ''
  if (!pwdModal.oldPwd)     { pwdModal.errMsg = '请输入原密码'; return }
  if (!pwdModal.newPwd)     { pwdModal.errMsg = '请输入新密码'; return }
  if (pwdModal.newPwd.length < 6) { pwdModal.errMsg = '新密码至少 6 位'; return }
  if (pwdModal.newPwd !== pwdModal.confirmPwd) { pwdModal.errMsg = '两次新密码不一致'; return }

  pwdModal.loading = true
  try {
    await authApi.changePassword({
      oldPassword: pwdModal.oldPwd,
      newPassword: pwdModal.newPwd,
    })
    window.$toast('密码修改成功，请重新登录', 'success', 3000)
    pwdModal.show = false
    // 后端已删除 token，清本地并跳转
    setTimeout(() => {
      auth.logout()
      router.push('/login')
    }, 1500)
  } catch (e) {
    pwdModal.errMsg = typeof e === 'string' ? e : '修改失败，请重试'
  } finally {
    pwdModal.loading = false
  }
}
</script>

<style scoped>
/* ── 整体布局（背景图 + 固定） ────────────────────────────────────────────── */
.layout {
  display: flex;
  min-height: 100vh;
  background-size: cover;
  background-position: center;
  background-attachment: fixed;
  /* 无图时的粉色渐变 fallback */
  background-color: var(--pink-pale);
}

/* ── 侧边栏（玻璃质感） ───────────────────────────────────────────────────── */
.sidebar {
  width: var(--sidebar-w);
  min-height: 100vh;
  background: rgba(255, 255, 255, 0.72);
  backdrop-filter: blur(22px);
  -webkit-backdrop-filter: blur(22px);
  border-right: 1px solid rgba(244, 145, 154, 0.25);
  display: flex;
  flex-direction: column;
  position: fixed;
  left: 0; top: 0;
  z-index: 100;
}

.sidebar-logo {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 22px 20px 18px;
  border-bottom: 1px solid rgba(244, 145, 154, 0.2);
}
.s-logo-icon {
  width: 36px; height: 36px;
  background: linear-gradient(135deg, #F4919A, #F5C0CC);
  border-radius: 10px;
  display: flex; align-items: center; justify-content: center;
  font-size: 18px; flex-shrink: 0;
}
.s-logo-name { font-size: 16px; font-weight: 700; color: var(--text); }
.s-logo-sub  { font-size: 11px; color: var(--text-muted); }

.sidebar-nav { padding: 16px 12px; flex: 1; display: flex; flex-direction: column; gap: 4px; }

.nav-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 14px;
  border-radius: 10px;
  font-size: 14px;
  color: var(--text-sec);
  transition: all .16s;
  position: relative;
}
.nav-item:hover { background: rgba(244,145,154,0.12); color: var(--pink); }
.nav-item.active {
  background: rgba(244,145,154,0.18);
  color: var(--pink-deep);
  font-weight: 600;
}
.nav-icon  { font-size: 17px; }
.nav-label { flex: 1; }
.nav-badge {
  background: var(--pink);
  color: #fff;
  font-size: 11px;
  padding: 1px 7px;
  border-radius: 10px;
}

.sidebar-footer {
  padding: 16px 20px 24px;
  border-top: 1px solid rgba(244, 145, 154, 0.2);
}
.sidebar-quote {
  font-size: 12px;
  color: var(--text-muted);
  line-height: 1.7;
  font-style: italic;
}

/* ── 主体 ─────────────────────────────────────────────────────────────────── */
.main-wrap {
  margin-left: var(--sidebar-w);
  flex: 1;
  display: flex;
  flex-direction: column;
  min-height: 100vh;
}

.topbar {
  height: 60px;
  background: rgba(255, 255, 255, 0.68);
  backdrop-filter: blur(18px);
  -webkit-backdrop-filter: blur(18px);
  border-bottom: 1px solid rgba(244, 145, 154, 0.22);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 28px;
  position: sticky;
  top: 0;
  z-index: 50;
}
.topbar-title {
  font-size: 17px;
  font-weight: 700;
  color: var(--text);
}
.topbar-right {
  display: flex;
  align-items: center;
  gap: 14px;
}

.admin-badge {
  display: flex;
  align-items: center;
  gap: 8px;
}
.admin-avatar {
  width: 34px; height: 34px;
  background: linear-gradient(135deg, #F4919A, #F5C0CC);
  border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
  color: #fff;
  font-weight: 700;
  font-size: 14px;
}
.admin-name {
  font-size: 13.5px;
  font-weight: 600;
  color: var(--text);
  display: block;
}
.admin-role {
  font-size: 11px;
  color: var(--text-muted);
}

.content {
  flex: 1;
  padding: 28px;
  background: transparent;
}

/* 顶栏管理员信息可点击 */
.admin-badge {
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 10px;
  transition: background .15s;
}
.admin-badge:hover { background: rgba(244,145,154,0.12); }

/* 修改密码弹窗 */
.modal-mask {
  position: fixed; inset: 0;
  background: rgba(0, 0, 0, 0.35);
  display: flex; align-items: center; justify-content: center;
  z-index: 1000;
}
.modal-box {
  background: var(--white);
  border-radius: 16px;
  padding: 28px;
  width: 380px;
  box-shadow: 0 8px 40px rgba(0, 0, 0, 0.16);
}
.modal-title { font-size: 16px; font-weight: 700; margin-bottom: 18px; color: var(--text); }

.pwd-field { margin-bottom: 14px; }
.pwd-field label {
  display: block;
  font-size: 13px;
  font-weight: 500;
  color: var(--text-sec);
  margin-bottom: 6px;
}
.pwd-input-wrap {
  position: relative;
  display: flex;
  align-items: center;
}
.pwd-input-wrap input {
  width: 100%;
  padding: 10px 38px 10px 14px;
  border: 1.5px solid var(--pink-border);
  border-radius: 10px;
  font-size: 14px;
  outline: none;
  background: var(--white);
  color: var(--text);
  transition: border-color .2s, box-shadow .2s;
  box-sizing: border-box;
}
.pwd-input-wrap input:focus {
  border-color: var(--pink);
  box-shadow: 0 0 0 3px rgba(244, 145, 154, 0.15);
}
.eye {
  position: absolute;
  right: 10px;
  cursor: pointer;
  font-size: 15px;
  user-select: none;
}

.pwd-err {
  background: #fff1f0;
  color: #cf1322;
  font-size: 12.5px;
  padding: 7px 12px;
  border-radius: 8px;
  border-left: 3px solid #ff4d4f;
  margin-bottom: 12px;
}

.modal-btns { display: flex; gap: 10px; justify-content: flex-end; margin-top: 20px; }

.btn-spinner {
  display: inline-block;
  width: 13px; height: 13px;
  border: 2px solid rgba(255, 255, 255, 0.4);
  border-top-color: white;
  border-radius: 50%;
  animation: spin .6s linear infinite;
  margin-right: 6px;
  vertical-align: middle;
}
@keyframes spin { to { transform: rotate(360deg); } }
</style>
