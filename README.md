# 校友智联 · Alumni SmartLink

**基于 AI 的校友资源匹配与协作平台**

围绕「发布供需 → 智能匹配 → 查看推荐理由 → 联系校友」构建完整业务流程，将校友资源浏览、AI 辅助分析、即时通信与社区互动放在同一平台。

项目包含 **Vue 3 网页端、uni-app 移动端、Electron 桌面端配置和 Spring Boot 后端**，为校级比赛三等奖作品。本仓库整理了参赛源码、运行说明和原始界面截图。

[界面展示](#界面展示) · [功能与实现](#功能与实现) · [本地运行](#本地运行) · [目录结构](#目录结构)

![校友智联匹配大厅](docs/screenshots/matching-hall.png)

## 功能与实现

| 模块 | 实现内容 |
| --- | --- |
| 供需发布与检索 | 发布、编辑需求或供给，按类别、学院、地区等条件筛选与搜索 |
| 智能资源匹配 | 按类别、标签、关键词及用户背景计算四项评分，以 20% / 40% / 30% / 10% 加权排序候选供需 |
| AI 辅助 | 集成 DeepSeek，提供关键词提取、标签建议、匹配说明与 AI 助手；关键词处理包含 HanLP 本地方案 |
| 沟通与社区 | WebSocket 即时通信、会话与消息、校友圈动态、点赞和评论 |
| 用户与管理 | JWT 登录、个人资料、校友认证申请与审核、用户及内容管理、统计概览 |
| 多端访问 | 网页端采用 Vue 3；移动端采用 uni-app；桌面端通过 Electron 加载网页构建产物 |

### 技术栈

| 层次 | 技术 |
| --- | --- |
| 后端 | Java 21、Spring Boot 2.7.18、Spring Data JPA / Hibernate、Spring Security、JWT |
| 数据与通信 | MySQL 8、REST API、WebSocket |
| AI 与匹配 | DeepSeek API、HanLP、四维加权匹配与分项解释 |
| 网页端 | Vue 3、Vite 5、Element Plus、Pinia、Vue Router、Axios |
| 移动端 | uni-app、Vue 3、Pinia、SCSS |
| 桌面端 | Electron、electron-builder |

移动端属于 uni-app 跨端实现。仓库中的 Android / iOS 配置用于跨端打包，不代表 Kotlin / Swift 原生客户端。

### 匹配算法说明

当前排序公式为 `score = 0.20 × 类别分 + 0.40 × 标签分 + 0.30 × 关键词分 + 0.10 × 背景分`，分别支持需求找供给、供给找需求，并返回分项依据。

源码中的 `TopsisResult`、`topsisInfo` 和部分方法名保留了早期设计命名，当前实现为**四维加权求和**，没有执行标准 TOPSIS 的理想解距离计算。参赛时期的流程图与截图属于历史资料；介绍当前代码时应以本节及 `MatchService.calculateTopsisFromMatrix` 的实现为准。

DeepSeek 负责关键词、标签、匹配说明与对话等辅助能力，部分关键词和标签处理失败时可回退到 HanLP。基础排序可以在未配置模型密钥时运行；在线 AI 对话仍需要有效密钥。

## 界面展示

以下图片提取自项目参赛演示稿和设计开发文档，展示参赛版本的真实界面。截图中的分数、数量及图表为演示数据；图片来源见[截图说明](docs/screenshots/README.md)。

### AI 匹配：结果与依据

呈现候选供需、综合匹配分数与分项说明，帮助用户了解推荐结果，并通过 AI 助手获取补充建议。

| 匹配结果 | 分项说明与 AI 建议 |
| :---: | :---: |
| ![AI 匹配结果](docs/screenshots/ai-match-result.png) | ![AI 匹配解释](docs/screenshots/ai-match-explanation.png) |

<details>
<summary>查看 AI 匹配助手</summary>

<img src="docs/screenshots/ai-assistant.png" alt="AI 匹配助手" width="450">

</details>

### 网页端与管理后台

个人中心集中展示用户资料与业务入口；管理后台提供数据概览、用户管理和内容审核入口。

![网页端个人中心](docs/screenshots/web-profile.png)

![管理后台数据概览](docs/screenshots/admin-dashboard.png)

### 移动端

| 供需发布 | 个人中心 |
| :---: | :---: |
| <img src="docs/screenshots/mobile-publish.png" alt="移动端发布供需" width="260"> | <img src="docs/screenshots/mobile-profile.png" alt="移动端个人中心" width="260"> |

## 架构与匹配流程

各客户端连接同一 Spring Boot API，由 MySQL 保存用户、供需、会话等业务数据；匹配服务结合本地文本处理、四维加权评分与 DeepSeek API，提供排序与解释。

![系统部署架构](docs/screenshots/deployment-architecture.png)

<details>
<summary>查看智能匹配流程图</summary>

![智能匹配流程](docs/screenshots/matching-flow.png)

</details>

## 本地运行

### 环境

- JDK **21**、Maven 3.9。
- Node.js **22 LTS**、npm。
- MySQL **8.0+**。
- HBuilderX：仅在需要移动端 App 打包时使用。

### 1. 创建数据库

```sql
CREATE DATABASE alumni_platform
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
```

### 2. 配置并启动后端

后端通过环境变量读取配置。`后端/.env.example` 是配置参考，**Spring Boot 不会自动加载该文件**；请在启动后端的同一个终端中设置变量。

**PowerShell：**

```powershell
cd 后端
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "你的本地数据库密码"
$env:JWT_SECRET = "替换为你自己生成的至少32字节随机字符串"
# 可选：启用 DeepSeek 相关功能
$env:DEEPSEEK_API_KEY = "你的DeepSeek密钥"
mvn spring-boot:run
```

**macOS / Linux：**

```bash
cd 后端
export DB_USERNAME='root'
export DB_PASSWORD='你的本地数据库密码'
export JWT_SECRET='替换为你自己生成的至少32字节随机字符串'
# 可选：export DEEPSEEK_API_KEY='你的DeepSeek密钥'
mvn spring-boot:run
```

| 配置项 | 说明 |
| --- | --- |
| `DB_URL` | 可选，默认连接本机 `3306` 端口的 `alumni_platform` 数据库 |
| `DB_USERNAME` / `DB_PASSWORD` | 本机数据库账号与密码 |
| `JWT_SECRET` | JWT 签名密钥，至少 32 字节；生产配置要求显式提供 |
| `DEEPSEEK_API_KEY` | 可选，AI 对话与模型生成能力需要有效密钥 |
| `CORS_ORIGINS` | 默认允许 `http://localhost:3000` 和 `http://localhost:3001` |

后端地址为 `http://localhost:5000/api`。首次启动由 JPA 创建表，并初始化学校、专业与演示账号。

未提供 DeepSeek 密钥时，可先浏览基础供需功能；部分关键词处理有本地回退，AI 对话和生成结果仍需真实模型配置。生产环境使用 `prod` 配置时，需要显式设置数据库密码和 JWT 密钥。

### 3. 启动网页端

另开一个终端，在仓库根目录执行：

```bash
cd 网页端
npm ci
npm run dev
```

访问 **http://localhost:3000**，开发服务器将 `/api` 请求代理到后端。

### 4. 启动移动端 H5

```bash
cd 移动端
npm ci
npm run dev:h5
```

访问 **http://localhost:3001/h5/**。如需在手机上访问，需将 `移动端/src/config/env.js` 中的服务地址配置为手机可访问的后端地址。

移动端 App 打包可在 HBuilderX 中配置应用标识、签名及后端地址后进行；仓库不包含签名证书或已上架应用。

### 5. 演示账号与示例数据

| 账号 | 密码 | 用途 |
| --- | --- | --- |
| `admin` | `admin123` | 本地管理后台演示 |
| `superadmin` | `admin123` | 本地管理员演示 |

当前初始化器保留参赛演示逻辑：启动时会校正管理员演示密码。部署真实业务前应调整该逻辑。

可选的 `init_test_data.sql` 提供虚构用户及供需样例，需在后端完成建表后导入。MySQL 客户端中执行：

```sql
USE alumni_platform;
SOURCE /替换为你的仓库路径/init_test_data.sql;
```

### 6. 构建

```bash
# 后端
cd 后端
mvn package -DskipTests
# 产物：target/alumni-platform-backend-1.0.0.jar

# 网页端（从仓库根目录执行）
cd 网页端
npm run build
# 产物：dist/

# 移动端 H5（从仓库根目录执行）
cd 移动端
npm run build:h5

# Electron 开发预览（在网页端目录执行）
npm run electron:dev
```

Electron 使用完整后端地址，可通过 `VITE_SERVER_URL` 配置；默认指向本机 `http://localhost:5000`。桌面端打包脚本见 `网页端/package.json`。

## 目录结构

```text
alumni-smartlink/
├── 后端/                  # Spring Boot API、匹配服务、AI 集成和数据访问
│   ├── src/main/java/com/alumni/
│   │   ├── controller/    # REST 接口
│   │   ├── service/       # 四维匹配、DeepSeek、业务服务
│   │   ├── entity/        # JPA 实体
│   │   ├── repository/    # 数据访问
│   │   ├── security/      # JWT 与认证
│   │   └── websocket/     # 实时通信
│   └── pom.xml
├── 网页端/                # Vue 3 网页端与 Electron 配置
├── 移动端/                # uni-app 移动端
├── docs/screenshots/      # 从参赛文档提取的截图与架构图
├── init_test_data.sql     # 可选的演示数据
└── README.md
```

## 关键实现入口

- [MatchService.java](后端/src/main/java/com/alumni/service/MatchService.java)：供需匹配与四维加权排序。
- [DeepSeekService.java](后端/src/main/java/com/alumni/service/DeepSeekService.java)：模型调用、关键词提取和匹配说明。
- [ScoreCalculator.java](后端/src/main/java/com/alumni/util/ScoreCalculator.java)：匹配维度计算。
- [网页端 API](网页端/src/api/index.js)：前后端业务接口对接。
- [移动端页面配置](移动端/src/pages.json)：移动端业务入口。

参赛项目由团队完成，翁浩琪担任项目负责人。本公开版本移除了服务密钥、个人部署配置、运行日志、用户上传文件和构建产物，保留业务源码及演示资料。

## 构建验证

2026-11-17 在 Windows、JDK 21 和 Node.js 24 环境完成以下检查：

- 后端：`mvn -o -DskipTests compile` 通过。
- 网页端：Vite 生产构建通过。
- 移动端：`npm run build:h5` 通过。

以上为编译与构建检查，不代表 Android / iOS 原生端验证或完整业务回归测试。

2026-12-06 版本整理：核对当前匹配算法，补充模型降级边界及[本地运行验证记录](docs/运行与实现核对.md)。
