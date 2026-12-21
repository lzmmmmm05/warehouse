<template>
  <div class="wms-pager" v-if="total > 0">
    <span class="wms-pager-info">共 {{ total }} 条 / 第 {{ pageNum }} 页</span>
    <button class="wms-btn wms-btn-plain" :disabled="pageNum <= 1" @click="go(pageNum - 1)">上一页</button>
    <button class="wms-btn wms-btn-plain" :disabled="pageNum >= pages" @click="go(pageNum + 1)">下一页</button>
    <select class="wms-select" :value="pageSize" @change="changeSize($event.target.value)">
      <option v-for="s in sizes" :key="s" :value="s">{{ s }} 条/页</option>
    </select>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  total: { type: Number, default: 0 },
  pageNum: { type: Number, default: 1 },
  pageSize: { type: Number, default: 10 }
})
const emit = defineEmits(['change'])
const sizes = [10, 20, 50]

const pages = computed(() => Math.max(Math.ceil(props.total / props.pageSize), 1))

function go(num) {
  emit('change', { pageNum: num, pageSize: props.pageSize })
}

function changeSize(size) {
  emit('change', { pageNum: 1, pageSize: Number(size) })
}
</script>