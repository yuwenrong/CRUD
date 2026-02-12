<template>
  <el-card class="metadata-form">
    <template #header>
      <div class="card-header">
        <span>元数据配置</span>
      </div>
    </template>

    <el-form :model="formData" label-width="120px">
      <!-- 表信息 -->
      <el-divider content-position="left">表信息</el-divider>
      
      <el-form-item label="表名">
        <el-input v-model="formData.tableName" placeholder="例如: user" />
      </el-form-item>

      <el-form-item label="表注释">
        <el-input v-model="formData.tableComment" placeholder="例如: 用户表" />
      </el-form-item>

      <!-- 字段列表 -->
      <el-divider content-position="left">字段配置</el-divider>

      <el-button type="primary" @click="addField" style="margin-bottom: 10px">
        添加字段
      </el-button>

      <el-table :data="formData.fields" border style="margin-bottom: 20px">
        <el-table-column label="字段名" width="150">
          <template #default="{ row }">
            <el-input v-model="row.fieldName" placeholder="field_name" size="small" />
          </template>
        </el-table-column>

        <el-table-column label="数据库类型" width="120">
          <template #default="{ row }">
            <el-select v-model="row.dbType" placeholder="选择类型" size="small">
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

        <el-table-column label="主键" width="60">
          <template #default="{ row }">
            <el-checkbox v-model="row.isPrimaryKey" />
          </template>
        </el-table-column>

        <el-table-column label="可空" width="60">
          <template #default="{ row }">
            <el-checkbox v-model="row.isNullable" />
          </template>
        </el-table-column>

        <el-table-column label="注释" width="150">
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

      <!-- CRUD 配置 -->
      <el-divider content-position="left">CRUD 操作配置</el-divider>

      <el-form-item label="启用操作">
        <el-checkbox-group v-model="crudOperations">
          <el-checkbox label="create">创建</el-checkbox>
          <el-checkbox label="read">查询</el-checkbox>
          <el-checkbox label="update">更新</el-checkbox>
          <el-checkbox label="delete">删除</el-checkbox>
        </el-checkbox-group>
      </el-form-item>

      <el-form-item label="查询选项" v-if="crudOperations.includes('read')">
        <el-checkbox-group v-model="readOperations">
          <el-checkbox label="single">单条查询</el-checkbox>
          <el-checkbox label="list">列表查询</el-checkbox>
          <el-checkbox label="page">分页查询</el-checkbox>
        </el-checkbox-group>
      </el-form-item>

      <!-- 框架配置 -->
      <el-divider content-position="left">框架配置</el-divider>

      <el-form-item label="模板引擎">
        <el-select v-model="formData.frameworkConfig.templateEngine">
          <el-option label="Freemarker" value="freemarker" />
          <el-option label="Thymeleaf" value="thymeleaf" />
        </el-select>
      </el-form-item>

      <el-form-item label="基础包名">
        <el-input v-model="formData.frameworkConfig.basePackage" placeholder="com.example.demo" />
      </el-form-item>

      <el-form-item label="输出目录">
        <el-input v-model="formData.frameworkConfig.outputDirectory" placeholder="./generated-code" />
      </el-form-item>
    </el-form>
  </el-card>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import type { TableMetadata, FieldMetadata } from '../types/metadata'

const emit = defineEmits<{
  (e: 'update', metadata: TableMetadata): void
}>()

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

// 添加字段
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

// 删除字段
const removeField = (index: number) => {
  formData.value.fields.splice(index, 1)
}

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

// 监听表单数据变化，通知父组件
watch(formData, (newVal) => {
  emit('update', newVal)
}, { deep: true })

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

// 设置元数据（用于从快照恢复）
const setMetadata = (metadata: TableMetadata) => {
  formData.value = { ...metadata }
  
  // 同步 CRUD 操作选项
  const operations: string[] = []
  if (metadata.crudConfig.enableCreate) operations.push('create')
  if (metadata.crudConfig.enableRead) operations.push('read')
  if (metadata.crudConfig.enableUpdate) operations.push('update')
  if (metadata.crudConfig.enableDelete) operations.push('delete')
  crudOperations.value = operations
  
  // 同步查询选项
  const reads: string[] = []
  if (metadata.crudConfig.readOptions?.enableSingleQuery) reads.push('single')
  if (metadata.crudConfig.readOptions?.enableListQuery) reads.push('list')
  if (metadata.crudConfig.readOptions?.enablePageQuery) reads.push('page')
  readOperations.value = reads
}

defineExpose({
  loadExample,
  setMetadata
})
</script>

<style scoped>
.metadata-form {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
