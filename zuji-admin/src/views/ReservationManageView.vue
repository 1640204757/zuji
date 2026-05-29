<template>
  <div class="page">
    <!-- 筛选栏 -->
    <div class="filter-bar card">
      <div class="filter-group">
        <label>到访日期</label>
        <input type="date" v-model="filter.date" class="filter-input" />
      </div>
      <div class="filter-group">
        <label>状态</label>
        <select v-model="filter.status" class="filter-input">
          <option value="">全部</option>
          <option value="0">待审核</option>
          <option value="1">预约成功（待核销）</option>
          <option value="2">已核销</option>
          <option value="3">已取消</option>
        </select>
      </div>
      <button class="btn btn-primary btn-sm" @click="load">查询</button>
      <button class="btn btn-ghost btn-sm" @click="reset">重置</button>
    </div>

    <!-- 统计卡片 -->
    <div class="stat-row">
      <div class="stat-card">
        <div class="stat-num">{{ total }}</div>
        <div class="stat-label">全部</div>
      </div>
      <div class="stat-card stat-review">
        <div class="stat-num">{{ reviewing }}</div>
        <div class="stat-label">待审核</div>
      </div>
      <div class="stat-card stat-pending">
        <div class="stat-num">{{ pending }}</div>
        <div class="stat-label">待核销</div>
      </div>
      <div class="stat-card stat-done">
        <div class="stat-num">{{ verified }}</div>
        <div class="stat-label">已核销</div>
      </div>
    </div>

    <!-- 表格 -->
    <div class="card table-card">
      <div v-if="loading" class="empty-tip">加载中…</div>
      <div v-else-if="list.length === 0" class="empty-tip">暂无预约记录</div>
      <table v-else class="res-table">
        <thead>
          <tr>
            <th>ID</th><th>到访日期</th><th>预约人</th><th>联系电话</th>
            <th>校内联系人</th><th>人数</th><th>状态</th><th>提交时间</th><th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="r in list" :key="r.id">
            <td class="td-id">#{{ r.id }}</td>
            <td>{{ r.visitDate }}</td>
            <td>
              {{ r.bookerName }}<br/>
              <span class="sub-text">{{ r.userNickname !== '游客' ? r.userNickname : '' }}</span>
            </td>
            <td>{{ r.bookerPhone }}</td>
            <td>{{ r.contactName }}<br/><span class="sub-text">{{ r.contactPhone }}</span></td>
            <td class="td-center">{{ r.personCount }} 人</td>
            <td>
              <span class="status-tag" :class="statusClass(r.status)">{{ r.statusLabel }}</span>
            </td>
            <td class="td-time">{{ r.createTime?.slice(0,16) }}</td>
            <td class="td-ops">
              <!-- 待审核：显示「同意」按钮 -->
              <button
                v-if="r.status === 0"
                class="btn btn-approve btn-xs"
                :disabled="actionId === r.id"
                @click="doApprove(r)"
              >✓ 同意</button>
              <!-- 已同意/待核销：显示「核销」按钮 -->
              <button
                v-else-if="r.status === 1"
                class="btn btn-primary btn-xs"
                :disabled="actionId === r.id"
                @click="doVerify(r)"
              >核销</button>
              <span v-else class="done-text">—</span>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { reservationApi } from '../api/index.js'

const list     = ref([])
const loading  = ref(false)
const actionId = ref(null)   // 防止重复点击

const filter = ref({ date: '', status: '' })

const total     = computed(() => list.value.length)
const reviewing = computed(() => list.value.filter(r => r.status === 0).length)
const pending   = computed(() => list.value.filter(r => r.status === 1).length)
const verified  = computed(() => list.value.filter(r => r.status === 2).length)

async function load() {
  loading.value = true
  try {
    const params = {}
    if (filter.value.date)           params.date   = filter.value.date
    if (filter.value.status !== '')  params.status = filter.value.status
    const res = await reservationApi.list(params)
    list.value = res.data || []
  } catch { list.value = [] }
  finally { loading.value = false }
}

function reset() {
  filter.value = { date: '', status: '' }
  load()
}

async function doApprove(r) {
  if (!confirm(`确认同意预约 #${r.id}（${r.bookerName}，${r.visitDate}）？`)) return
  actionId.value = r.id
  try {
    await reservationApi.approve(r.id)
    r.status      = 1
    r.statusLabel = '预约成功'
    window.$toast?.('已同意，用户将看到预约成功', 'success', 3000)
  } catch (e) {
    window.$toast?.(typeof e === 'string' ? e : '操作失败', 'error')
  } finally {
    actionId.value = null
  }
}

async function doVerify(r) {
  if (!confirm(`确认核销预约 #${r.id}（${r.bookerName}，${r.visitDate}）？`)) return
  actionId.value = r.id
  try {
    await reservationApi.verify(r.id)
    r.status      = 2
    r.statusLabel = '已核销'
    window.$toast?.('核销成功', 'success')
  } catch (e) {
    window.$toast?.(typeof e === 'string' ? e : '核销失败', 'error')
  } finally {
    actionId.value = null
  }
}

function statusClass(status) {
  if (status === 0) return 'tag-review'
  if (status === 1) return 'tag-pending'
  if (status === 2) return 'tag-done'
  return 'tag-cancel'
}

onMounted(load)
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

.filter-bar { display: flex; align-items: flex-end; gap: 16px; flex-wrap: wrap; }
.filter-group { display: flex; flex-direction: column; gap: 5px; }
.filter-group label { font-size: 12px; color: var(--text-sec); font-weight: 500; }
.filter-input {
  height: 34px; padding: 0 10px;
  border: 1.5px solid var(--pink-border); border-radius: 8px;
  font-size: 13px; color: var(--text); background: var(--white);
  outline: none;
}
.filter-input:focus { border-color: var(--pink); }

.stat-row { display: flex; gap: 14px; }
.stat-card {
  flex: 1;
  background: rgba(255,255,255,0.82);
  backdrop-filter: blur(16px);
  border-radius: 12px;
  padding: 16px 18px;
  border: 1px solid rgba(244,145,154,0.18);
}
.stat-num   { font-size: 28px; font-weight: 700; color: var(--text); }
.stat-label { font-size: 12px; color: var(--text-muted); margin-top: 4px; }
.stat-review  .stat-num { color: #7C3AED; }
.stat-pending .stat-num { color: #F59E0B; }
.stat-done    .stat-num { color: #22C55E; }

.table-card { padding: 0; overflow: hidden; }
.empty-tip  { text-align: center; padding: 40px; color: var(--text-muted); font-size: 13px; }

.res-table { width: 100%; border-collapse: collapse; font-size: 13px; }
.res-table th {
  padding: 12px 14px; background: rgba(244,145,154,0.08);
  font-size: 12px; font-weight: 600; color: var(--text-sec);
  text-align: left; border-bottom: 1px solid rgba(244,145,154,0.18);
}
.res-table td {
  padding: 12px 14px; border-bottom: 1px solid rgba(244,145,154,0.1);
  vertical-align: middle; color: var(--text);
}
.res-table tr:last-child td { border-bottom: none; }
.res-table tr:hover td { background: rgba(244,145,154,0.04); }

.td-id     { color: var(--text-muted); font-size: 12px; }
.td-center { text-align: center; }
.td-time   { color: var(--text-muted); font-size: 12px; white-space: nowrap; }
.td-ops    { white-space: nowrap; }
.sub-text  { font-size: 11px; color: var(--text-muted); }
.done-text { color: var(--text-muted); }

.status-tag { padding: 3px 10px; border-radius: 99px; font-size: 11px; font-weight: 600; }
.tag-review  { background: #F5F3FF; color: #7C3AED; }
.tag-pending { background: #FFF7ED; color: #C2410C; }
.tag-done    { background: #F0FDF4; color: #15803D; }
.tag-cancel  { background: #F5F5F5; color: #737373; }

.btn-approve {
  background: #7C3AED;
  color: #fff;
  border: none;
}
.btn-approve:hover { background: #6D28D9; }

.btn-xs {
  height: 26px; padding: 0 12px; font-size: 12px; border-radius: 6px;
  display: inline-flex; align-items: center; gap: 4px; cursor: pointer;
}
</style>
