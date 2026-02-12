<template>
  <div class="create-metadata">
    <el-page-header @back="goBack" title="返回">
      <template #content>
        <span class="page-title">创建元数据</span>
      </template>
    </el-page-header>

    <div class="steps-container">
      <el-steps :active="currentStep" finish-status="success" align-center>
        <el-step title="基本信息" description="配置表名和注释" />
        <el-step title="字段配置" description="添加和配置字段" />
        <el-step title="CRUD 配置" description="选择生成的操作" />
        <el-step title="框架配置" description="配置输出选项" />
        <el-step title="预览生成" description="确认并生成" />
      </el-steps>
    </div>

    <el-card class="form-card">
      <!-- 步骤 1: 基本信息 -->
      <div v-show="currentStep === 0">
        <h3>基本信息</h3>
        <el-form :model="formData" label-width="120px">
          <el-form-item label="表名" required>
            <el-input 
              v-model="formData.tableName" 
              placeholder="例如: user (小写字母+下划线)"
              clearable
            />
            <div class="form-tip">建议使用小写字母和下划线，例如：user_info</div>
          </el-form-item>

          <el-form-item label="表注释" required>
            <el-input 
              v-model="formData.tableComment" 
              placeholder="例如: 用户表"
              clearable
            />
            <div class="form-tip">简短描述这个表的用途</div>
          </el-form-item>
        </el-form>
      </div>

      <!-- 步骤 2: 字段配置 -->
      <div v-show="currentStep === 1">
        <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px">
          <h3>字段配置</h3>
          <el-button type="primary" @click="addField">
            <el-icon><Plus /></el-icon>
            添加字段
          </el-button>
        </div>

        <el-table :data="formData.fields" border style="width: 100%">
          <el-table-column label="字段名" width="150">
            <template #default="{ row }">
              <el-input v-model="row.fieldName" placeholder="field_name" size="small" />
            </template>
          </el-table-column>

          <el-table-column label="数据库类型" width="130">
            <template #default="{ row }">
              <el-select v-model="row.dbType" placeholder="类型" size="small">
                <el-option label="VARCHAR" value="VARCHAR" />
                <el-option label="INT" value="INT" />
                <el-option label="BIGINT" value="BIGINT" />
                <el-option label="DECIMAL" value="DECIMAL" />
                <el-option label="DATE" value="DATE" />
                <el-option label="DATETIME" value="DATETIME" />
                <el-option label="TEXT" value="TEXT" />
                <el-option label="BOOLEAN" value="BOOLEAN" />
              </el-select>
            </template>
          </el-table-column>

          <el-table-column label="Java类型" width="120">
            <template #default="{ row }">
              <el-input v-model="row.javaType" placeholder="String" size="small" />
            </template>
          </el-table-column>

          <el-table-column label="长度" width="80">
            <template #default="{ row }">
              <el-input-number v-model="row.length" :min="0" size="small" />
            </template>
          </el-table-column>

          <el-table-column label="主键" width="70" align="center">
            <template #default="{ row }">
              <el-checkbox v-model="row.isPrimaryKey" />
            </template>
          </el-table-column>

          <el-table-column label="可空" width="70" align="center">
            <template #default="{ row }">
              <el-checkbox v-model="row.isNullable" />
            </template>
          </el-table-column>

          <el-table-column label="注释" min-width="150">
            <template #default="{ row }">
              <el-input v-model="row.comment" placeholder="字段说明" size="small" />
            </template>
          </el-table-column>

          <el-table-column label="操作" width="80" fixed="right">
            <template #default="{ $index }">
              <el-button type="danger" size="small" @click="removeField($index)">
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>

        <el-alert 
          v-if="formData.fields.length === 0"
          title="请至少添加一个字段"
          type="warning"
          :closable="false"
          style="margin-top: 20px"
        />
      </div>

      <!-- 步骤 3: CRUD 配置 -->
      <div v-show="currentStep === 2">
        <h3>CRUD 操作配置</h3>
        <el-form :model="formData" label-width="120px">
          <el-form-item label="启用操作">
            <el-checkbox-group v-model="crudOperations">
              <el-checkbox label="create">创建 (Create)</el-checkbox>
              <el-checkbox label="read">查询 (Read)</el-checkbox>
              <el-checkbox label="update">更新 (Update)</el-checkbox>
              <el-checkbox label="delete">删除 (Delete)</el-checkbox>
            </el-checkbox-group>
          </el-form-item>

          <el-form-item label="查询选项" v-if="crudOperations.includes('read')">
            <el-checkbox-group v-model="readOperations">
              <el-checkbox label="single">单条查询</el-checkbox>
              <el-checkbox label="list">列表查询</el-checkbox>
              <el-checkbox label="page">分页查询</el-checkbox>
            </el-checkbox-group>
          </el-form-item>
        </el-form>
      </div>

      <!-- 步骤 4: 框架配置 -->
      <div v-show="currentStep === 3">
        <h3>框架配置</h3>
        <el-form :model="formData" label-width="120px">
          <el-form-item label="模板引擎">
            <el-select v-model="formData.frameworkConfig.templateEngine">
              <el-option label="Freemarker" value="freemarker" />
              <el-option label="Thymeleaf" value="thymeleaf" />
            </el-select>
          </el-form-item>

          <el-form-item label="基础包名">
            <el-input 
              v-model="formData.frameworkConfig.basePackage" 
              placeholder="com.example.demo"
            />
            <div class="form-tip">Java 包名，例如：com.example.demo</div>
          </el-form-item>

          <el-form-item label="输出目录">
            <el-input 
              v-model="formData.frameworkConfig.outputDirectory" 
              placeholder="./generated-code"
            />
            <div class="form-tip">生成代码的输出路径</div>
          </el-form-item>
        </el-form>
      </div>

      <!-- 步骤 5: 预览生成 -->
      <div v-show="currentStep === 4">
        <h3>预览配置</h3>
        
        <el-descriptions :column="1" border>
          <el-descriptions-item label="表名">{{ formData.tableName }}</el-descriptions-item>
          <el-descriptions-item label="表注释">{{ formData.tableComment }}</el-descriptions-item>
          <el-descriptions-item label="字段数量">{{ formData.fields.length }}</el-descriptions-item>
          <el-descriptions-item label="主键字段">
            {{ formData.fields.filter(f => f.isPrimaryKey).map(f => f.fieldName).join(', ') || '无' }}
          </el-descriptions-item>
          <el-descriptions-item label="CRUD 操作">
            {{ getCrudOperationsText() }}
          </el-descriptions-item>
          <el-descriptions-item label="输出目录">
            {{ formData.frameworkConfig.outputDirectory }}
          </el-descriptions-item>
        </el-descriptions>

        <div style="margin-top: 30px">
          <el-button 
            type="primary" 
            size="large" 
            :loading="generating"
            @click="handleGenerate"
            style="width: 100%"
          >
            <el-icon><Promotion /></el-icon>
            开始生成
          </el-button>
        </div>

        <!-- 生成结果 -->
        <div v-if="result" style="margin-top: 20px">
          <el-alert 
            :type="result.success ? 'success' : 'error'"
            :title="result.message"
            :description="result.errorMessage"
            show-icon
            :closable="false"
          />

          <el-descriptions :column="1" border v-if="result.success" style="margin-top: 20px">
            <el-descriptions-item label="测试 URL" v-if="result.testUrl">
              <el-link :href="result.testUrl" target="_blank" type="primary">
                {{ result.testUrl }}
              </el-link>
            </el-descriptions-item>

            <el-descriptions-item label="代码输出路径" v-if="result.codeOutputPath">
              {{ result.codeOutputPath }}
            </el-descriptions-item>

            <el-descriptions-item label="API 文档路径" v-if="result.apiDocPath">
              {{ result.apiDocPath }}
            </el-descriptions-item>

            <el-descriptions-item label="SQL 脚本" v-if="result.sqlScript">
              <el-button size="small" @click="showSqlDialog = true">查看 SQL</el-button>
            </el-descriptions-item>
          </el-descriptions>
        </div>
      </div>
    </el-card>

    <!-- 步骤导航按钮 -->
    <div class="step-buttons">
      <el-button v-if="currentStep > 0" @click="prevStep">
        <el-icon><ArrowLeft /></el-icon>
        上一步
      </el-button>
      <el-button 
        v-if="currentStep < 4" 
        type="primary" 
        @click="nextStep"
        :disabled="!canGoNext()"
      >
        下一步
        <el-icon><ArrowRight /></el-icon>
      </el-button>
    </div>

    <!-- SQL 对话框 -->
    <el-dialog v-model="showSqlDialog" title="生成的 SQL 脚本" width="70%">
      <el-input
        v-model="result.sqlScript"
        type="textarea"
        :rows="20"
        readonly
      />
      <template #footer>
        <el-button @click="showSqlDialog = false">关闭</el-button>
        <el-button type="primary" @click="copySql">复制</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus, ArrowLeft, ArrowRight, Promotion } from '@element-plus/icons-vue'
import { oneClickGenerate } from '../api/crud'
import type { TableMetadata } from '../types/metadata'
import type { OneClickResult } from '../api/crud'

const router = useRouter()
const route = useRoute()

const currentStep = ref(0)
const generating = ref(false)
const showSqlDialog = ref(false)
const result = ref<OneClickResult | null>(null)

const formData = ref<TableMetadata>({
  tableName: '',
  tableComment: '',
  fields: [],
  crudConfig: {
    enableCreate: true,
    enableRead: true,
    enableUpdate: true,
    enableDelete: true,
    readOptions: {
      enableSingleQuery: true,
      enableListQuery: true,
      enablePageQuery: true
    }
  },
  frameworkConfig: {
    templateEngine: 'freemarker',
    basePackage: 'com.example.crud',
    outputDirectory: './generated-code',
    backendFramework: 'spring-boot',
    frontendFramework: 'vue3'
  }
})

const crudOperations = ref<string[]>(['create', 'read', 'update', 'delete'])
const readOperations = ref<string[]>(['single', 'list', 'page'])

// 监听 CRUD 操作变化
watch(crudOperations, (newVal) => {
  formData.value.crudConfig.enableCreate = newVal.includes('create')
  formData.value.crudConfig.enableRead = newVal.includes('read')
  formData.value.crudConfig.enableUpdate = newVal.includes('update')
  formData.value.crudConfig.enableDelete = newVal.includes('delete')
}, { deep: true })

// 监听查询选项变化
watch(readOperations, (newVal) => {
  if (formData.value.crudConfig.readOptions) {
    formData.value.crudConfig.readOptions.enableSingleQuery = newVal.includes('single')
    formData.value.crudConfig.readOptions.enableListQuery = newVal.includes('list')
    formData.value.crudConfig.readOptions.enablePageQuery = newVal.includes('page')
  }
}, { deep: true })

const goBack = () => {
  router.push('/home')
}

const addField = () => {
  formData.value.fields.push({
    fieldName: '',
    dbType: 'VARCHAR',
    javaType: 'String',
    isPrimaryKey: false,
    isNullable: true,
    length: 255
  })
}

const removeField = (index: number) => {
  formData.value.fields.splice(index, 1)
}

const canGoNext = () => {
  switch (currentStep.value) {
    case 0:
      return formData.value.tableName && formData.value.tableComment
    case 1:
      return formData.value.fields.length > 0 && 
             formData.value.fields.some(f => f.isPrimaryKey)
    case 2:
      return crudOperations.value.length > 0
    case 3:
      return formData.value.frameworkConfig.basePackage && 
             formData.value.frameworkConfig.outputDirectory
    default:
      return true
  }
}

const nextStep = () => {
  if (!canGoNext()) {
    if (currentStep.value === 0) {
      ElMessage.warning('请填写表名和表注释')
    } else if (currentStep.value === 1) {
      if (formData.value.fields.length === 0) {
        ElMessage.warning('请至少添加一个字段')
      } else if (!formData.value.fields.some(f => f.isPrimaryKey)) {
        ElMessage.warning('请至少设置一个主键字段')
      }
    } else if (currentStep.value === 2) {
      ElMessage.warning('请至少选择一个 CRUD 操作')
    } else if (currentStep.value === 3) {
      ElMessage.warning('请填写完整的框架配置')
    }
    return
  }
  
  if (currentStep.value < 4) {
    currentStep.value++
  }
}

const prevStep = () => {
  if (currentStep.value > 0) {
    currentStep.value--
  }
}

const getCrudOperationsText = () => {
  const ops = []
  if (formData.value.crudConfig.enableCreate) ops.push('创建')
  if (formData.value.crudConfig.enableRead) ops.push('查询')
  if (formData.value.crudConfig.enableUpdate) ops.push('更新')
  if (formData.value.crudConfig.enableDelete) ops.push('删除')
  return ops.join('、')
}

const handleGenerate = async () => {
  generating.value = true
  result.value = null

  try {
    const res = await oneClickGenerate(formData.value)
    result.value = res
    
    if (res.success) {
      ElMessage.success('生成成功！')
    } else {
      ElMessage.error(res.message || '生成失败')
    }
  } catch (error: any) {
    ElMessage.error('生成失败: ' + (error.message || '未知错误'))
    result.value = {
      success: false,
      message: '生成失败',
      errorMessage: error.message || '未知错误'
    }
  } finally {
    generating.value = false
  }
}

const copySql = () => {
  if (result.value?.sqlScript) {
    navigator.clipboard.writeText(result.value.sqlScript)
    ElMessage.success('SQL 已复制到剪贴板')
  }
}

// 加载示例数据
const loadExample = () => {
  formData.value = {
    tableName: 'user',
    tableComment: '用户表',
    fields: [
      {
        fieldName: 'id',
        dbType: 'BIGINT',
        javaType: 'Long',
        isPrimaryKey: true,
        isNullable: false,
        comment: '用户ID'
      },
      {
        fieldName: 'username',
        dbType: 'VARCHAR',
        javaType: 'String',
        isPrimaryKey: false,
        isNullable: false,
        length: 50,
        comment: '用户名'
      },
      {
        fieldName: 'email',
        dbType: 'VARCHAR',
        javaType: 'String',
        isPrimaryKey: false,
        isNullable: true,
        length: 100,
        comment: '邮箱'
      },
      {
        fieldName: 'age',
        dbType: 'INT',
        javaType: 'Integer',
        isPrimaryKey: false,
        isNullable: true,
        comment: '年龄'
      },
      {
        fieldName: 'created_at',
        dbType: 'DATETIME',
        javaType: 'LocalDateTime',
        isPrimaryKey: false,
        isNullable: false,
        comment: '创建时间'
      }
    ],
    crudConfig: {
      enableCreate: true,
      enableRead: true,
      enableUpdate: true,
      enableDelete: true,
      readOptions: {
        enableSingleQuery: true,
        enableListQuery: true,
        enablePageQuery: true
      }
    },
    frameworkConfig: {
      templateEngine: 'freemarker',
      basePackage: 'com.example.crud',
      outputDirectory: './generated-code',
      backendFramework: 'spring-boot',
      frontendFramework: 'vue3'
    }
  }
}

onMounted(() => {
  // 检查是否需要加载示例
  if (route.query.loadExample === 'true') {
    loadExample()
  }
  
  // 检查是否从快照恢复
  if (history.state && history.state.metadata) {
    formData.value = history.state.metadata
    
    // 同步 CRUD 操作选项
    const operations: string[] = []
    if (formData.value.crudConfig.enableCreate) operations.push('create')
    if (formData.value.crudConfig.enableRead) operations.push('read')
    if (formData.value.crudConfig.enableUpdate) operations.push('update')
    if (formData.value.crudConfig.enableDelete) operations.push('delete')
    crudOperations.value = operations
    
    // 同步查询选项
    const reads: string[] = []
    if (formData.value.crudConfig.readOptions?.enableSingleQuery) reads.push('single')
    if (formData.value.crudConfig.readOptions?.enableListQuery) reads.push('list')
    if (formData.value.crudConfig.readOptions?.enablePageQuery) reads.push('page')
    readOperations.value = reads
  }
})
</script>

<style scoped>
.create-metadata {
  padding: 20px;
}

.page-title {
  font-size: 20px;
  font-weight: 600;
}

.steps-container {
  margin: 30px 0;
  padding: 0 50px;
}

.form-card {
  min-height: 400px;
  margin-bottom: 20px;
}

.form-card h3 {
  margin-bottom: 20px;
  color: #303133;
  font-size: 18px;
}

.form-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 5px;
}

.step-buttons {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-top: 20px;
}
</style>
