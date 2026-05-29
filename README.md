# 足迹 · 旅游地图打卡平台

> 一个基于微信小程序的旅游打卡平台，支持地图足迹、城市探索、校园预约等功能，配套后台管理系统。

---

## 项目结构

```
zuji/
├── zuji/            # 微信小程序端（uni-app）
├── zuji-backend/    # 后端服务（Spring Boot）
└── zuji-admin/      # 管理后台（Vue 3）
```

---

## 功能介绍

### 小程序端
- 微信登录 / 手机号绑定
- 地图足迹展示（高德地图）
- 附近打卡 / 发布足迹
- 热门城市 / 城市切换 / 城市点亮
- 足迹路线记录
- 点赞、评论、收藏
- 校园预约（提交 / 查看预约记录）
- 管理员核销预约（角色权限控制）

### 管理后台
- 管理员登录 / 修改密码
- 打卡内容审核 / 下架
- 预约管理（审批 / 核销）
- 用户管理（设置管理员角色）
- 评论管理

---

## 技术栈

| 端 | 技术 |
|---|---|
| 小程序 | uni-app（UTS）、微信小程序 |
| 后端 | Spring Boot 3、MyBatis-Plus、JWT、Redis、MySQL |
| 管理后台 | Vue 3、Vite、Axios、Vue Router、Pinia |

---

## 环境要求

| 环境 | 版本 |
|---|---|
| JDK | 17+ |
| Maven | 3.8+ |
| MySQL | 8.0+ |
| Redis | 6.0+ |
| Node.js | 18+ |
| HBuilderX | 最新版（运行小程序） |
| 微信开发者工具 | 最新版 |

---

## 快速开始

### 1. 初始化数据库

在 MySQL 中按顺序执行 `zuji-backend/sql/` 目录下的文件：

```
1. 02_checkin.sql
2. admin_init.sql
3. favorite_init.sql
4. reservation_init.sql
5. performance-indexes.sql
```

### 2. 启动后端

修改 `zuji-backend/src/main/resources/application.yml`，填入你自己的配置：

```yaml
spring:
  datasource:
    password: 你的MySQL密码
  data:
    redis:
      password: 你的Redis密码（没有则留空）

wx:
  appid: 你的微信小程序AppID
  secret: 你的微信小程序Secret

jwt:
  secret: 任意一段长字符串

amap:
  key: 你的高德地图WebServiceKey

upload:
  base-url: http://你的本机IP:9011
```

然后启动：

```bash
cd zuji-backend
mvn spring-boot:run
```

后端默认运行在 `http://localhost:9011`

### 3. 启动管理后台

```bash
cd zuji-admin
npm install
npm run dev
```

管理后台默认运行在 `http://localhost:3001`

### 4. 运行小程序

1. 用 HBuilderX 打开 `zuji/` 目录
2. 修改 `utils/api.uts` 中的 `BASE_URL` 为你的后端地址
3. 运行 → 运行到小程序模拟器 → 微信开发者工具

---

## 页面预览

### 小程序端

<table>
  <tr>
    <td align="center"><img src="进来的页面.png" width="180"/><br/>欢迎页</td>
    <td align="center"><img src="首页.png" width="180"/><br/>首页</td>
    <td align="center"><img src="地图页面.png" width="180"/><br/>足迹地图</td>
    <td align="center"><img src="全部推荐.png" width="180"/><br/>全部推荐</td>
  </tr>
  <tr>
    <td align="center"><img src="足迹详情页.png" width="180"/><br/>足迹详情</td>
    <td align="center"><img src="我的.png" width="180"/><br/>我的</td>
    <td align="center"><img src="预约页面.png" width="180"/><br/>预约中心</td>
    <td align="center"><img src="预约须知.png" width="180"/><br/>预约须知</td>
  </tr>
  <tr>
    <td align="center"><img src="预约页面的我的.png" width="180"/><br/>预约·我的</td>
    <td align="center"><img src="预约核销.png" width="180"/><br/>核销预约</td>
    <td></td>
    <td></td>
  </tr>
</table>

### 管理后台

<table>
  <tr>
    <td align="center"><img src="打卡审核.png" width="600"/><br/>打卡审核</td>
  </tr>
</table>

---

## 默认账号

后端启动后会自动初始化一个管理员账号：

| 账号 | 密码 |
|---|---|
| admin | admin123 |

> 登录管理后台后请及时修改默认密码。

---

## 注意事项

- 微信小程序真机调试时，后端需要 HTTPS 地址才能正常显示图片，本地开发可使用 [Cloudflare Tunnel](https://developers.cloudflare.com/cloudflare-one/connections/connect-networks/) 临时代理
- 高德地图 Key 需在 [高德开放平台](https://lbs.amap.com) 申请，选择「Web 服务」类型
- 微信 AppID / Secret 需在 [微信公众平台](https://mp.weixin.qq.com) 注册小程序后获取
