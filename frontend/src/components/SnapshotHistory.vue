<template>
  <el-card>
    <template #header>
      <div class="card-header">
        <span>📸 生成历史快照</span>
        <el-button size="small" @click="loadSnapshots">
          <el-icon><Refresh /></el-icon>
          刷新
        </el-button>
      </div>
    </template>

    <div v-if="loading" style="text-align: center; padding: 20px;">
      <el-icon class="is-loading"><Loading /></el-icon>
      <p>加载中...</p>
    </div>

    <el-empty v-else-if="snapshots.length === 0" description="暂无历史记录" />

    <el-table v-else :data="snapshots" stripe style="width: 100%">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="tableName" label="表名" width="150" />
      <el-table-column prop="generationType" label="生成类型" width="120">
        <template #default="{ row }">
          <el-tag v-if="row.generationType === 'one-click'" type="primary">一键生成</el-tag>
          <el-tag v-else-if="row.generationType === 'sql-only'" type="info">仅SQL</el-tag>
          <el-tag v-else-if="row.generationType === 'doc-only'" type="success">仅文档</el-tag>
          <el-tag v-else>{{ row.generationType }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag v-if="row.status === 'success'" type="success">成功</el-tag>
          <el-tag v-else type="danger">失败</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="generatedAt" label="生成时间" width="180">
        <template #default="{ row }">
          {{ formatDate(row.generatedAt) }}
        </template>
      </el-table-column>
      <el-table-column prop="remark" label="备注" show-overflow-tooltip />
      <el-table-column label="操作" width="180" fixed="right">
        <template #default="{ row }">
          <el-button size="small" type="primary" @click="handleRestore(row)">
            恢复
          </el-button>
          <el-button size="small" type="danger" @click="handleDelete(row)">
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <div v-if="snapshots.length > 0" style="margin-top: 20px; text-align: center;">
      <el-pagination
        v-model:current-page="currentPage"
        :page-size="pageSize"
        :total="snapshots.length"
        layout="prev, pager, next"
        @current-change="handlePageChange"
      />
    </div>
  </el-card>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh, Loading } from '@element-plus/icons-vue'
import { getRecentSnapshots, restoreFromSnapshot, deleteSnapshot } from '../api/crud'
import type { MetadataSnapshot } from '../api/crud'
import type { TableMetadata } from '../types/metadata'

const props = defineProps<{
  limit?: number
}>()

const emit = defineEmits<{
  restore: [metadata: TableMetadata]
}>()

const snapshots = ref<MetadataSnapshot[]>([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)

// 加载快照列表
const loadSnapshots = async () => {
  loading.value = true
  try {
    const limit = props.limit || 50
    const data = await getRecentSnapshots(limit)
    snapshots.value = data
  } catch (error: any) {
    ElMessage.error('加载快照失败: ' + (error.message || '未知错误'))
  } finally {
    loading.value = false
  }
}

// 格式化日期
const formatDate = (dateStr: string) => {
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit'
  })
}

// 恢复快照
const handleRestore = async (snapshot: MetadataSnapshot) => {
  try {
    await ElMessageBox.confirm(
      `确定要恢复表 "${snapshot.tableName}" 的快照吗？`,
      '确认恢复',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    const metadata = await restoreFromSnapshot(snapshot.id)
    emit('restore', metadata)
    ElMessage.success('快照恢复成功！')
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error('恢复快照失败: ' + (error.message || '未知错误'))
    }
  }
}

// 删除快照
const handleDelete = async (snapshot: MetadataSnapshot) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除这个快照吗？此操作不可恢复。`,
      '确认删除',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    await deleteSnapshot(snapshot.id)
    ElMessage.success('快照已删除')
    loadSnapshots()
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error('删除快照失败: ' + (error.message || '未知错误'))
    }
  }
}

// 分页处理
const handlePageChange = (page: number) => {
  currentPage.value = page
}

// 组件挂载时加载数据
onMounted(() => {
  loadSnapshots()
})

// 暴露刷新方法给父组件
defineExpose({
  loadSnapshots
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 600;
}

.is-loading {
  font-size: 24px;
  animation: rotating 2s linear infinite;
}

@keyframes rotating {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}
</style>
