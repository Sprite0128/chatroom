# 聊天室小程序

一个基于微信小程序的聊天室应用，支持实时聊天、AI智能助手等功能。

## 功能特点

- 🔐 用户登录认证
- 💬 实时聊天室
- 🤖 AI智能助手（集成MCP工具）
- 👤 个人中心

## 项目结构

```
miniprogram/
├── pages/              # 页面文件夹
│   ├── login/          # 登录页
│   ├── index/          # 首页（聊天室列表）
│   ├── chatroom/       # 聊天室详情
│   ├── ai/             # AI助手
│   └── profile/        # 个人中心
├── utils/              # 工具函数
│   ├── request.js      # HTTP请求封装
│   └── websocket.js    # WebSocket封装
├── app.js              # 小程序入口
├── app.json            # 小程序配置
├── app.wxss            # 全局样式
└── project.config.json # 项目配置
```

## 使用说明

### 1. 导入项目

1. 下载并安装 [微信开发者工具](https://developers.weixin.qq.com/miniprogram/dev/devtools/download.html)
2. 打开微信开发者工具
3. 选择"导入项目"
4. 选择 `miniprogram` 文件夹
5. 填写 AppID（可使用测试号）

### 2. 配置后端地址

在 `app.js` 中修改后端地址：

```javascript
globalData: {
  baseUrl: 'http://你的后端地址:8080/api',
  wsUrl: 'ws://你的后端地址:8080/ws'
}
```

### 3. 添加图标

在 `assets/icons/` 文件夹中添加以下图标（尺寸：81x81px）：

- `chat.png` - 聊天室图标（未选中）
- `chat-active.png` - 聊天室图标（选中）
- `ai.png` - AI助手图标（未选中）
- `ai-active.png` - AI助手图标（选中）
- `profile.png` - 我的图标（未选中）
- `profile-active.png` - 我的图标（选中）

### 4. 运行项目

1. 确保后端服务已启动
2. 在微信开发者工具中点击"编译"
3. 在模拟器中测试功能

## 后端接口

### 认证接口

- `POST /api/auth/login` - 用户登录

### 聊天室接口

- `GET /api/chatrooms` - 获取聊天室列表
- `POST /api/chatrooms` - 创建聊天室
- `GET /api/chatrooms/:id` - 获取聊天室详情
- `POST /api/chatrooms/:id/join` - 加入聊天室

### 消息接口

- `GET /api/messages/chatroom/:id` - 获取聊天记录
- `POST /api/messages` - 发送消息

### AI接口

- `POST /api/ai/chat/stream` - AI对话（SSE流式响应）

## 注意事项

1. 小程序要求使用 HTTPS，开发阶段可在开发者工具中勾选"不校验合法域名"
2. WebSocket 连接也需要使用 WSS 协议
3. 生产环境需要配置服务器域名白名单

## 技术栈

- 微信小程序原生框架
- WebSocket 实时通信
- SSE 流式响应
- MCP 工具集成

## 后续优化

- [ ] 添加表情包功能
- [ ] 添加图片消息
- [ ] 添加语音消息
- [ ] 添加消息已读状态
- [ ] 添加聊天室搜索功能
- [ ] 优化AI对话体验
