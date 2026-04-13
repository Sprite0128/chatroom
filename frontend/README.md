# 聊天室前端项目

## 技术栈

- Vue 3
- Vite
- Element Plus
- Pinia
- Vue Router
- Axios
- SockJS
- Stomp.js

## 功能特性

- 用户登录/注册
- 实时聊天（基于WebSocket）
- 创建/加入聊天室
- 精美的UI设计
- 流畅的动画效果
- 响应式布局

## 安装依赖

```bash
npm install
```

## 开发模式

```bash
npm run dev
```

## 构建生产版本

```bash
npm run build
```

## 预览生产版本

```bash
npm run preview
```

## 项目结构

```
frontend/
├── src/
│   ├── assets/          # 静态资源
│   ├── components/      # 公共组件
│   ├── router/          # 路由配置
│   ├── stores/          # Pinia状态管理
│   ├── styles/          # 全局样式
│   ├── views/           # 页面组件
│   ├── App.vue          # 根组件
│   └── main.js          # 入口文件
├── index.html           # HTML模板
├── package.json         # 项目配置
├── vite.config.js       # Vite配置
└── README.md           # 项目说明
```

## API接口

- 用户相关
  - POST /api/users - 创建用户
  - GET /api/users/:id - 获取用户信息
  - PUT /api/users/:id - 更新用户
  - DELETE /api/users/:id - 删除用户

- 聊天室相关
  - POST /api/chatrooms - 创建聊天室
  - GET /api/chatrooms - 获取所有聊天室
  - GET /api/chatrooms/:id - 获取聊天室信息
  - PUT /api/chatrooms/:id - 更新聊天室
  - DELETE /api/chatrooms/:id - 删除聊天室
  - POST /api/chatrooms/:chatroomId/members/:userId - 加入聊天室
  - DELETE /api/chatrooms/:chatroomId/members/:userId - 退出聊天室

- 消息相关
  - GET /api/messages/:id - 获取消息
  - GET /api/messages/chatroom/:chatroomId - 获取聊天室消息
  - POST /api/messages/:id/retract - 撤回消息

- WebSocket
  - 连接地址: ws://localhost:8080/ws
  - 订阅主题: /topic/chatroom/:chatroomId
  - 发送消息: /app/chat.sendMessage
  - 加入聊天室: /app/chat.addUser

## 注意事项

1. 确保后端服务已启动
2. 默认后端地址: http://127.0.0.1:8080
3. 默认前端地址: http://localhost:3000
4. 请先执行SQL脚本初始化数据库
