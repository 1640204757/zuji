<template>
  <div class="page">
    <!-- 说明卡片 -->
    <div class="info-card card">
      <span class="info-icon">ℹ️</span>
      <span>在此处搜索用户并设置/取消管理员权限。设为管理员的用户可在小程序「我的」页面看到「核销预约」入口。</span>
    </div>

    <!-- 按手机号直接设置 -->
    <div class="card">
      <h3 class="section-title">📱 按手机号设置管理员</h3>
      <div class="phone-row">
        <input
          v-model="directPhone"
          class="filter-input"
          placeholder="输入手机号（需用户已绑定）"
          maxlength="11"
          style="width:220px"
        />
        <button class="btn btn-primary btn-sm" :disabled="directLoading" @click="doSetByPhone(true)">
          设为管理员
        </button>
        <button class="btn btn-ghost btn-sm" :disabled="directLoading" @click="doSetByPhone(false)">
          取消管理员
        </button>
      </div>
      <div v-if="directMsg" class="direct-msg" :class="directOk ? 'msg-ok' : 'msg-err'">{{ directMsg }}</div>
    </div>

    <!-- 搜索用户 -->
    <div class="card">
      <h3 class="section-title">🔍 搜索用户（昵称 / 手机号）</h3>
      <div class="search-row">
        <input
          v-model="keyword"
          class="filter-input"
          placeholder="输入昵称或手机号搜索"
          style="width:260px"
          @keyup.enter="doSearch"
        />
        <button class="btn btn-primary btn-sm" @click="doSearch">搜索</button>
      </div>

      <div v-if="searchLoading" class="empty-tip">搜索中…</div>
      <div v-else-if="searched && users.length === 0" class="empty-tip">未找到匹配用户</div>
      <table v-else-if="users.length > 0" class="user-table">
        <thead>
          <tr><th>ID</th><th>昵称</th><th>手机号</th><th>管理员</th><th>最后登录</th><th>操作</th></tr>
        </thead>
        <tbody>
          <tr v-for="u in users" :key="u.id">
            <td class="td-id">#{{ u.id }}</td>
            <td>
              <div class="user-cell">
                <img v-if="u.avatar" :src="u.avatar" class="u-avatar" />
                <div v-else class="u-avatar-def">{{ (u.nickname||'?')[0] }}</div>
                {{ u.nickname || '—' }}
              </div>
            </td>
            <td>{{ u.phone || '未绑定' }}</td>
            <td>
              <span class="status-tag" :class="u.isAdmin ? 'tag-admin' : 'tag-normal'">
                {{ u.isAdmin ? '管理员' : '普通用户' }}
              </span>
            </td>
            <td class="td-time">{{ u.lastLoginTime?.slice(0,16) || '—' }}</td>
            <td>
              <button
                v-if="!u.isAdmin"
                class="btn btn-primary btn-xs"
                @click="toggleAdmin(u, true)"
              >设为管理员</button>
              <button
                v-else
                class="btn btn-ghost btn-xs"
                @click="toggleAdmin(u, false)"
              >取消管理员</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { userApi } from '../api/index.js'

// ── 按手机号直接设置 ──────────────────────────────────────────────────────
const directPhone   = ref('')
const directLoading = ref(false)
const directMsg     = ref('')
const directOk      = ref(false)

async function doSetByPhone(isAdmin) {
  directMsg.value = ''
  if (directPhone.value.length !== 11) {
    directMsg.value = '请输入 11 位手机号'; directOk.value = false; return
  }
  directLoading.value = true
  try {
    await userApi.setAdminByPhone(directPhone.value, isAdmin)
    directMsg.value = isAdmin ? '设置成功，该用户现在是管理员' : '已取消管理员权限'
    directOk.value = true
  } catch (e) {
    directMsg.value = typeof e === 'string' ? e : '操作失败'
    directOk.value = false
  } finally {
    directLoading.value = false
  }
}

// ── 搜索 ──────────────────────────────────────────────────────────────────
const keyword       = ref('')
const users         = ref([])
const searchLoading = ref(false)
const searched      = ref(false)

async function doSearch() {
  if (!keyword.value.trim()) return
  searchLoading.value = true
  searched.value = false
  try {
    const res = await userApi.search(keyword.value.trim())
    users.value = res.data || []
    searched.value = true
  } catch { users.value = [] }
  finally { searchLoading.value = false }
}

async function toggleAdmin(u, isAdmin) {
  try {
    await userApi.setAdmin(u.id, isAdmin)
    u.isAdmin = isAdmin
    window.$toast?.(isAdmin ? '已设为管理员' : '已取消管理员', 'success')
  } catch (e) {
    window.$toast?.(typeof e === 'string' ? e : '操作失败', 'error')
  }
}
</script>

<style scoped>
.page { display: flex; flex-direction: column; gap: 16px; }

.card {
  background: rgba(255,255,255,0.82);
  backdrop-filter: blur(16px);
  border-radius: 14px;
  padding: 18px 20px;
  border: 1px solid rgba(244,145,154,0.18);
}

.info-card {
  display: flex; align-items: center; gap: 10px;
  font-size: 13px; color: var(--text-sec);
  background: rgba(244,145,154,0.07);
}
.info-icon { font-size: 18px; flex-shrink: 0; }

.section-title { font-size: 14px; font-weight: 700; color: var(--text); margin-bottom: 14px; }

.phone-row, .search-row {
  display: flex; align-items: center; gap: 10px; flex-wrap: wrap;
}

.filter-input {
  height: 34px; padding: 0 10px;
  border: 1.5px solid var(--pink-border); border-radius: 8px;
  font-size: 13px; color: var(--text); background: var(--white);
  outline: none;
}
.filter-input:focus { border-color: var(--pink); }

.direct-msg { margin-top: 10px; font-size: 13px; padding: 8px 12px; border-radius: 8px; }
.msg-ok  { background: #F0FDF4; color: #15803D; }
.msg-err { background: #FFF1F0; color: #CF1322; }

.empty-tip { text-align: center; padding: 30px; color: var(--text-muted); font-size: 13px; }

.user-table { width: 100%; border-collapse: collapse; font-size: 13px; margin-top: 14px; }
.user-table th {
  padding: 10px 12px; background: rgba(244,145,154,0.08);
  font-size: 12px; font-weight: 600; color: var(--text-sec);
  text-align: left; border-bottom: 1px solid rgba(244,145,154,0.18);
}
.user-table td {
  padding: 10px 12px; border-bottom: 1px solid rgba(244,145,154,0.1);
  vertical-align: middle; color: var(--text);
}
.user-table tr:last-child td { border-bottom: none; }
.user-table tr:hover td { background: rgba(244,145,154,0.04); }

.user-cell { display: flex; align-items: center; gap: 8px; }
.u-avatar {
  width: 28px; height: 28px; border-radius: 50%; object-fit: cover;
  flex-shrink: 0;
}
.u-avatar-def {
  width: 28px; height: 28px; border-radius: 50%;
  background: linear-gradient(135deg, #F4919A, #F5C0CC);
  display: flex; align-items: center; justify-content: center;
  color: #fff; font-size: 13px; font-weight: 700; flex-shrink: 0;
}

.td-id   { color: var(--text-muted); font-size: 12px; }
.td-time { color: var(--text-muted); font-size: 12px; white-space: nowrap; }

.status-tag { padding: 3px 10px; border-radius: 99px; font-size: 11px; font-weight: 600; }
.tag-admin  { background: rgba(244,145,154,0.18); color: var(--pink-deep); }
.tag-normal { background: #F5F5F5; color: #737373; }

.btn-xs {
  height: 26px; padding: 0 12px; font-size: 12px; border-radius: 6px;
  display: inline-flex; align-items: center;
}
</style>
