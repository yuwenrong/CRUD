# user API 接口文档

> 用户表

**生成时间**: 2026-02-12T14:43:57.605107

**Base URL**: `http://localhost:8080/api/user`

## 目录

- [创建user](#创建user)
- [查询user列表](#查询user列表)
- [查询单个user](#查询单个user)
- [分页查询user](#分页查询user)
- [更新user](#更新user)
- [删除user](#删除user)
- [数据模型](#数据模型)

---

## 创建user

创建一个新的user记录。

**请求**

```http
POST http://localhost:8080/api/user
Content-Type: application/json
```

**请求体**

```json
{
  "username": "John Doe",
  "email": "user@example.com",
  "age": 25,
  "createdAt": "2024-01-15T10:30:00"
}```

**响应**

```json
{
  "id": 1,
  "username": "John Doe",
  "email": "user@example.com",
  "age": 25,
  "createdAt": "2024-01-15T10:30:00"
}```

**cURL 示例**

```bash
curl -X POST http://localhost:8080/api/user \
  -H "Content-Type: application/json" \
  -d '{  "username": "John Doe",  "email": "user@example.com",  "age": 25,  "createdAt": "2024-01-15T10:30:00"}'
```

---

## 查询user列表

获取所有user记录。

**请求**

```http
GET http://localhost:8080/api/user
```

**响应**

```json
[
{
  "id": 1,
  "username": "John Doe",
  "email": "user@example.com",
  "age": 25,
  "createdAt": "2024-01-15T10:30:00"
}]
```

**cURL 示例**

```bash
curl http://localhost:8080/api/user
```

---

## 查询单个user

根据ID查询单个user记录。

**请求**

```http
GET http://localhost:8080/api/user/{id}
```

**路径参数**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | Long | 是 | user的唯一标识 |

**响应**

```json
{
  "id": 1,
  "username": "John Doe",
  "email": "user@example.com",
  "age": 25,
  "createdAt": "2024-01-15T10:30:00"
}```

**cURL 示例**

```bash
curl http://localhost:8080/api/user/1
```

---

## 分页查询user

分页获取user记录。

**请求**

```http
GET http://localhost:8080/api/user/page?page=0&size=10&sort=id,desc
```

**查询参数**

| 参数 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| page | Integer | 否 | 0 | 页码（从0开始） |
| size | Integer | 否 | 20 | 每页记录数 |
| sort | String | 否 | - | 排序字段和方向，如：id,desc |

**响应**

```json
{
  "content": [
{
  "id": 1,
  "username": "John Doe",
  "email": "user@example.com",
  "age": 25,
  "createdAt": "2024-01-15T10:30:00"
}  ],
  "totalElements": 100,
  "totalPages": 10,
  "size": 10,
  "number": 0
}
```

**cURL 示例**

```bash
curl "http://localhost:8080/api/user/page?page=0&size=10&sort=id,desc"
```

---

## 更新user

更新指定的user记录。

**请求**

```http
PUT http://localhost:8080/api/user/{id}
Content-Type: application/json
```

**路径参数**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | Long | 是 | user的唯一标识 |

**请求体**

```json
{
  "username": "John Doe",
  "email": "user@example.com",
  "age": 25,
  "createdAt": "2024-01-15T10:30:00"
}```

**响应**

```json
{
  "id": 1,
  "username": "John Doe",
  "email": "user@example.com",
  "age": 25,
  "createdAt": "2024-01-15T10:30:00"
}```

**cURL 示例**

```bash
curl -X PUT http://localhost:8080/api/user/1 \
  -H "Content-Type: application/json" \
  -d '{  "username": "John Doe",  "email": "user@example.com",  "age": 25,  "createdAt": "2024-01-15T10:30:00"}'
```

---

## 删除user

删除指定的user记录。

**请求**

```http
DELETE http://localhost:8080/api/user/{id}
```

**路径参数**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | Long | 是 | user的唯一标识 |

**响应**

```http
HTTP/1.1 204 No Content
```

**cURL 示例**

```bash
curl -X DELETE http://localhost:8080/api/user/1
```

---

## 数据模型

### user

用户表

| 字段名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 用户ID |
| username | String | 是 | 用户名 |
| email | String | 否 | 邮箱 |
| age | Integer | 否 | 年龄 |
| createdAt | LocalDateTime | 是 | 创建时间 |

