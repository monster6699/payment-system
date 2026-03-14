# 支付系统开发级文档（AI Prompt 版本）

## 1 项目概述

开发一套独立支付系统，支持 **微信支付 V3**。

主要功能：

-   创建订单
-   发起支付
-   支付回调
-   订单状态管理
-   支付日志
-   本地调试（内网穿透）

技术栈：

前端：Vue3 + Naive UI（绿色主题）\
后端：SpringBoot3 + Java21 + MyBatis\
数据库：MySQL\
缓存：Redis

------------------------------------------------------------------------

# 2 系统架构

    Browser
       │
    Vue3 + NaiveUI
       │
    Nginx
       │
    SpringBoot Payment Service
       │
    MySQL + Redis

系统模块：

1 订单模块\
2 支付模块\
3 微信支付模块\
4 回调模块\
5 支付日志模块

------------------------------------------------------------------------

# 3 前端设计

技术：

-   Vue3
-   Vite
-   Naive UI
-   Axios
-   Pinia

UI主题：

主色：绿色\
风格：简洁后台管理系统

页面：

1 订单列表 2 订单详情 3 支付二维码页 4 支付结果页 5 支付日志页

------------------------------------------------------------------------

# 4 后端项目结构

    payment-server
     ├─ controller
     │    ├─ OrderController
     │    ├─ PayController
     │    └─ CallbackController
     │
     ├─ service
     │    ├─ OrderService
     │    ├─ PayService
     │    └─ WechatPayService
     │
     ├─ mapper
     │    ├─ OrderMapper
     │    └─ PayMapper
     │
     ├─ entity
     │    ├─ PayOrder
     │    └─ PayTransaction
     │
     ├─ config
     │    ├─ WechatPayConfig
     │    └─ MybatisConfig
     │
     └─ util
          ├─ SignUtil
          └─ HttpUtil

------------------------------------------------------------------------

# 5 数据库设计

## pay_order

  字段         类型       说明
------------ ---------- ----------
  id           bigint     主键
  order_no     varchar    订单号
  title        varchar    商品标题
  amount       decimal    金额
  status       varchar    状态
  user_id      bigint     用户ID
  created_at   datetime   创建时间
  paid_at      datetime   支付时间

## pay_transaction

  字段             类型       说明
---------------- ---------- ------------
  id               bigint     主键
  order_no         varchar    订单号
  pay_type         varchar    支付类型
  transaction_id   varchar    微信交易号
  status           varchar    支付状态
  amount           decimal    金额
  created_at       datetime   创建时间

## pay_log

  字段         类型       说明
------------ ---------- ----------
  id           bigint     主键
  type         varchar    日志类型
  request      text       请求内容
  response     text       响应内容
  created_at   datetime   时间

------------------------------------------------------------------------

# 6 API接口设计

## 创建订单

    POST /api/order/create

## 创建支付

    POST /api/pay/create

## 查询订单

    GET /api/order/query

## 查询支付状态

    GET /api/pay/status

## 微信支付回调

    POST /api/pay/callback/wechat

------------------------------------------------------------------------

# 7 微信支付流程

    创建订单
       ↓
    调用微信统一下单
       ↓
    返回二维码URL
       ↓
    用户扫码支付
       ↓
    微信回调
       ↓
    更新订单状态

使用接口

    /v3/pay/transactions/native

------------------------------------------------------------------------

# 8 内网穿透调试

微信支付回调必须是 **公网地址**。

开发阶段可以使用 **natapp** 进行内网穿透。

## 安装 natapp

下载客户端：

https://natapp.cn

启动示例：

    natapp -authtoken=你的token

启动后会生成公网地址，例如：

    https://abc123.natapp.cn

将回调地址配置为：

    https://abc123.natapp.cn/api/pay/callback/wechat

------------------------------------------------------------------------

# 9 安全设计

安全策略：

1 微信签名验证 2 订单金额校验 3 防止重复支付 4 回调幂等处理 5 日志审计

------------------------------------------------------------------------

# 10 AI代码生成Prompt

    你是一个资深Java后端工程师。
    
    技术栈：
    SpringBoot3
    Java21
    MyBatis plus
    MySQL
    
    任务：
    实现一个支付系统，包括：
    
    1 创建订单
    2 微信支付Native下单
    3 微信回调处理
    4 更新订单状态
    5 记录支付日志
    
    要求：
    
    - Controller + Service + Mapper结构
    - REST API风格
    - 返回统一JSON结构
    - 代码可运行
