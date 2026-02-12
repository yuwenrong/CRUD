export interface ValidationRule {
  minLength?: number
  maxLength?: number
  pattern?: string
  minValue?: any
  maxValue?: any
  required: boolean
}

export interface FieldMetadata {
  fieldName: string
  dbType: string
  javaType: string
  isPrimaryKey: boolean
  isNullable: boolean
  defaultValue?: string
  length?: number
  precision?: number
  scale?: number
  comment?: string
  validation?: ValidationRule
}

export interface ReadOptions {
  enableSingleQuery: boolean
  enableListQuery: boolean
  enablePageQuery: boolean
}

export interface CrudConfig {
  enableCreate: boolean
  enableRead: boolean
  enableUpdate: boolean
  enableDelete: boolean
  readOptions?: ReadOptions
}

export interface FrameworkConfig {
  templateEngine: string
  basePackage: string
  outputDirectory: string
  backendFramework: string
  frontendFramework: string
}

export interface TableMetadata {
  tableName: string
  tableComment?: string
  storageEngine?: string
  fields: FieldMetadata[]
  crudConfig: CrudConfig
  frameworkConfig: FrameworkConfig
}
