@echo off
echo ========================================
echo Testing One-Click Generation with H2
echo ========================================
echo.

curl -X POST http://localhost:8080/api/one-click/generate ^
  -H "Content-Type: application/json" ^
  -d "{\"tableName\":\"user\",\"tableComment\":\"用户表\",\"storageEngine\":\"InnoDB\",\"fields\":[{\"fieldName\":\"id\",\"dbType\":\"BIGINT\",\"javaType\":\"Long\",\"isPrimaryKey\":true,\"isNullable\":false,\"comment\":\"用户ID\"},{\"fieldName\":\"username\",\"dbType\":\"VARCHAR\",\"javaType\":\"String\",\"length\":50,\"isPrimaryKey\":false,\"isNullable\":false,\"comment\":\"用户名\"},{\"fieldName\":\"email\",\"dbType\":\"VARCHAR\",\"javaType\":\"String\",\"length\":100,\"isPrimaryKey\":false,\"isNullable\":true,\"comment\":\"邮箱\"}],\"crudConfig\":{\"enableCreate\":true,\"enableRead\":true,\"enableUpdate\":true,\"enableDelete\":true,\"readOptions\":{\"enableSingleQuery\":true,\"enableListQuery\":true,\"enablePageQuery\":true}},\"frameworkConfig\":{\"templateEngine\":\"freemarker\",\"basePackage\":\"com.example.demo\",\"outputDirectory\":\"./generated-code\",\"backendFramework\":\"springboot\",\"frontendFramework\":\"vue\"}}"

echo.
echo.
echo ========================================
echo Test completed!
echo ========================================
pause
