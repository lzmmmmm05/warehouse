<template>
  <div class="wms-page">
    <div class="wms-card">
      <h2>{{ title }}</h2>
      <p class="wms-muted">负责人：{{ owner }}</p>
      <div class="wms-placeholder">
        <p>页面骨架已就位（路由 /{{ path }}、权限码 `{{ perm }}`、API 文件 `src/api/{{ apiFile }}.js`）。</p>
        <p>对接方式见 <code>docs/组员接入指南.md</code>；后端接口写好后把这个占位组件替换成正式列表页即可。</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()
const title = computed(() => route.meta.title || '待实现')
const owner = computed(() => route.meta.owner || '未分配')
const perm = computed(() => route.meta.perm || '-')
const path = computed(() => route.path.replace(/^\//, ''))
const apiFile = computed(() => route.path.replace(/^\//, ''))
</script>