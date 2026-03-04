# 乡村果园采摘记账系统 - 管理员端架构设计方案

## 一、项目概述

### 1.1 项目背景
乡村果园采摘记账系统旨在构建一个集采摘记录、订单统计、财务记账于一体的数字化果园管理平台，通过信息化手段提升乡村果园的经营管理效率，助力农业数字化转型。

### 1.2 技术栈
- **后端**: Spring Boot 2.7.9 + MyBatis-Plus 3.5.2 + Redis
- **前端**: Vue 3 + Element Plus + Vite
- **数据库**: MySQL 8.0
- **认证**: Token (UUID) + Redis 存储

### 1.3 改造策略
基于现有的 `financial-master` 财务管理系统进行改造，复用已有的基础框架和通用功能。

---

## 二、功能模块映射

### 2.1 现有模块 -> 新系统模块

| 序号 | 现有模块 | 新系统模块 | 改造类型 | 说明 |
|------|----------|------------|----------|------|
| 1 | User 用户管理 | User 用户监控 | 微调 | 增加冻结账号功能 |
| 2 | Role/Menu 角色菜单 | Role/Menu 角色菜单 | 保留 | 权限控制基础功能 |
| 3 | Billin 收入管理 | Income 收入管理 | 重命名 | 果园营业收入 |
| 4 | Billout 支出管理 | Expense 支出管理 | 重命名 | 果园运营支出 |
| 5 | Notice 公告管理 | Activity 活动公告 | 改造 | 采摘活动、限时优惠 |
| 6 | Goal 理财目标 | Fruit 水果配置 | 深度改造 | 水果种类、库存、价格 |
| 7 | Note 备忘录 | Comment 评价管理 | 深度改造 | 用户评价审核 |
| 8 | Card 银行卡 | Coupon 优惠券 | 深度改造 | 优惠券发放管理 |
| 9 | - | Order 订单管理 | 新增 | 预约订单、退款审核 |
| 10 | - | Report 报表分析 | 新增 | 营收报表、成本分析 |
| 11 | - | Orchard 果园信息 | 新增 | 果园基本信息配置 |
| 12 | - | Schedule 预约配置 | 新增 | 可预约日期、名额设置 |

### 2.2 用户角色划分

```
游客（未登录）
├── 浏览果园信息
├── 查看采摘活动
├── 查询可预约日期
└── 注册/登录

会员（注册用户）
├── 采摘预约
├── 支付处理
├── 订单管理
├── 个人信息
├── 体验评价
└── 优惠券查询

管理员（后台操作员）
├── 采摘配置
├── 订单审核
├── 财务记账
├── 用户监控
└── 报表分析
```

---

## 三、数据库设计

### 3.1 保留表（字段微调）

#### x_user 用户表
```sql
ALTER TABLE x_user 
ADD COLUMN `frozen` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否冻结 0-否 1-是',
ADD COLUMN `nickname` VARCHAR(50) NULL COMMENT '昵称',
ADD COLUMN `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间';
```

#### x_role 角色表 - 保留
#### x_menu 菜单表 - 更新菜单数据
#### x_user_role 用户角色关联表 - 保留
#### x_role_menu 角色菜单关联表 - 保留

### 3.2 重命名表（字段微调）

#### billin -> income 收入表
```sql
RENAME TABLE billin TO income;
ALTER TABLE income 
MODIFY COLUMN `theme` VARCHAR(255) COMMENT '收入项目',
ADD COLUMN `order_id` BIGINT NULL COMMENT '关联订单ID',
ADD COLUMN `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间';
```

#### billout -> expense 支出表
```sql
RENAME TABLE billout TO expense;
ALTER TABLE expense 
MODIFY COLUMN `theme` VARCHAR(255) COMMENT '支出项目',
ADD COLUMN `category` VARCHAR(50) COMMENT '支出类别：人工/物料/运输/其他',
ADD COLUMN `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间';
```

### 3.3 深度改造表

#### notice -> activity 活动公告表
```sql
DROP TABLE IF EXISTS activity;
CREATE TABLE activity (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  title VARCHAR(255) NOT NULL COMMENT '活动标题',
  content TEXT COMMENT '活动内容',
  type TINYINT NOT NULL DEFAULT 1 COMMENT '类型 1-公告 2-采摘活动 3-限时优惠',
  start_time DATETIME COMMENT '开始时间',
  end_time DATETIME COMMENT '结束时间',
  discount_rate DECIMAL(3,2) COMMENT '折扣率',
  status TINYINT NOT NULL DEFAULT 1 COMMENT '状态 0-下架 1-上架',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted TINYINT NOT NULL DEFAULT 0 COMMENT '删除标识',
  PRIMARY KEY (id)
) COMMENT='活动公告表';
```

#### goal -> fruit 水果配置表
```sql
DROP TABLE IF EXISTS fruit;
CREATE TABLE fruit (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  name VARCHAR(100) NOT NULL COMMENT '水果名称',
  variety VARCHAR(100) COMMENT '品种',
  price DECIMAL(10,2) NOT NULL COMMENT '采摘单价（元/斤）',
  stock INT NOT NULL DEFAULT 0 COMMENT '可采摘库存（斤）',
  unit VARCHAR(20) DEFAULT '斤' COMMENT '计量单位',
  season VARCHAR(50) COMMENT '采摘季节',
  description TEXT COMMENT '描述',
  image_url VARCHAR(500) COMMENT '图片地址',
  status TINYINT NOT NULL DEFAULT 1 COMMENT '状态 0-下架 1-上架',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted TINYINT NOT NULL DEFAULT 0 COMMENT '删除标识',
  PRIMARY KEY (id)
) COMMENT='水果配置表';
```

#### note -> comment 评价表
```sql
DROP TABLE IF EXISTS comment;
CREATE TABLE comment (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  user_id INT NOT NULL COMMENT '用户ID',
  order_id BIGINT COMMENT '关联订单ID',
  content TEXT NOT NULL COMMENT '评价内容',
  rating TINYINT NOT NULL DEFAULT 5 COMMENT '评分 1-5',
  images VARCHAR(2000) COMMENT '评价图片（JSON数组）',
  status TINYINT NOT NULL DEFAULT 0 COMMENT '状态 0-待审核 1-已通过 2-已拒绝',
  reply TEXT COMMENT '商家回复',
  reply_time DATETIME COMMENT '回复时间',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted TINYINT NOT NULL DEFAULT 0 COMMENT '删除标识',
  PRIMARY KEY (id),
  INDEX idx_user_id (user_id),
  INDEX idx_order_id (order_id)
) COMMENT='评价表';
```

#### card -> coupon 优惠券表
```sql
DROP TABLE IF EXISTS coupon;
CREATE TABLE coupon (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  name VARCHAR(100) NOT NULL COMMENT '优惠券名称',
  type TINYINT NOT NULL DEFAULT 1 COMMENT '类型 1-满减券 2-折扣券 3-免费券',
  amount DECIMAL(10,2) COMMENT '优惠金额（满减券）',
  discount DECIMAL(3,2) COMMENT '折扣率（折扣券）',
  min_order_amount DECIMAL(10,2) DEFAULT 0 COMMENT '最低订单金额',
  total_count INT NOT NULL DEFAULT 0 COMMENT '发放总量',
  used_count INT NOT NULL DEFAULT 0 COMMENT '已使用数量',
  start_time DATETIME NOT NULL COMMENT '生效开始时间',
  end_time DATETIME NOT NULL COMMENT '生效结束时间',
  status TINYINT NOT NULL DEFAULT 1 COMMENT '状态 0-停用 1-启用',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  deleted TINYINT NOT NULL DEFAULT 0 COMMENT '删除标识',
  PRIMARY KEY (id)
) COMMENT='优惠券表';

-- 用户优惠券关联表
DROP TABLE IF EXISTS user_coupon;
CREATE TABLE user_coupon (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  user_id INT NOT NULL COMMENT '用户ID',
  coupon_id BIGINT NOT NULL COMMENT '优惠券ID',
  status TINYINT NOT NULL DEFAULT 0 COMMENT '状态 0-未使用 1-已使用 2-已过期',
  use_time DATETIME COMMENT '使用时间',
  order_id BIGINT COMMENT '使用的订单ID',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '领取时间',
  PRIMARY KEY (id),
  INDEX idx_user_id (user_id),
  INDEX idx_coupon_id (coupon_id)
) COMMENT='用户优惠券表';
```

### 3.4 新增表

#### orchard 果园信息表
```sql
CREATE TABLE orchard (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  name VARCHAR(100) NOT NULL COMMENT '果园名称',
  address VARCHAR(500) COMMENT '详细地址',
  longitude DECIMAL(10,6) COMMENT '经度',
  latitude DECIMAL(10,6) COMMENT '纬度',
  phone VARCHAR(20) COMMENT '联系电话',
  open_time VARCHAR(50) COMMENT '营业时间',
  description TEXT COMMENT '果园介绍',
  images VARCHAR(2000) COMMENT '果园图片（JSON数组）',
  traffic_guide TEXT COMMENT '交通指南',
  notice TEXT COMMENT '温馨提示',
  status TINYINT NOT NULL DEFAULT 1 COMMENT '状态 0-休园 1-营业',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id)
) COMMENT='果园信息表';
```

#### schedule 预约配置表
```sql
CREATE TABLE schedule (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  date DATE NOT NULL COMMENT '日期',
  max_capacity INT NOT NULL DEFAULT 100 COMMENT '最大接待人数',
  booked_count INT NOT NULL DEFAULT 0 COMMENT '已预约人数',
  status TINYINT NOT NULL DEFAULT 1 COMMENT '状态 0-不可预约 1-可预约',
  remark VARCHAR(255) COMMENT '备注',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (id),
  UNIQUE INDEX uk_date (date)
) COMMENT='预约配置表';
```

#### picking_order 采摘订单表
```sql
CREATE TABLE picking_order (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  order_no VARCHAR(32) NOT NULL COMMENT '订单编号',
  user_id INT NOT NULL COMMENT '用户ID',
  picking_date DATE NOT NULL COMMENT '采摘日期',
  persons INT NOT NULL DEFAULT 1 COMMENT '采摘人数',
  contact_name VARCHAR(50) NOT NULL COMMENT '联系人姓名',
  contact_phone VARCHAR(20) NOT NULL COMMENT '联系电话',
  total_amount DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '订单总金额',
  paid_amount DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '实付金额',
  coupon_id BIGINT COMMENT '使用的优惠券ID',
  discount_amount DECIMAL(10,2) DEFAULT 0 COMMENT '优惠金额',
  status TINYINT NOT NULL DEFAULT 0 COMMENT '状态 0-待支付 1-已支付待确认 2-已确认 3-服务完成 4-已取消 5-退款中 6-已退款',
  pay_time DATETIME COMMENT '支付时间',
  pay_method VARCHAR(20) COMMENT '支付方式',
  transaction_id VARCHAR(64) COMMENT '支付流水号',
  confirm_time DATETIME COMMENT '确认时间',
  complete_time DATETIME COMMENT '完成时间',
  cancel_time DATETIME COMMENT '取消时间',
  cancel_reason VARCHAR(255) COMMENT '取消原因',
  refund_time DATETIME COMMENT '退款时间',
  refund_reason VARCHAR(255) COMMENT '退款原因',
  refund_amount DECIMAL(10,2) COMMENT '退款金额',
  remark VARCHAR(500) COMMENT '订单备注',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted TINYINT NOT NULL DEFAULT 0 COMMENT '删除标识',
  PRIMARY KEY (id),
  UNIQUE INDEX uk_order_no (order_no),
  INDEX idx_user_id (user_id),
  INDEX idx_picking_date (picking_date),
  INDEX idx_status (status)
) COMMENT='采摘订单表';
```

#### order_item 订单明细表
```sql
CREATE TABLE order_item (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  order_id BIGINT NOT NULL COMMENT '订单ID',
  fruit_id BIGINT NOT NULL COMMENT '水果ID',
  fruit_name VARCHAR(100) NOT NULL COMMENT '水果名称',
  unit_price DECIMAL(10,2) NOT NULL COMMENT '单价',
  quantity DECIMAL(10,2) NOT NULL COMMENT '数量（斤）',
  amount DECIMAL(10,2) NOT NULL COMMENT '小计金额',
  PRIMARY KEY (id),
  INDEX idx_order_id (order_id)
) COMMENT='订单明细表';
```

---

## 四、系统架构图

### 4.1 整体架构

```mermaid
graph TB
    subgraph Frontend[前端 Vue3 + ElementPlus]
        AdminUI[管理员端]
        MemberUI[会员端/游客端]
    end
    
    subgraph Backend[后端 SpringBoot]
        Controller[Controller层]
        Service[Service层]
        Mapper[Mapper层]
    end
    
    subgraph Storage[数据存储]
        MySQL[(MySQL)]
        Redis[(Redis)]
    end
    
    AdminUI --> Controller
    MemberUI --> Controller
    Controller --> Service
    Service --> Mapper
    Mapper --> MySQL
    Service --> Redis
```

### 4.2 管理员端模块结构

```mermaid
graph LR
    Admin[管理员端]
    
    Admin --> Dashboard[首页看板]
    Admin --> Orchard[果园管理]
    Admin --> Fruit[水果配置]
    Admin --> Schedule[预约配置]
    Admin --> Order[订单管理]
    Admin --> Finance[财务管理]
    Admin --> Activity[活动公告]
    Admin --> Comment[评价管理]
    Admin --> Coupon[优惠券管理]
    Admin --> User[用户监控]
    Admin --> Report[报表分析]
    Admin --> System[系统设置]
    
    Orchard --> OrchardInfo[果园信息]
    
    Fruit --> FruitList[水果列表]
    Fruit --> FruitStock[库存管理]
    Fruit --> FruitPrice[价格设置]
    
    Schedule --> DateConfig[日期配置]
    Schedule --> CapacitySet[名额设置]
    
    Order --> OrderList[订单列表]
    Order --> RefundAudit[退款审核]
    Order --> OrderConfirm[订单确认]
    
    Finance --> Income[收入记录]
    Finance --> Expense[支出记录]
    
    Activity --> ActivityList[活动列表]
    Activity --> Notice[公告管理]
    
    Comment --> CommentAudit[评价审核]
    Comment --> CommentReply[评价回复]
    
    Coupon --> CouponList[优惠券列表]
    Coupon --> CouponIssue[发放记录]
    
    User --> UserList[用户列表]
    User --> UserFreeze[账号冻结]
    
    Report --> RevenueReport[营收报表]
    Report --> CostReport[成本报表]
    Report --> ExportData[数据导出]
    
    System --> RoleMenu[角色菜单]
    System --> AdminUser[管理员]
```

---

## 五、代码改造计划

### 5.1 后端改造清单

| 序号 | 原文件 | 新文件 | 操作 |
|------|--------|--------|------|
| 1 | UserController.java | UserController.java | 增加冻结接口 |
| 2 | BillinController.java | IncomeController.java | 重命名+调整 |
| 3 | BilloutController.java | ExpenseController.java | 重命名+调整 |
| 4 | NoticeController.java | ActivityController.java | 重构 |
| 5 | GoalController.java | FruitController.java | 重构 |
| 6 | NoteController.java | CommentController.java | 重构 |
| 7 | CardController.java | CouponController.java | 重构 |
| 8 | - | OrchardController.java | 新增 |
| 9 | - | ScheduleController.java | 新增 |
| 10 | - | OrderController.java | 新增 |
| 11 | - | ReportController.java | 新增 |

对应的 Entity、Mapper、Service 也需要同步改造。

### 5.2 前端改造清单

| 序号 | 原页面 | 新页面 | 操作 |
|------|--------|--------|------|
| 1 | user/Index.vue | user/Index.vue | 增加冻结功能 |
| 2 | finance/Billin.vue | finance/Income.vue | 重命名+调整 |
| 3 | finance/Billout.vue | finance/Expense.vue | 重命名+调整 |
| 4 | notice/Index.vue | activity/Index.vue | 重构 |
| 5 | goal/Index.vue | fruit/Index.vue | 重构 |
| 6 | goal/Note.vue | comment/Index.vue | 重构 |
| 7 | finance/Card.vue | coupon/Index.vue | 重构 |
| 8 | - | orchard/Index.vue | 新增 |
| 9 | - | schedule/Index.vue | 新增 |
| 10 | - | order/Index.vue | 新增 |
| 11 | - | report/Index.vue | 新增 |
| 12 | - | dashboard/Index.vue | 新增（首页看板）|

### 5.3 菜单配置

```json
{
  "menus": [
    {
      "name": "Dashboard",
      "title": "首页看板",
      "icon": "el-icon-data-analysis",
      "path": "/dashboard"
    },
    {
      "name": "Orchard",
      "title": "果园管理",
      "icon": "el-icon-grape",
      "path": "/orchard"
    },
    {
      "name": "Fruit",
      "title": "水果配置",
      "icon": "el-icon-apple",
      "path": "/fruit"
    },
    {
      "name": "Schedule",
      "title": "预约配置",
      "icon": "el-icon-calendar",
      "path": "/schedule"
    },
    {
      "name": "Order",
      "title": "订单管理",
      "icon": "el-icon-tickets",
      "path": "/order"
    },
    {
      "name": "Finance",
      "title": "财务管理",
      "icon": "el-icon-money",
      "children": [
        { "name": "Income", "title": "收入记录", "path": "/finance/income" },
        { "name": "Expense", "title": "支出记录", "path": "/finance/expense" }
      ]
    },
    {
      "name": "Activity",
      "title": "活动公告",
      "icon": "el-icon-bell",
      "path": "/activity"
    },
    {
      "name": "Comment",
      "title": "评价管理",
      "icon": "el-icon-chat-dot-round",
      "path": "/comment"
    },
    {
      "name": "Coupon",
      "title": "优惠券管理",
      "icon": "el-icon-discount",
      "path": "/coupon"
    },
    {
      "name": "User",
      "title": "用户监控",
      "icon": "el-icon-user",
      "path": "/user"
    },
    {
      "name": "Report",
      "title": "报表分析",
      "icon": "el-icon-document",
      "path": "/report"
    },
    {
      "name": "System",
      "title": "系统设置",
      "icon": "el-icon-setting",
      "children": [
        { "name": "Role", "title": "角色管理", "path": "/system/role" },
        { "name": "Menu", "title": "菜单管理", "path": "/system/menu" }
      ]
    }
  ]
}
```

---

## 六、API接口设计

### 6.1 果园管理接口

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 获取果园信息 | GET | /api/orchard | 获取果园基本信息 |
| 更新果园信息 | PUT | /api/orchard | 更新果园信息 |
| 上传果园图片 | POST | /api/orchard/images | 上传果园图片 |

### 6.2 水果配置接口

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 水果列表 | GET | /api/fruit/list | 分页查询水果列表 |
| 添加水果 | POST | /api/fruit | 添加新水果 |
| 修改水果 | PUT | /api/fruit | 修改水果信息 |
| 删除水果 | DELETE | /api/fruit/{id} | 删除水果 |
| 更新库存 | PUT | /api/fruit/stock | 更新水果库存 |
| 调整价格 | PUT | /api/fruit/price | 调整水果价格 |

### 6.3 预约配置接口

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 预约日期列表 | GET | /api/schedule/list | 查询预约配置列表 |
| 添加日期配置 | POST | /api/schedule | 添加可预约日期 |
| 修改日期配置 | PUT | /api/schedule | 修改日期配置 |
| 设置不可预约 | PUT | /api/schedule/disable | 设置日期不可预约 |
| 批量设置 | POST | /api/schedule/batch | 批量设置预约配置 |

### 6.4 订单管理接口

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 订单列表 | GET | /api/order/list | 分页查询订单 |
| 订单详情 | GET | /api/order/{id} | 获取订单详情 |
| 确认订单 | PUT | /api/order/{id}/confirm | 确认订单 |
| 完成订单 | PUT | /api/order/{id}/complete | 完成订单 |
| 审核退款 | PUT | /api/order/{id}/refund | 审核退款申请 |
| 取消订单 | PUT | /api/order/{id}/cancel | 取消订单 |

### 6.5 财务管理接口

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 收入列表 | GET | /api/income/list | 分页查询收入 |
| 添加收入 | POST | /api/income | 添加收入记录 |
| 修改收入 | PUT | /api/income | 修改收入记录 |
| 删除收入 | DELETE | /api/income/{id} | 删除收入记录 |
| 支出列表 | GET | /api/expense/list | 分页查询支出 |
| 添加支出 | POST | /api/expense | 添加支出记录 |
| 修改支出 | PUT | /api/expense | 修改支出记录 |
| 删除支出 | DELETE | /api/expense/{id} | 删除支出记录 |

### 6.6 活动公告接口

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 活动列表 | GET | /api/activity/list | 分页查询活动 |
| 添加活动 | POST | /api/activity | 添加活动 |
| 修改活动 | PUT | /api/activity | 修改活动 |
| 删除活动 | DELETE | /api/activity/{id} | 删除活动 |
| 上架/下架 | PUT | /api/activity/{id}/status | 修改活动状态 |

### 6.7 评价管理接口

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 评价列表 | GET | /api/comment/list | 分页查询评价 |
| 审核评价 | PUT | /api/comment/{id}/audit | 审核评价 |
| 回复评价 | PUT | /api/comment/{id}/reply | 回复评价 |
| 删除评价 | DELETE | /api/comment/{id} | 删除评价 |

### 6.8 优惠券管理接口

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 优惠券列表 | GET | /api/coupon/list | 分页查询优惠券 |
| 添加优惠券 | POST | /api/coupon | 添加优惠券 |
| 修改优惠券 | PUT | /api/coupon | 修改优惠券 |
| 删除优惠券 | DELETE | /api/coupon/{id} | 删除优惠券 |
| 启用/停用 | PUT | /api/coupon/{id}/status | 修改优惠券状态 |

### 6.9 用户监控接口

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 用户列表 | GET | /api/user/list | 分页查询用户 |
| 冻结账号 | PUT | /api/user/{id}/freeze | 冻结账号 |
| 解冻账号 | PUT | /api/user/{id}/unfreeze | 解冻账号 |
| 删除用户 | DELETE | /api/user/{id} | 删除用户 |
| 修改用户 | PUT | /api/user | 修改用户信息 |

### 6.10 报表分析接口

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 营收统计 | GET | /api/report/revenue | 营收统计数据 |
| 成本统计 | GET | /api/report/cost | 成本统计数据 |
| 订单统计 | GET | /api/report/order | 订单统计数据 |
| 导出Excel | GET | /api/report/export | 导出Excel报表 |

### 6.11 首页看板接口

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 看板数据 | GET | /api/dashboard | 获取首页看板数据 |
| 今日数据 | GET | /api/dashboard/today | 今日统计数据 |
| 趋势数据 | GET | /api/dashboard/trend | 趋势分析数据 |

---

## 七、首页看板设计

### 7.1 看板布局

```
┌─────────────────────────────────────────────────────────────┐
│  乡村果园采摘记账系统 - 管理员端                              │
├─────────────────────────────────────────────────────────────┤
│  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐       │
│  │今日订单数│ │今日营收  │ │待确认订单│ │待审核退款│       │
│  │   128    │ │ ¥12,580  │ │    15    │ │    3     │       │
│  └──────────┘ └──────────┘ └──────────┘ └──────────┘       │
├─────────────────────────────────────────────────────────────┤
│  ┌─────────────────────────────────────────────────────┐   │
│  │  营收趋势图（近7天）                                  │   │
│  │  [折线图]                                            │   │
│  └─────────────────────────────────────────────────────┘   │
├─────────────────────────────────────────────────────────────┤
│  ┌──────────────────────┐ ┌──────────────────────────────┐ │
│  │  水果销量排行         │ │  待处理订单                  │ │
│  │  [柱状图]             │ │  [表格列表]                  │ │
│  └──────────────────────┘ └──────────────────────────────┘ │
├─────────────────────────────────────────────────────────────┤
│  ┌──────────────────────┐ ┌──────────────────────────────┐ │
│  │  最新评价             │ │  近期活动                    │ │
│  │  [列表]               │ │  [列表]                      │ │
│  └──────────────────────┘ └──────────────────────────────┘ │
└─────────────────────────────────────────────────────────────┘
```

### 7.2 看板数据结构

```json
{
  "today": {
    "orderCount": 128,
    "revenue": 12580.00,
    "pendingConfirm": 15,
    "pendingRefund": 3
  },
  "trend": {
    "dates": ["2026-02-18", "2026-02-19", "2026-02-20", "2026-02-21", "2026-02-22", "2026-02-23", "2026-02-24"],
    "revenue": [8500, 9200, 7800, 10500, 11200, 9800, 12580],
    "orderCount": [85, 92, 78, 105, 112, 98, 128]
  },
  "fruitRank": [
    {"name": "草莓", "quantity": 520.5, "amount": 15615.00},
    {"name": "樱桃", "quantity": 380.2, "amount": 22812.00},
    {"name": "葡萄", "quantity": 295.8, "amount": 8874.00}
  ],
  "pendingOrders": [
    {"id": 1, "orderNo": "PO20260224001", "userName": "张三", "pickingDate": "2026-02-25", "amount": 280.00},
    {"id": 2, "orderNo": "PO20260224002", "userName": "李四", "pickingDate": "2026-02-25", "amount": 350.00}
  ],
  "recentComments": [
    {"id": 1, "userName": "王五", "content": "果园环境很好，水果很新鲜！", "rating": 5, "status": 0},
    {"id": 2, "userName": "赵六", "content": "服务态度不错，下次还会来。", "rating": 4, "status": 0}
  ],
  "recentActivities": [
    {"id": 1, "title": "春季采摘节", "type": 2, "status": 1, "startTime": "2026-03-01"},
    {"id": 2, "title": "会员专享8折优惠", "type": 3, "status": 1, "startTime": "2026-02-20"}
  ]
}
```

---

## 八、实施步骤

### 第一阶段：数据库改造

#### 1.1 数据库备份
```sql
-- 备份现有数据库
mysqldump -u root -p financial > financial_backup_$(date +%Y%m%d).sql
```

#### 1.2 表结构变更
- 保留表：x_user（添加字段）、x_role、x_menu、x_user_role、x_role_menu
- 重命名表：billin → income、billout → expense
- 深度改造表：notice → activity、goal → fruit、note → comment、card → coupon
- 新增表：orchard、schedule、picking_order、order_item、user_coupon

#### 1.3 菜单配置更新
- 更新 x_menu 表中的菜单数据
- 配置新的菜单结构和路由

#### 1.4 初始化数据
- 插入果园基础信息
- 插入示例水果数据
- 插入示例活动数据

### 第二阶段：后端改造

#### 2.1 实体类改造
- 修改现有实体类：User、Income、Expense、Activity、Fruit、Comment、Coupon
- 新增实体类：Orchard、Schedule、PickingOrder、OrderItem、UserCoupon、Dashboard

#### 2.2 数据访问层改造
- 修改现有 Mapper：UserMapper、IncomeMapper、ExpenseMapper 等
- 新增 Mapper：OrchardMapper、ScheduleMapper、OrderMapper、ReportMapper、DashboardMapper

#### 2.3 业务逻辑层改造
- 修改现有 Service：UserService、IncomeService、ExpenseService 等
- 新增 Service：OrchardService、ScheduleService、OrderService、ReportService、DashboardService

#### 2.4 控制器层改造
- 修改现有 Controller：UserController、IncomeController、ExpenseController 等
- 新增 Controller：OrchardController、ScheduleController、OrderController、ReportController、DashboardController

#### 2.5 新增功能模块
- 首页看板数据统计
- 订单状态流转
- 评价审核流程
- 报表数据导出

### 第三阶段：前端改造

#### 3.1 路由配置
- 更新 router/index.js
- 配置新的路由路径和组件

#### 3.2 API接口
- 修改现有 API：user.js、billin.js、billout.js 等
- 新增 API：orchard.js、fruit.js、schedule.js、order.js、report.js、dashboard.js

#### 3.3 页面组件改造
- 修改现有页面：user/Index.vue、finance/Billin.vue 等
- 重构页面：activity/Index.vue、fruit/Index.vue、comment/Index.vue、coupon/Index.vue

#### 3.4 新增页面
- dashboard/Index.vue（首页看板）
- orchard/Index.vue（果园管理）
- schedule/Index.vue（预约配置）
- order/Index.vue（订单管理）
- report/Index.vue（报表分析）

#### 3.5 菜单布局调整
- 更新侧边栏菜单结构
- 调整页面布局和样式

### 第四阶段：功能测试

#### 4.1 单元测试
- Service 层业务逻辑测试
- Mapper 层数据访问测试

#### 4.2 接口测试
- Controller 层接口测试
- 前后端联调测试

#### 4.3 集成测试
- 完整业务流程测试
- 订单流程测试
- 支付流程测试

#### 4.4 用户验收测试
- 功能完整性测试
- 用户体验测试
- 性能测试

---

## 九、风险评估

| 风险项 | 风险等级 | 应对措施 |
|--------|----------|----------|
| 数据库改造导致数据丢失 | 高 | 改造前完整备份，分步执行，每步验证 |
| 接口变更导致前后端不匹配 | 中 | 前后端同步开发，保持沟通，使用接口文档 |
| 新增功能开发周期长 | 中 | 优先改造核心功能，迭代开发，分阶段交付 |
| 性能问题 | 低 | 优化SQL查询，添加索引，使用缓存 |
| 用户体验不一致 | 低 | 统一UI设计规范，使用Element Plus组件库 |
| 支付功能集成复杂 | 中 | 先实现基础支付流程，后续对接第三方支付 |

---

## 十、总结

本方案基于现有的 `financial-master` 系统进行改造，通过模块映射和数据库重构，可以高效地实现"乡村果园采摘记账系统"管理员端的功能需求。

### 10.1 改造优势
- 复用已验证的技术框架和基础功能
- 减少约 60% 的开发工作量
- 保持代码风格一致性
- 降低系统维护成本

### 10.2 核心功能
- 果园信息管理
- 水果配置与库存管理
- 预约日期配置
- 订单管理与审核
- 财务记账管理
- 活动公告发布
- 评价审核与回复
- 优惠券管理
- 用户监控
- 报表分析与导出
- 首页数据看板

### 10.3 技术亮点
- 前后端分离架构
- RESTful API 设计
- Token + Redis 认证
- MyBatis-Plus 快速开发
- Element Plus 现代化UI组件
- 响应式设计，支持多端访问

### 10.4 后续扩展
- 对接第三方支付（微信支付、支付宝）
- 对接短信通知服务
- 对接地图服务（果园导航）
- 开发会员端/游客端小程序
- 数据可视化大屏
- 智能推荐系统
