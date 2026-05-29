<template>
  <div>
    <!-- 页面头 -->
    <div class="page-header">
      <div>
        <h2 class="page-title">打卡管理</h2>
        <p class="page-sub">查看用户发布的打卡内容，对违规内容进行下架或删除</p>
      </div>
    </div>

    <!-- 筛选栏 -->
    <div class="card filter-bar">
      <select v-model="filters.auditStatus" @change="loadList(1)">
        <option value="">全部内容</option>
        <option value="1">✅ 已上线</option>
        <option value="2">🚫 已下架</option>
      </select>
      <input
        v-model="filters.keyword"
        placeholder="搜索标题关键词…"
        @keyup.enter="loadList(1)"
      />
      <button class="btn btn-primary btn-sm" @click="loadList(1)">搜索</button>
      <button class="btn btn-ghost btn-sm" @click="resetFilters">重置</button>
      <button class="btn btn-ghost btn-sm" @click="flushCache" title="下架操作后地图未刷新时点击">🗺️ 刷新地图</button>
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
                <th style="width:50px">封面</th>
                <th>标题 / 简介</th>
                <th>发布者</th>
                <th>城市</th>
                <th>类型</th>
                <th>状态</th>
                <th>发布时间</th>
                <th style="width:180px">操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="row in list" :key="row.id" class="data-row">
                <!-- 封面（点击查看详情） -->
                <td>
                  <img
                    v-if="row.coverImage"
                    :src="row.coverImage"
                    class="cover-thumb"
                    alt="封面"
                    @click="openDetail(row)"
                    style="cursor:pointer"
                  />
                  <div v-else class="cover-empty" @click="openDetail(row)" style="cursor:pointer">🗺️</div>
                </td>
                <!-- 标题（点击查看详情） -->
                <td>
                  <div class="cell-title clickable" @click="openDetail(row)">
                    {{ row.title || '（无标题）' }}
                  </div>
                  <div class="cell-meta">
                    ❤️ {{ row.likeCount }}  💬 {{ row.commentCount }}
                  </div>
                  <div v-if="row.rejectReason" class="reject-reason">
                    下架原因：{{ row.rejectReason }}
                  </div>
                </td>
                <td>
                  <div class="user-cell">
                    <img v-if="row.userAvatar" :src="row.userAvatar" class="user-avatar" />
                    <div v-else class="user-avatar user-placeholder">👤</div>
                    <span>{{ row.userNickname || '匿名' }}</span>
                  </div>
                </td>
                <td>{{ row.city || '—' }}</td>
                <td><span class="type-tag">{{ typeLabel(row.type) }}</span></td>
                <td>
                  <span :class="statusBadge(row.auditStatus)">
                    {{ statusText(row.auditStatus) }}
                  </span>
                </td>
                <td class="time-cell">{{ fmtTime(row.createTime) }}</td>
                <td>
                  <div class="action-btns">
                    <button
                      class="btn btn-ghost btn-sm"
                      @click="openDetail(row)"
                    >👁 查看</button>
                    <!-- 已上线：可下架 -->
                    <button
                      v-if="row.auditStatus === 1"
                      class="btn btn-danger btn-sm"
                      :disabled="row._loading"
                      @click="takeDown(row)"
                    >下架</button>
                    <!-- 已下架：可恢复 + 删除 -->
                    <template v-if="row.auditStatus === 2">
                      <button
                        class="btn btn-success btn-sm"
                        :disabled="row._loading"
                        @click="restore(row)"
                      >恢复</button>
                      <button
                        class="btn btn-danger btn-sm"
                        :disabled="row._loading"
                        @click="forceDelete(row)"
                      >删除</button>
                    </template>
                  </div>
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
        <span>📭</span>暂无数据
      </div>
    </div>

    <!-- ── 详情弹窗 ─────────────────────────────────────────────────────────── -->
    <div v-if="detailModal.show" class="modal-mask" @click.self="detailModal.show=false">
      <div class="detail-box">
        <!-- 头部 -->
        <div class="detail-header">
          <div class="detail-user">
            <img v-if="detailModal.data?.userAvatar" :src="detailModal.data.userAvatar" class="detail-avatar" />
            <div v-else class="detail-avatar detail-avatar-placeholder">👤</div>
            <div>
              <div class="detail-nickname">{{ detailModal.data?.userNickname || '匿名' }}</div>
              <div class="detail-time">{{ fmtTime(detailModal.data?.createTime) }}</div>
            </div>
          </div>
          <button class="close-btn" @click="detailModal.show=false">✕</button>
        </div>

        <!-- 加载中 -->
        <div v-if="detailModal.loading" class="detail-loading">
          <div class="spinner"></div>加载中…
        </div>

        <template v-else-if="detailModal.data">
          <!-- 封面图 -->
          <div v-if="detailModal.data.coverImage" class="detail-cover-wrap">
            <img :src="detailModal.data.coverImage" class="detail-cover" alt="封面" />
          </div>

          <!-- 标题 + 元信息 -->
          <div class="detail-body">
            <h3 class="detail-title">{{ detailModal.data.title || '（无标题）' }}</h3>
            <div class="detail-tags">
              <span class="type-tag">{{ typeLabel(detailModal.data.type) }}</span>
              <span v-if="detailModal.data.score" class="score-tag">⭐ {{ detailModal.data.score }}/5</span>
              <span :class="statusBadge(detailModal.data.auditStatus)">
                {{ statusText(detailModal.data.auditStatus) }}
              </span>
            </div>

            <!-- 位置 -->
            <div v-if="detailModal.data.locationName || detailModal.data.address" class="detail-location">
              📍 {{ detailModal.data.locationName || '' }}
              <span v-if="detailModal.data.address" class="addr-text">{{ detailModal.data.address }}</span>
            </div>

            <!-- 正文 -->
            <div class="detail-content" v-if="detailModal.data.content">
              {{ detailModal.data.content }}
            </div>
            <div v-else class="detail-no-content">（该打卡没有文字内容）</div>

            <!-- 互动数据 -->
            <div class="detail-stats">
              ❤️ {{ detailModal.data.likeCount }} 点赞 &nbsp;
              💬 {{ detailModal.data.commentCount }} 评论 &nbsp;
              👁 {{ detailModal.data.viewCount }} 浏览
            </div>

            <!-- 下架原因 -->
            <div v-if="detailModal.data.rejectReason" class="reject-reason" style="margin-top:10px">
              下架原因：{{ detailModal.data.rejectReason }}
            </div>
          </div>
        </template>

        <!-- 操作按钮 -->
        <div class="detail-footer" v-if="detailModal.data">
          <button class="btn btn-ghost" @click="detailModal.show=false">关闭</button>
          <template v-if="detailModal.data.auditStatus === 1">
            <button
              class="btn btn-danger"
              :disabled="detailModal.actLoading"
              @click="takeDownFromDetail"
            >🚫 违规下架</button>
          </template>
          <template v-if="detailModal.data.auditStatus === 2">
            <button
              class="btn btn-success"
              :disabled="detailModal.actLoading"
              @click="restoreFromDetail"
            >✅ 恢复上线</button>
            <button
              class="btn btn-danger"
              :disabled="detailModal.actLoading"
              @click="deleteFromDetail"
            >🗑 永久删除</button>
          </template>
        </div>
      </div>
    </div>

    <!-- 下架原因弹窗 -->
    <div v-if="rejectModal.show" class="modal-mask" @click.self="rejectModal.show=false">
      <div class="modal-box">
        <h3 class="modal-title">填写下架原因</h3>
        <textarea
          v-model="rejectModal.reason"
          placeholder="请输入违规原因（可选）"
          class="reject-textarea"
          rows="3"
        ></textarea>
        <div class="modal-btns">
          <button class="btn btn-ghost" @click="rejectModal.show=false">取消</button>
          <button class="btn btn-danger" @click="doTakeDown">确认下架</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { checkinApi } from '../api/index.js'

const list    = ref([])
const loading = ref(false)
const page    = ref(1)
const hasMore = ref(false)
const totalHint = ref('—')
const pageSize  = 20

const filters = reactive({ auditStatus: '', keyword: '' })

// 下架原因弹窗
const rejectModal = reactive({ show: false, row: null, fromDetail: false, reason: '' })

// 详情弹窗
const detailModal = reactive({ show: false, loading: false, actLoading: false, data: null })

onMounted(() => loadList(1))

// ── 列表 ──────────────────────────────────────────────────────────────────────
async function loadList(p = 1) {
  loading.value = true
  page.value    = p
  try {
    const params = {
      page: p,
      pageSize,
      auditStatus: filters.auditStatus !== '' ? filters.auditStatus : undefined,
      keyword:     filters.keyword || undefined,
    }
    const res = await checkinApi.list(params)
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
  filters.auditStatus = ''
  filters.keyword = ''
  loadList(1)
}

// ── 详情弹窗 ──────────────────────────────────────────────────────────────────
async function openDetail(row) {
  detailModal.show    = true
  detailModal.loading = true
  detailModal.actLoading = false
  detailModal.data    = { ...row }   // 先放列表行数据（即时显示头部）
  try {
    const res = await checkinApi.detail(row.id)
    detailModal.data = res.data
  } catch (e) {
    window.$toast('详情加载失败: ' + e, 'error')
  } finally {
    detailModal.loading = false
  }
}

// 详情弹窗内的操作
function takeDownFromDetail() {
  rejectModal.row        = detailModal.data
  rejectModal.fromDetail = true
  rejectModal.reason     = ''
  rejectModal.show       = true
}

async function restoreFromDetail() {
  detailModal.actLoading = true
  try {
    await checkinApi.approve(detailModal.data.id)
    window.$toast('已恢复上线', 'success')
    detailModal.show = false
    loadList(page.value)
  } catch (e) {
    window.$toast('操作失败: ' + e, 'error')
  } finally {
    detailModal.actLoading = false
  }
}

async function deleteFromDetail() {
  if (!confirm(`确定永久删除"${detailModal.data.title}"？此操作不可恢复！`)) return
  detailModal.actLoading = true
  try {
    await checkinApi.forceDelete(detailModal.data.id)
    window.$toast('已删除', 'success')
    detailModal.show = false
    loadList(page.value)
  } catch (e) {
    window.$toast('删除失败: ' + e, 'error')
  } finally {
    detailModal.actLoading = false
  }
}

// ── 下架 ──────────────────────────────────────────────────────────────────────
function openReject(row) {
  rejectModal.row        = row
  rejectModal.fromDetail = false
  rejectModal.reason     = ''
  rejectModal.show       = true
}

function takeDown(row) {
  openReject(row)
}

async function doTakeDown() {
  const row = rejectModal.row
  rejectModal.show = false
  if (rejectModal.fromDetail) {
    detailModal.actLoading = true
  } else {
    row._loading = true
  }
  try {
    await checkinApi.reject(row.id, rejectModal.reason || undefined)
    window.$toast('已下架', 'info')
    if (rejectModal.fromDetail) detailModal.show = false
    loadList(page.value)
  } catch (e) {
    window.$toast('操作失败: ' + e, 'error')
  } finally {
    if (rejectModal.fromDetail) detailModal.actLoading = false
    else row._loading = false
  }
}

// ── 恢复上线（列表行） ─────────────────────────────────────────────────────────
async function restore(row) {
  row._loading = true
  try {
    await checkinApi.approve(row.id)
    window.$toast('已恢复上线', 'success')
    loadList(page.value)
  } catch (e) {
    window.$toast('操作失败: ' + e, 'error')
  } finally {
    row._loading = false
  }
}

// ── 删除（列表行） ─────────────────────────────────────────────────────────────
async function forceDelete(row) {
  if (!confirm(`确定永久删除"${row.title}"？此操作不可恢复！`)) return
  row._loading = true
  try {
    await checkinApi.forceDelete(row.id)
    window.$toast('已删除', 'success')
    loadList(page.value)
  } catch (e) {
    window.$toast('删除失败: ' + e, 'error')
  } finally {
    row._loading = false
  }
}

// ── 刷新地图缓存 ──────────────────────────────────────────────────────────────
async function flushCache() {
  try {
    await checkinApi.flushMapCache()
    window.$toast('地图缓存已清除，小程序刷新后生效', 'success')
  } catch (e) {
    window.$toast('清除失败: ' + e, 'error')
  }
}

// ── 工具函数 ──────────────────────────────────────────────────────────────────
function statusText(s)  { return { 0:'待审核', 1:'已上线', 2:'已下架' }[s] ?? '未知' }
function statusBadge(s) { return { 0:'badge badge-pending', 1:'badge badge-approved', 2:'badge badge-rejected' }[s] ?? 'badge' }
function typeLabel(t) {
  return { SCENIC:'景点', FOOD:'美食', HOTEL:'住宿', ACTIVITY:'活动', OTHER:'其他' }[t] || t || '—'
}
function fmtTime(t) {
  if (!t) return '—'
  return new Date(t).toLocaleString('zh-CN', { month:'2-digit', day:'2-digit', hour:'2-digit', minute:'2-digit' })
}
</script>

<style scoped>
.page-header { display:flex; align-items:flex-start; justify-content:space-between; margin-bottom:20px; }
.page-title  { font-size:20px; font-weight:700; color:var(--text); }
.page-sub    { font-size:13px; color:var(--text-sec); margin-top:4px; }

.filter-tips { font-size:12.5px; color:var(--text-muted); margin-left:auto; }

.cover-thumb    { width:44px; height:44px; border-radius:8px; object-fit:cover; transition: transform .15s; }
.cover-thumb:hover { transform: scale(1.08); }
.cover-empty    { width:44px; height:44px; border-radius:8px; background:var(--pink-pale); display:flex; align-items:center; justify-content:center; font-size:20px; }
.cell-title     { font-weight:500; color:var(--text); max-width:200px; white-space:nowrap; overflow:hidden; text-overflow:ellipsis; }
.cell-title.clickable { cursor:pointer; }
.cell-title.clickable:hover { color:var(--pink); text-decoration:underline; }
.cell-meta      { font-size:12px; color:var(--text-muted); margin-top:2px; }
.reject-reason  { font-size:11.5px; color:#e85d7a; background:#fff0f3; padding:2px 7px; border-radius:4px; margin-top:4px; display:inline-block; }
.user-cell      { display:flex; align-items:center; gap:7px; }
.user-avatar    { width:28px; height:28px; border-radius:50%; object-fit:cover; }
.user-placeholder { background:var(--pink-pale); display:flex; align-items:center; justify-content:center; font-size:14px; flex-shrink:0; }
.type-tag       { background:var(--pink-pale); color:var(--pink-deep); font-size:12px; padding:2px 10px; border-radius:10px; }
.score-tag      { background:#fffbe6; color:#d48806; font-size:12px; padding:2px 10px; border-radius:10px; }
.time-cell      { font-size:12.5px; color:var(--text-sec); white-space:nowrap; }
.action-btns    { display:flex; gap:6px; flex-wrap:wrap; }

/* ── 详情弹窗 ─────────────────────────────────────────────────────────────── */
.modal-mask {
  position:fixed; inset:0; background:rgba(0,0,0,0.45);
  display:flex; align-items:center; justify-content:center; z-index:1000;
}
.detail-box {
  background:var(--white); border-radius:20px;
  width:520px; max-width:94vw; max-height:88vh;
  overflow-y:auto; box-shadow:0 12px 48px rgba(0,0,0,0.2);
  display:flex; flex-direction:column;
}
.detail-header {
  display:flex; align-items:center; justify-content:space-between;
  padding:18px 20px 14px; border-bottom:1px solid var(--pink-border);
  position:sticky; top:0; background:var(--white); z-index:1;
}
.detail-user    { display:flex; align-items:center; gap:10px; }
.detail-avatar  { width:36px; height:36px; border-radius:50%; object-fit:cover; }
.detail-avatar-placeholder { background:var(--pink-pale); display:flex; align-items:center; justify-content:center; font-size:18px; }
.detail-nickname { font-weight:600; font-size:14px; color:var(--text); }
.detail-time    { font-size:12px; color:var(--text-muted); margin-top:2px; }
.close-btn      { background:none; border:none; font-size:18px; color:var(--text-sec); cursor:pointer; padding:4px; line-height:1; }
.close-btn:hover { color:var(--pink); }

.detail-loading { display:flex; align-items:center; justify-content:center; gap:10px; padding:40px; color:var(--text-muted); }

.detail-cover-wrap { width:100%; max-height:280px; overflow:hidden; }
.detail-cover   { width:100%; max-height:280px; object-fit:cover; display:block; }

.detail-body    { padding:18px 20px; flex:1; }
.detail-title   { font-size:18px; font-weight:700; color:var(--text); margin-bottom:10px; }
.detail-tags    { display:flex; gap:8px; flex-wrap:wrap; margin-bottom:12px; }
.detail-location { font-size:13px; color:var(--text-sec); margin-bottom:12px; }
.addr-text      { color:var(--text-muted); margin-left:4px; }

.detail-content {
  font-size:14px; color:var(--text); line-height:1.8;
  background:rgba(244,145,154,0.05); border-radius:10px;
  padding:14px 16px; white-space:pre-wrap; word-break:break-word;
  border-left:3px solid var(--pink-border);
}
.detail-no-content { font-size:13px; color:var(--text-muted); font-style:italic; padding:8px 0; }
.detail-stats   { font-size:12.5px; color:var(--text-muted); margin-top:14px; }

.detail-footer {
  display:flex; gap:10px; justify-content:flex-end;
  padding:14px 20px 18px; border-top:1px solid var(--pink-border);
  position:sticky; bottom:0; background:var(--white);
}

/* ── 下架原因弹窗 ──────────────────────────────────────────────────────────── */
.modal-box {
  background:var(--white); border-radius:16px; padding:28px;
  width:380px; box-shadow:0 8px 40px rgba(0,0,0,0.16);
}
.modal-title { font-size:16px; font-weight:700; margin-bottom:14px; }
.reject-textarea {
  width:100%; padding:10px 12px;
  border:1.5px solid var(--pink-border); border-radius:10px;
  font-size:13.5px; resize:vertical; outline:none; font-family:inherit;
}
.reject-textarea:focus { border-color:var(--pink); }
.modal-btns { display:flex; gap:10px; justify-content:flex-end; margin-top:16px; }
</style>
