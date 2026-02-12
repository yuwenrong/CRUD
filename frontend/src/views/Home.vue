<template>
  <div class="home">
    <el-row :gutter="20">
      <el-col :span="8">
        <el-card class="feature-card" shadow="hover">
          <template #header>
            <div class="card-icon">
              <el-icon :size="40" color="#409EFF"><Plus /></el-icon>
            </div>
          </template>
          <h3>创建新表</h3>
          <p>通过向导式流程创建新的数据库表和 CRUD 代码</p>
          <el-button type="primary" @click="goToCreate" style="width: 100%">
            开始创建
          </el-button>
        </el-card>
      </el-col>

      <el-col :span="8">
        <el-card class="feature-card" shadow="hover">
          <template #header>
            <div class="card-icon">
              <el-icon :size="40" color="#67C23A"><Clock /></el-icon>
            </div>
          </template>
          <h3>生成历史</h3>
          <p>查看所有历史生成记录，恢复之前的配置</p>
          <el-button type="success" @click="goToHistory" style="width: 100%">
            查看历史
          </el-button>
        </el-card>
      </el-col>

      <el-col :span="8">
        <el-card class="feature-card" shadow="hover">
          <template #header>
            <div class="card-icon">
              <el-icon :size="40" color="#E6A23C"><Document /></el-icon>
            </div>
          </template>
          <h3>快速示例</h3>
          <p>使用预设的示例快速体验代码生成功能</p>
          <el-button type="warning" @click="loadExampleAndCreate" style="width: 100%">
            加载示例
          </el-button>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 30px">
      <el-col :span="24">
        <el-card>
          <template #header>
            <span>📊 最近生成</span>
          </template>
          <SnapshotHistory ref="snapshotHistoryRef" @restore="handleRestore" :limit="5" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { Plus, Clock, Document } from '@element-plus/icons-vue'
import SnapshotHistory from '../components/SnapshotHistory.vue'
import type { TableMetadata } from '../types/metadata'

const router = useRouter()
const snapshotHistoryRef = ref()

const goToCreate = () => {
  router.push('/create')
}

const goToHistory = () => {
  router.push('/history')
}

const loadExampleAndCreate = () => {
  router.push({ name: 'CreateMetadata', query: { loadExample: 'true' } })
}

const handleRestore = (metadata: TableMetadata) => {
  router.push({ 
    name: 'CreateMetadata', 
    state: { metadata } 
  })
}
</script>

<style scoped>
.home {
  padding: 20px;
}

.feature-card {
  text-align: center;
  min-height: 280px;
}

.card-icon {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 80px;
}

.feature-card h3 {
  margin: 15px 0;
  font-size: 20px;
  color: #303133;
}

.feature-card p {
  color: #909399;
  margin-bottom: 20px;
  min-height: 40px;
}

.el-row {
  margin-bottom: 20px;
}
</style>
