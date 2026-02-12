<template>
  <div class="history-page">
    <el-page-header @back="goBack" title="返回">
      <template #content>
        <span class="page-title">生成历史</span>
      </template>
    </el-page-header>

    <div style="margin-top: 20px">
      <SnapshotHistory ref="snapshotHistoryRef" @restore="handleRestore" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import SnapshotHistory from '../components/SnapshotHistory.vue'
import type { TableMetadata } from '../types/metadata'
import { ElMessage } from 'element-plus'

const router = useRouter()
const snapshotHistoryRef = ref()

const goBack = () => {
  router.push('/home')
}

const handleRestore = (metadata: TableMetadata) => {
  ElMessage.success('快照已恢复，跳转到创建页面')
  router.push({ 
    name: 'CreateMetadata', 
    state: { metadata } 
  })
}
</script>

<style scoped>
.history-page {
  padding: 20px;
}

.page-title {
  font-size: 20px;
  font-weight: 600;
}
</style>
