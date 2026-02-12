@echo off
REM 一键生成功能测试脚本 (Windows)

echo =========================================
echo CRUD 代码生成系统 - 一键生成测试
echo =========================================
echo.

REM 创建测试元数据
echo 正在创建测试元数据...
(
echo {
echo   "tableName": "test_user",
echo   "tableComment": "测试用户表",
echo   "storageEngine": "InnoDB",
echo   "fields": [
echo     {
echo       "fieldName": "id",
echo       "dbType": "BIGINT",
echo       "javaType": "Long",
echo       "isPrimaryKey": true,
echo       "isNullable": false,
echo       "comment": "用户ID"
echo     },
echo     {
echo       "fieldName": "username",
echo       "dbType": "VARCHAR",
echo       "javaType": "String",
echo       "isPrimaryKey": false,
echo       "isNullable": false,
echo       "length": 50,
echo       "comment": "用户名"
echo     },
echo     {
echo       "fieldName": "email",
echo       "dbType": "VARCHAR",
echo       "javaType": "String",
echo       "isPrimaryKey": false,
echo       "isNullable": true,
echo       "length": 100,
echo       "comment": "邮箱"
echo     }
echo   ],
echo   "crudConfig": {
echo     "enableCreate": true,
echo     "enableRead": true,
echo     "enableUpdate": true,
echo     "enableDelete": true
echo   },
echo   "frameworkConfig": {
echo     "templateEngine": "freemarker",
echo     "basePackage": "com.example.demo",
echo     "outputDirectory": "./generated-code"
echo   }
echo }
) > test-metadata.json

echo √ 测试元数据已创建: test-metadata.json
echo.

REM 调用一键生成 API
echo 正在调用一键生成 API...
echo.

curl -X POST http://localhost:8080/api/one-click/generate -H "Content-Type: application/json" -d @test-metadata.json

echo.
echo =========================================
echo 测试完成！
echo =========================================
echo.
echo 下一步：
echo 1. 检查数据库中是否创建了 test_user 表
echo 2. 查看生成的代码: .\generated-code
echo 3. 测试 API: curl http://localhost:8080/api/test_user
echo.

pause
