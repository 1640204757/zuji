<template>
  <div>
    <!-- 页面头 -->
    <div class="page-header">
      <div>
        <h2 class="page-title">评论管理</h2>
        <p class="page-sub">查看并删除用户评论，支持批量操作</p>
      </div>
      <button
        v-if="selected.size > 0"
        class="btn btn-danger btn-sm"
        @click="batchDelete"
      >
        🗑 批量删除（{{ selected.size }}）
      </button>
    </div>

    <!-- 筛选栏 -->
    <div class="card filter-bar">
      <input
        v-model="filters.checkinId"
        placeholder="打卡 ID…"
        style="width:120px"
        @keyup.enter="loadList(1)"
      />
      <input
        v-model="filters.keyword"
        placeholder="搜索评论内容关键词…"
        @keyup.enter="loadList(1)"
      />
      <button class="btn btn-primary btn-sm" @click="loadList(1)">搜索</button>
      <button class="btn btn-ghost btn-sm" @click="resetFilters">重置</button>
      <span class="filter-tips">共 {{ totalHint }} 条</span>
    </div>

    <!-- 列表 -->
    <div class="card" style="margin-top:16px">
      <div v-if="loading" class="loading">
        <div class="spinner"></div>加载中…
      </div>

      <template v-else-if="list.length">
        <div class="table-wrap">
          <table>
            <thead>
              <tr>
                <th style="width:36px">
                  <input
                    type="checkbox"
                    :checked="allChecked"
                    :indeterminate="someChecked"
                    @change="toggleAll"
                  />
                </th>
                <th>评论内容</th>
                <th>发布者</th>
                <th>所属打卡</th>
                <th>发布时间</th>
                <th style="width:80px">操作</th>
              </tr>
            </thead>
            <tbody>
              <tr
                v-for="row in list"
                :key="row.id"
                :class="{ 'row-selected': selected.has(row.id) }"
              >
                <td>
                  <input
                    type="checkbox"
                    :checked="selected.has(row.id)"
                    @change="toggleOne(row.id)"
                  />
                </td>
                <td>
                  <div class="comment-content">{{ row.content }}</div>
                </td>
                <td>
                  <div class="user-cell">
                    <img
                      v-if="row.userAvatar"
                      :src="row.userAvatar"
                      class="user-avatar"
                    />
                    <div v-else class="user-avatar user-placeholder">👤</div>
                    <span>{{ row.userNickname || '匿名' }}</span>
                  </div>
                </td>
                <td>
                  <div class="checkin-link" @click="filterByCheckin(row.checkinId)">
                    <span class="checkin-id">#{{ row.checkinId }}</span>
                    <span class="checkin-title">{{ row.checkinTitle || '（无标题）' }}</span>
                  </div>
                </td>
                <td class="time-cell">{{ fmtTime(row.createTime) }}</td>
                <td>
                  <button
                    class="btn btn-danger btn-sm"
                    :disabled="row._loading"
                    @click="deleteOne(row)"
                  >删除</button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>

        <!-- 分页 -->
        <div class="pagination">
          <button :disabled="page <= 1" @click="loadList(page - 1)">‹</button>
          <button class="active">{{ page }}</button>
          <button :disabled="!hasMore" @click="loadList(page + 1)">›</button>
        </div>
      </template>

      <div v-else class="empty">
        <span>💬</span>暂无评论数据
      </div>
    </div>

    <!-- 批量删除确认弹窗 -->
    <div v-if="batchModal.show" class="modal-mask" @click.self="batchModal.show=false">
      <div class="modal-box">
        <h3 class="modal-title">确认批量删除</h3>
        <p class="modal-desc">
          即将删除 <strong>{{ selected.size }}</strong> 条评论，此操作不可恢复，是否继续？
        </p>
        <div class="modal-btns">
          <button class="btn btn-ghost" @click="batchModal.show=false">取消</button>
          <button class="btn btn-danger" :disabled="batchModal.loading" @click="doBatchDelete">
            <span v-if="batchModal.loading" class="btn-spinner"></span>
            确认删除
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { commentApi } from '../api/index.js'

const list    = ref([])
const loading = ref(false)
const page    = ref(1)
const hasMore = ref(false)
const totalHint = ref('—')
const pageSize  = 20

const filters = reactive({ checkinId: '', keyword: '' })
const selected = reactive(new Set())

const batchModal = reactive({ show: false, loading: false })

onMounted(() => loadList(1))

// ── 选择逻辑 ──────────────────────────────────────────────────────────────────
const allChecked = computed(() =>
  list.value.length > 0 && list.value.every(r => selected.has(r.id))
)
const someChecked = computed(() =>
  list.value.some(r => selected.has(r.id)) && !allChecked.value
)

function toggleAll(e) {
  if (e.target.checked) {
    list.value.forEach(r => selected.add(r.id))
  } else {
    list.value.forEach(r => selected.delete(r.id))
  }
}
function toggleOne(id) {
  if (selected.has(id)) selected.delete(id)
  else selected.add(id)
}

// ── 数据加载 ──────────────────────────────────────────────────────────────────
async function loadList(p = 1) {
  loading.value = true
  page.value    = p
  selected.clear()
  try {
    const params = {
      page: p,
      pageSize,
      checkinId: filters.checkinId || undefined,
      keyword:   filters.keyword   || undefined,
    }
    const res = await commentApi.list(params)
    list.value  = (res.data?.records || []).map(r => ({ ...r, _loading: false }))
    hasMore.value = list.value.length === pageSize
    totalHint.value = hasMore.value
      ? `第 ${p} 页`
      : `第 ${p} 页（共 ${(p - 1) * pageSize + list.value.length} 条）`
  } catch (e) {
    window.$toast('加载失败: ' + e, 'error')
  } finally {
    loading.value = false
  }
}

function resetFilters() {
  filters.checkinId = ''
  filters.keyword   = ''
  loadList(1)
}

function filterByCheckin(checkinId) {
  filters.checkinId = String(checkinId)
  filters.keyword   = ''
  loadList(1)
}

// ── 删除操作 ──────────────────────────────────────────────────────────────────
async function deleteOne(row) {
  if (!confirm(`确定删除这条评论吗？`)) return
  row._loading = true
  try {
    await commentApi.delete(row.id)
    window.$toast('评论已删除', 'success')
    loadList(page.value)
  } catch (e) {
    window.$toast('删除失败: ' + e, 'error')
  } finally {
    row._loading = false
  }
}

function batchDelete() {
  if (selected.size === 0) return
  batchModal.show    = true
  batchModal.loading = false
}

async function doBatchDelete() {
  batchModal.loading = true
  try {
    await commentApi.batchDelete([...selected])
    window.$toast(`已删除 ${selected.size} 条评论`, 'success')
    batchModal.show = false
    loadList(page.value)
  } catch (e) {
    window.$toast('批量删除失败: ' + e, 'error')
  } finally {
    batchModal.loading = false
  }
}

// ── 工具函数 ──────────────────────────────────────────────────────────────────
function fmtTime(t) {
  if (!t) return '—'
  return new Date(t).toLocaleString('zh-CN', {
    month: '2-digit', day: '2-digit',
    hour: '2-digit', minute: '2-digit',
  })
}
</script>

<style scoped>
.page-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  margin-bottom: 20px;
}
.page-title { font-size: 20px; font-weight: 700; color: var(--text); }
.page-sub   { font-size: 13px; color: var(--text-sec); margin-top: 4px; }

.filter-tips { font-size: 12.5px; color: var(--text-muted); margin-left: auto; }

/* 表格行选中高亮 */
.row-selected { background: var(--pink-pale); }

/* 评论内容 */
.comment-content {
  max-width: 320px;
  white-space: pre-wrap;
  word-break: break-word;
  font-size: 13.5px;
  color: var(--text);
  line-height: 1.6;
}

/* 用户单元格 */
.user-cell      { display: flex; align-items: center; gap: 7px; }
.user-avatar    { width: 28px; height: 28px; border-radius: 50%; object-fit: cover; flex-shrink: 0; }
.user-placeholder {
  background: var(--pink-pale);
  display: flex; align-items: center; justify-content: center;
  font-size: 14px;
}

/* 打卡关联 */
.checkin-link {
  cursor: pointer;
  display: flex;
  flex-direction: column;
  gap: 2px;
}
.checkin-link:hover .checkin-title { color: var(--pink); text-decoration: underline; }
.checkin-id    { font-size: 11px; color: var(--text-muted); }
.checkin-title {
  font-size: 13px;
  color: var(--text-sec);
  max-width: 180px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.time-cell { font-size: 12.5px; color: var(--text-sec); white-space: nowrap; }

/* 弹窗 */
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
  width: 360px;
  box-shadow: 0 8px 40px rgba(0, 0, 0, 0.16);
}
.modal-title { font-size: 16px; font-weight: 700; margin-bottom: 10px; }
.modal-desc  { font-size: 13.5px; color: var(--text-sec); line-height: 1.6; margin-bottom: 4px; }
.modal-btns  { display: flex; gap: 10px; justify-content: flex-end; margin-top: 20px; }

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
