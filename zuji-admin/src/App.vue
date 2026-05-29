<template>
  <RouterView />
  <!-- 全局 Toast -->
  <div class="toast-container">
    <div
      v-for="t in toasts"
      :key="t.id"
      :class="`toast toast-${t.type}`"
    >{{ t.msg }}</div>
  </div>
</template>

<script setup>
import { reactive } from 'vue'
import { RouterView } from 'vue-router'

// ── 全局 toast（通过 window.toast 调用）──────────────────────────────────
const toasts = reactive([])
let tid = 0
window.$toast = (msg, type = 'info', duration = 2500) => {
  const id = ++tid
  toasts.push({ id, msg, type })
  setTimeout(() => {
    const i = toasts.findIndex(t => t.id === id)
    if (i !== -1) toasts.splice(i, 1)
  }, duration)
}
</script>
