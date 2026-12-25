<!-- 归属：徐培博（公共基础模块） -->
<template>
  <div v-if="modelValue" class="wms-mask" @click.self="close">
    <div class="wms-dialog" :style="{ width: width }">
      <header class="wms-dialog-head">
        <h3>{{ title }}</h3>
        <button class="wms-dialog-close" @click="close">×</button>
      </header>
      <div class="wms-dialog-body">
        <slot />
      </div>
      <footer class="wms-dialog-foot">
        <slot name="footer">
          <button class="wms-btn wms-btn-plain" @click="close">取消</button>
          <button class="wms-btn wms-btn-primary" :disabled="loading" @click="$emit('confirm')">
            {{ loading ? '提交中…' : '确定' }}
          </button>
        </slot>
      </footer>
    </div>
  </div>
</template>

<script setup>
const props = defineProps({
  modelValue: { type: Boolean, default: false },
  title: { type: String, default: '' },
  width: { type: String, default: '520px' },
  loading: { type: Boolean, default: false }
})
const emit = defineEmits(['update:modelValue', 'confirm'])

function close() {
  emit('update:modelValue', false)
}
</script>