<script setup lang="ts">
import { computed } from 'vue'
import { SEVERITY_OPTIONS, SEVERITY_TAG, labelOf } from '@/types/diagnosis'

const props = defineProps<{ severity?: string }>()

const label = computed(() => labelOf(SEVERITY_OPTIONS, props.severity))
const type = computed(() => (props.severity ? SEVERITY_TAG[props.severity] || 'info' : 'info'))
</script>

<template>
  <el-tag v-if="severity" :type="type" effect="dark">{{ label }}</el-tag>
  <span v-else>-</span>
</template>
