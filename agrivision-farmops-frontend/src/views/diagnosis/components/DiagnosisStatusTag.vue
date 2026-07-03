<script setup lang="ts">
import { computed } from 'vue'
import { DIAGNOSIS_STATUS_OPTIONS, DIAGNOSIS_STATUS_TAG, labelOf } from '@/types/diagnosis'

const props = defineProps<{ status?: string }>()

const label = computed(() => labelOf(DIAGNOSIS_STATUS_OPTIONS, props.status))
const type = computed(() => (props.status ? DIAGNOSIS_STATUS_TAG[props.status] || 'info' : 'info'))
</script>

<template>
  <el-tag :type="type" effect="light">{{ label }}</el-tag>
</template>
