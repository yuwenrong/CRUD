#!/bin/bash

# 一键生成功能测试脚本

echo "========================================="
echo "CRUD 代码生成系统 - 一键生成测试"
echo "========================================="
echo ""

# 创建测试元数据
cat > test-metadata.json << 'EOF'
{
  "tableName": "test_user",
  "tableComment": "测试用户表",
  "storageEngine": "InnoDB",
  "fields": [
    {
      "fieldName": "id",
      "dbType": "BIGINT",
      "javaType": "Long",
      "isPrimaryKey": true,
      "isNullable": false,
      "comment": "用户ID"
    },
    {
      "fieldName": "username",
      "dbType": "VARCHAR",
      "javaType": "String",
      "isPrimaryKey": false,
      "isNullable": false,
      "length": 50,
      "comment": "用户名"
    },
    {
      "fieldName": "email",
      "dbType": "VARCHAR",
      "javaType": "String",
      "isPrimaryKey": false,
      "isNullable": true,
      "length": 100,
      "comment": "邮箱"
    },
    {
      "fieldName": "age",
      "dbType": "INT",
      "javaType": "Integer",
      "isPrimaryKey": false,
      "isNullable": true,
      "comment": "年龄"
    },
    {
      "fieldName": "created_at",
      "dbType": "DATETIME",
      "javaType": "LocalDateTime",
      "isPrimaryKey": false,
      "isNullable": false,
      "comment": "创建时间"
    }
  ],
  "crudConfig": {
    "enableCreate": true,
    "enableRead": true,
    "enableUpdate": true,
    "enableDelete": true,
    "readOptions": {
      "enableSingleQuery": true,
      "enableListQuery": true,
      "enablePageQuery": true
    }
  },
  "frameworkConfig": {
    "templateEngine": "freemarker",
    "basePackage": "com.example.demo",
    "outputDirectory": "./generated-code",
    "backendFramework": "springboot",
    "frontendFramework": "vue"
  }
}
EOF

echo "✓ 测试元数据已创建: test-metadata.json"
echo ""

# 调用一键生成 API
echo "正在调用一键生成 API..."
echo ""

curl -X POST http://localhost:8080/api/one-click/generate \
  -H "Content-Type: application/json" \
  -d @test-metadata.json \
  -w "\n\nHTTP Status: %{http_code}\n" \
  | python -m json.tool 2>/dev/null || cat

echo ""
echo "========================================="
echo "测试完成！"
echo "========================================="
echo ""
echo "下一步："
echo "1. 检查数据库中是否创建了 test_user 表"
echo "2. 查看生成的代码: ./generated-code"
echo "3. 测试 API: curl http://localhost:8080/api/test_user"
echo ""
