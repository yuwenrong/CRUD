import axios from 'axios'
import type { TableMetadata } from '../types/metadata'

const API_BASE_URL = 'http://localhost:8080/api'

const apiClient = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json'
  },
  timeout: 60000 // 60 秒超时
})

// 添加响应拦截器处理错误
apiClient.interceptors.response.use(
  response => response,
  error => {
    console.error('API Error:', error)
    if (error.response) {
      // 服务器返回错误状态码
      console.error('Response data:', error.response.data)
      console.error('Response status:', error.response.status)
      throw new Error(error.response.data.message || error.response.data.errorMessage || `请求失败: ${error.response.status}`)
    } else if (error.request) {
      // 请求已发送但没有收到响应
      console.error('No response received:', error.request)
      throw new Error('无法连接到服务器，请确保后端服务已启动')
    } else {
      // 请求配置出错
      console.error('Request error:', error.message)
      throw new Error(error.message)
    }
  }
)

export interface OneClickResult {
  success: boolean
  message: string
  errorMessage?: string
  sqlScript?: string
  codeOutputPath?: string
  apiDocPath?: string
  testUrl?: string
}

export interface ApiDocResult {
  success: boolean
  message: string
  markdownPath: string
  openApiPath: string
  postmanPath: string
  htmlPath: string
}

export interface MetadataSnapshot {
  id: number
  tableName: string
  metadataJson: string
  generatedAt: string
  generationType: string
  status: string
  remark?: string
  outputPath?: string
}

// 一键生成
export const oneClickGenerate = async (metadata: TableMetadata): Promise<OneClickResult> => {
  const response = await apiClient.post('/one-click/generate', metadata)
  return response.data
}

// 生成 API 文档
export const generateApiDocs = async (metadata: TableMetadata, outputDirectory?: string): Promise<ApiDocResult> => {
  const params = outputDirectory ? { outputDirectory } : {}
  const response = await apiClient.post('/docs/generate-all', metadata, { params })
  return response.data
}

// 生成 Markdown 文档
export const generateMarkdownDoc = async (metadata: TableMetadata): Promise<string> => {
  const response = await apiClient.post('/docs/markdown', metadata, {
    responseType: 'text'
  })
  return response.data
}

// 生成 SQL
export const generateSql = async (metadata: TableMetadata): Promise<string> => {
  const response = await apiClient.post('/sql/ddl-script', metadata, {
    params: { includeDropTable: true }
  })
  return response.data.script // 返回 script 字段
}

// 快照相关 API

// 获取最近的快照列表
export const getRecentSnapshots = async (limit: number = 10): Promise<MetadataSnapshot[]> => {
  const response = await apiClient.get('/snapshots', { params: { limit } })
  return response.data
}

// 根据表名查询快照
export const getSnapshotsByTableName = async (tableName: string): Promise<MetadataSnapshot[]> => {
  const response = await apiClient.get(`/snapshots/table/${tableName}`)
  return response.data
}

// 获取快照详情
export const getSnapshotById = async (id: number): Promise<MetadataSnapshot> => {
  const response = await apiClient.get(`/snapshots/${id}`)
  return response.data
}

// 从快照恢复元数据
export const restoreFromSnapshot = async (id: number): Promise<TableMetadata> => {
  const response = await apiClient.post(`/snapshots/${id}/restore`)
  return response.data
}

// 删除快照
export const deleteSnapshot = async (id: number): Promise<void> => {
  await apiClient.delete(`/snapshots/${id}`)
}
