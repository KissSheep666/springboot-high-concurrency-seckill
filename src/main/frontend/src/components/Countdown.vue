<template>
  <span class="label" :class="statusClass">{{ text }}</span>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({ seconds: Number, status: Number })

const text = computed(() => {
  if (props.status === 0) return `距开始 ${props.seconds} 秒`
  if (props.status === 1) return '秒杀进行中'
  return '已结束'
})

const statusClass = computed(() => ({
  'label-warning': props.status === 0,
  'label-danger': props.status === 1,
  'label-default': props.status === 2
}))
</script>
