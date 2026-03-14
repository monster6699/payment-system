# 支付管理系统

基于 Spring Boot 3 + Vue 3 + Naive UI 的支付系统，支持微信支付 V3 (Native)。

## 技术栈

| 层         | 技术                          |
|-----------|-------------------------------|
| 前端       | Vue3 + Vite + Naive UI + Pinia |
| 后端       | Spring Boot 3 + Java 21       |
| ORM       | MyBatis Plus                   |
| 数据库(开发) | H2 (内存数据库，零配置)         |
| 数据库(生产) | MySQL 8.0                      |
| 缓存       | Redis                          |

## 快速启动

### 1. 启动后端（开发模式，使用 H2 内存数据库）

```bash
cd payment-server
./mvnw spring-boot:run
```

后端启动在 http://localhost:8080，H2 控制台 http://localhost:8080/h2-console

### 2. 启动前端

```bash
cd payment-web
npm install
npm run dev
```

前端启动在 http://localhost:3000，API 自动代理到后端。

### 3. 生产模式（使用 MySQL + Redis）

启动 MySQL 和 Redis：

```bash
docker-compose up -d
```

切换后端到生产模式：

```bash
cd payment-server
./mvnw spring-boot:run -Dspring-boot.run.profiles=prod
```

## 功能说明

- **订单管理**：创建订单、查询订单、取消订单
- **支付流程**：发起支付 → 生成二维码 → 扫码/模拟支付 → 回调更新状态
- **支付日志**：记录所有支付操作日志
- **模拟支付**：开发模式下可一键模拟支付成功（无需真实微信支付）

## API 接口

| 方法   | 路径                          | 说明         |
|--------|-------------------------------|-------------|
| POST   | /api/order/create             | 创建订单     |
| GET    | /api/order/query?orderNo=     | 查询订单     |
| GET    | /api/order/list               | 订单列表     |
| POST   | /api/order/cancel             | 取消订单     |
| POST   | /api/pay/create               | 发起支付     |
| GET    | /api/pay/status?orderNo=      | 支付状态     |
| POST   | /api/pay/mock-callback        | 模拟回调     |
| POST   | /api/pay/callback/wechat      | 微信回调     |
| GET    | /api/log/list                 | 支付日志     |

## 微信支付配置

配置 `application.yml` 中的 `payment.wechat` 节点：

```yaml
payment:
  wechat:
    enabled: true
    app-id: 你的AppID
    mch-id: 你的商户号
    api-v3-key: 你的APIv3密钥
    notify-url: https://你的域名/api/pay/callback/wechat
```
