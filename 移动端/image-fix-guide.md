# 移动端前端图片显示修复指南

## 修复内容

1. 修复了 `src/config/env.js` 中 `staticBaseURL` 的配置
2. 移除了错误的 `/api` 前缀
3. 优化了图片 URL 处理逻辑

## 修改内容

### 环境配置修改

#### 修改前
```javascript
development: {
  staticBaseURL: 'http://localhost:5000/api',  // 错误
},
production: {
  staticBaseURL: typeof window !== 'undefined' ? window.location.origin + '/api' : '/api',  // 错误
},
```

#### 修改后
```javascript
development: {
  staticBaseURL: 'http://localhost:5000',  // 正确
},
production: {
  staticBaseURL: typeof window !== 'undefined' ? window.location.origin : '',  // 正确
},
```

## 测试步骤

### 1. 本地环境测试

```bash
# 安装依赖
npm install

# 启动开发服务器
npm run dev:h5

# 打开浏览器访问 http://localhost:3001
```

### 2. H5 生产环境构建

```bash
# 构建生产版本
npm run build:h5

# 本地测试（使用 http-server 或类似工具）
npx serve -s dist-h5 -p 3002
```

### 3. 测试项目

- 用户头像显示
- 社区帖子图片
- 个人资料图片
- 联系人头像

### 4. 测试方法

1. 打开浏览器开发者工具（F12）
2. 切换到 Network 标签
3. 查找图片请求，确认 URL 格式：
   - 正确：`http://localhost:3001/uploads/xxx.png`
   - 错误：`http://localhost:3001/api/uploads/xxx.png`

### 5. 微信小程序测试

```bash
# 构建微信小程序版本
npm run build:mp-weixin

# 在微信开发者工具中打开
```

## 注意事项

1. 确保后端服务器正在运行（端口 5000）
2. 确保 `/uploads/` 目录存在且有正确权限
3. 测试不同环境（开发、生产、cpolar）

## 环境变量配置

项目支持以下环境：
- `development` - 本地开发
- `production` - 生产环境
- `cpolar` - 内网穿透测试
- `test` - 测试环境

通过修改 `NODE_ENV` 可以切换环境。