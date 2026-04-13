# 聊天室项目 - API接口文档

## 项目概述

本项目是一个完整的聊天室应用，包含后端(Spring Boot)和前端(Vue 3)两部分。前后端通过RESTful API和WebSocket进行通信。

## 认证说明

所有需要认证的接口都需要在请求头中携带JWT Token：
```
Authorization: Bearer {token}
```

## API接口列表

### 1. 认证相关

#### 1.1 用户登录
- **接口地址**: `POST /api/auth/login`
- **请求参数**:
```json
{
  "username": "string",
  "password": "string"
}
```
- **响应数据**:
```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "token": "string",
    "userId": "number",
    "username": "string",
    "nickname": "string",
    "avatar": "string"
  }
}
```

#### 1.2 用户注册
- **接口地址**: `POST /api/auth/register`
- **请求参数**:
```json
{
  "username": "string",
  "password": "string"
}
```
- **响应数据**:
```json
{
  "code": 200,
  "message": "注册成功",
  "data": null
}
```

### 2. 聊天室相关

#### 2.1 创建聊天室
- **接口地址**: `POST /api/chatrooms`
- **请求参数**:
```json
{
  "name": "string",
  "description": "string",
  "type": 0,
  "ownerId": "number"
}
```
- **响应数据**:
```json
{
  "code": 200,
  "message": "创建成功",
  "data": {
    "id": "number",
    "name": "string",
    "description": "string",
    "ownerId": "number",
    "memberCount": "number",
    "type": 0,
    "status": 1
  }
}
```

#### 2.2 获取公开聊天室列表
- **接口地址**: `GET /api/chatrooms/public`
- **响应数据**:
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": "number",
      "name": "string",
      "description": "string",
      "ownerId": "number",
      "memberCount": "number",
      "type": 0,
      "status": 1
    }
  ]
}
```

#### 2.3 加入聊天室
- **接口地址**: `POST /api/chatrooms/{chatroomId}/members/{userId}`
- **响应数据**:
```json
{
  "code": 200,
  "message": "加入成功",
  "data": null
}
```

#### 2.4 退出聊天室
- **接口地址**: `DELETE /api/chatrooms/{chatroomId}/members/{userId}`
- **响应数据**:
```json
{
  "code": 200,
  "message": "退出成功",
  "data": null
}
```

#### 2.5 获取聊天室成员
- **接口地址**: `GET /api/chatrooms/{chatroomId}/members`
- **响应数据**:
```json
{
  "code": 200,
  "message": "success",
  "data": [1, 2, 3]
}
```

### 3. 消息相关

#### 3.1 获取消息详情
- **接口地址**: `GET /api/messages/{id}`
- **响应数据**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": "number",
    "chatroomId": "number",
    "senderId": "number",
    "senderName": "string",
    "content": "string",
    "messageType": 0,
    "createdTime": "string"
  }
}
```

#### 3.2 获取聊天室消息（分页）
- **接口地址**: `GET /api/messages/chatroom/{chatroomId}`
- **请求参数**:
  - page: 页码，默认0
  - size: 每页大小，默认20
- **响应数据**:
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": "number",
      "chatroomId": "number",
      "senderId": "number",
      "senderName": "string",
      "content": "string",
      "messageType": 0,
      "createdTime": "string"
    }
  ]
}
```

#### 3.3 获取聊天室所有消息
- **接口地址**: `GET /api/messages/chatroom/{chatroomId}/all`
- **响应数据**:
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": "number",
      "chatroomId": "number",
      "senderId": "number",
      "senderName": "string",
      "content": "string",
      "messageType": 0,
      "createdTime": "string"
    }
  ]
}
```

#### 3.4 撤回消息
- **接口地址**: `POST /api/messages/{id}/retract`
- **响应数据**:
```json
{
  "code": 200,
  "message": "撤回成功",
  "data": null
}
```

### 4. WebSocket接口

#### 4.1 连接WebSocket
- **连接地址**: `ws://localhost:8080/ws`

#### 4.2 订阅聊天室消息
- **订阅地址**: `/topic/chatroom/{chatroomId}`
- **消息格式**:
```json
{
  "id": "number",
  "chatroomId": "number",
  "senderId": "number",
  "senderName": "string",
  "content": "string",
  "messageType": 0,
  "createdTime": "string"
}
```

#### 4.3 发送消息
- **发送地址**: `/app/chat.sendMessage`
- **消息格式**:
```json
{
  "chatroomId": "number",
  "senderId": "number",
  "senderName": "string",
  "content": "string",
  "messageType": 0
}
```

#### 4.4 加入聊天室
- **发送地址**: `/app/chat.addUser`
- **消息格式**:
```json
{
  "chatroomId": "number",
  "senderId": "number",
  "senderName": "string"
}
```

## 错误码说明

| 错误码 | 说明 |
|--------|------|
| 200 | 成功 |
| 401 | 未授权，需要登录 |
| 403 | 拒绝访问 |
| 404 | 资源不存在 |
| 500 | 服务器错误 |

## 注意事项

1. 所有需要认证的接口都需要在请求头中携带JWT Token
2. WebSocket连接需要在建立连接后订阅相应的主题
3. 前端请求会通过Vite代理转发到后端（开发环境）
4. 生产环境需要配置CORS和HTTPS
5. Token有效期为24小时，过期后需要重新登录
