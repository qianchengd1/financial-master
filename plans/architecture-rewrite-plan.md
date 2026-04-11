# 代码架构重构计划

## 问题概述
当前项目存在严重的架构问题：Controller层承担了过多的业务逻辑，违反了MVC分层架构原则。Service层过于简单，仅作为MyBatis-Plus的包装层，没有实现真正的业务逻辑封装。

## 重构目标
- 将业务逻辑从Controller层迁移到Service层
- 保持Controller层仅负责请求接收和响应返回
- 提高代码可维护性、可测试性和可扩展性
- 遵循单一职责原则

## 重构方案

### 1. Controller层重构原则
- 仅保留请求映射、参数校验和响应封装
- 移除所有业务逻辑、查询条件构建、数据处理代码
- 所有业务操作通过调用Service层方法完成

### 2. Service层重构方案

#### 2.1 用户服务重构

**原问题**：`UserController.java` 中的 `getUserList` 方法包含复杂的查询条件构建和角色信息处理

**重构方案**：

```java
// 新增 Service 方法
public interface IUserService {
    // 原有方法保持不变
    
    // 新增业务方法
    Page<User> getUserList(String username, String phone, Long pageNo, Long pageSize);
    
    // 角色信息处理方法
    List<String> getRoleNamesByUserId(Long userId);
}

// 实现类
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements IUserService {
    
    @Override
    public Page<User> getUserList(String username, String phone, Long pageNo, Long pageSize) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getDeleted, 0);
        wrapper.like(StringUtils.hasLength(username), User::getUsername, username);
        wrapper.like(StringUtils.hasLength(phone), User::getPhone, phone);
        wrapper.orderByDesc(User::getId);
        
        Page<User> page = new Page<>(pageNo, pageSize);
        this.page(page, wrapper);
        
        // 为每个用户添加角色信息
        List<User> records = page.getRecords();
        for (User user : records) {
            List<String> roleList = getRoleNamesByUserId(user.getId());
            user.setRoles(roleList);
        }
        
        return page;
    }
    
    @Override
    public List<String> getRoleNamesByUserId(Long userId) {
        return ((UserMapper) this.baseMapper).getRoleNameByUserId(userId);
    }
}
```

**Controller层重构后**：

```java
@GetMapping("/list")
public Result<Map<String,Object>> getUserList(
        @RequestParam(value="username", required = false) String username,
        @RequestParam(value = "phone", required = false) String phone,
        @RequestParam(value = "pageNo") Long pageNo,
        @RequestParam(value = "pageSize") Long pageSize) {
    
    Page<User> page = userService.getUserList(username, phone, pageNo, pageSize);
    
    Map<String,Object> data = new HashMap<>();
    data.put("total", page.getTotal());
    data.put("rows", page.getRecords());
    
    return Result.success(data);
}
```

#### 2.2 水果服务重构

**原问题**：`FruitController.java` 中的 `list` 方法包含查询条件构建，`updateStock` 和 `updatePrice` 方法包含业务逻辑

**重构方案**：

```java
// 新增 Service 方法
public interface IFruitService {
    // 原有方法保持不变
    
    // 新增业务方法
    Page<Fruit> getFruitList(String name, Integer status, Integer current, Integer size);
    
    // 库存更新业务逻辑
    boolean updateStock(Long id, Integer stock);
    
    // 价格调整业务逻辑
    boolean updatePrice(Long id, BigDecimal price);
}

// 实现类
@Service
public class FruitServiceImpl extends ServiceImpl<FruitMapper, Fruit> implements IFruitService {
    
    @Override
    public Page<Fruit> getFruitList(String name, Integer status, Integer current, Integer size) {
        Page<Fruit> page = new Page<>(current, size);
        QueryWrapper<Fruit> wrapper = new QueryWrapper<>();
        wrapper.eq("deleted", 0);
        
        if (name != null && !name.isEmpty()) {
            wrapper.like("name", name);
        }
        
        if (status != null) {
            wrapper.eq("status", status);
        }
        
        wrapper.orderByDesc("create_time");
        
        return this.page(page, wrapper);
    }
    
    @Override
    @Transactional
    public boolean updateStock(Long id, Integer stock) {
        Fruit existFruit = this.getById(id);
        if (existFruit == null) {
            return false;
        }
        
        existFruit.setStock(stock);
        existFruit.setUpdateTime(LocalDateTime.now());
        
        return this.updateById(existFruit);
    }
    
    @Override
    @Transactional
    public boolean updatePrice(Long id, BigDecimal price) {
        Fruit existFruit = this.getById(id);
        if (existFruit == null) {
            return false;
        }
        
        existFruit.setPrice(price);
        existFruit.setUpdateTime(LocalDateTime.now());
        
        return this.updateById(existFruit);
    }
}
```

**Controller层重构后**：

```java
@GetMapping("/list")
public Result<Page<Fruit>> list(
        @RequestParam(defaultValue = "1") Integer current,
        @RequestParam(defaultValue = "10") Integer size,
        @RequestParam(required = false) String name,
        @RequestParam(required = false) Integer status) {
    
    Page<Fruit> result = fruitService.getFruitList(name, status, current, size);
    return Result.success(result);
}

@PutMapping("/stock")
public Result<String> updateStock(@RequestBody Fruit fruit) {
    boolean success = fruitService.updateStock(fruit.getId(), fruit.getStock());
    return success ? Result.success("更新成功") : Result.fail("更新失败");
}

@PutMapping("/price")
public Result<String> updatePrice(@RequestBody Fruit fruit) {
    boolean success = fruitService.updatePrice(fruit.getId(), fruit.getPrice());
    return success ? Result.success("更新成功") : Result.fail("更新失败");
}
```

#### 2.3 订单服务重构

**原问题**：`OrderController.java` 中的 `confirm`、`complete`、`refund`、`cancel` 方法包含复杂的业务状态流转逻辑

**重构方案**：

```java
// 新增 Service 方法
public interface IPickingOrderService {
    // 原有方法保持不变
    
    // 新增业务方法
    boolean confirmOrder(Long id);
    boolean completeOrder(Long id);
    boolean refundOrder(Long id, BigDecimal refundAmount, String refundReason);
    boolean cancelOrder(Long id, String cancelReason);
}

// 实现类
@Service
public class PickingOrderServiceImpl extends ServiceImpl<PickingOrderMapper, PickingOrder> implements IPickingOrderService {
    
    @Override
    @Transactional
    public boolean confirmOrder(Long id) {
        PickingOrder order = this.getById(id);
        if (order == null) {
            return false;
        }
        
        // 状态 0-待支付 1-已支付待确认 2-已确认 3-服务完成 4-已取消 5-退款中 6-已退款
        if (order.getStatus() != 1) {
            return false;
        }
        
        order.setStatus(2);
        order.setConfirmTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        
        return this.updateById(order);
    }
    
    @Override
    @Transactional
    public boolean completeOrder(Long id) {
        PickingOrder order = this.getById(id);
        if (order == null) {
            return false;
        }
        
        if (order.getStatus() != 2) {
            return false;
        }
        
        order.setStatus(3);
        order.setCompleteTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        
        return this.updateById(order);
    }
    
    @Override
    @Transactional
    public boolean refundOrder(Long id, BigDecimal refundAmount, String refundReason) {
        PickingOrder order = this.getById(id);
        if (order == null) {
            return false;
        }
        
        if (order.getStatus() != 5) {
            return false;
        }
        
        order.setStatus(6);
        order.setRefundTime(LocalDateTime.now());
        order.setRefundAmount(refundAmount);
        order.setRefundReason(refundReason);
        order.setUpdateTime(LocalDateTime.now());
        
        return this.updateById(order);
    }
    
    @Override
    @Transactional
    public boolean cancelOrder(Long id, String cancelReason) {
        PickingOrder order = this.getById(id);
        if (order == null) {
            return false;
        }
        
        if (order.getStatus() != 0 && order.getStatus() != 1) {
            return false;
        }
        
        order.setStatus(4);
        order.setCancelTime(LocalDateTime.now());
        order.setCancelReason(cancelReason);
        order.setUpdateTime(LocalDateTime.now());
        
        return this.updateById(order);
    }
}
```

**Controller层重构后**：

```java
@PutMapping("/{id}/confirm")
public Result<String> confirm(@PathVariable Long id) {
    boolean success = orderService.confirmOrder(id);
    return success ? Result.success("确认成功") : Result.fail("确认失败");
}

@PutMapping("/{id}/complete")
public Result<String> complete(@PathVariable Long id) {
    boolean success = orderService.completeOrder(id);
    return success ? Result.success("完成成功") : Result.fail("完成失败");
}

@PutMapping("/{id}/refund")
public Result<String> refund(@PathVariable Long id, @RequestBody PickingOrder refundOrder) {
    boolean success = orderService.refundOrder(id, refundOrder.getRefundAmount(), refundOrder.getRefundReason());
    return success ? Result.success("退款成功") : Result.fail("退款失败");
}

@PutMapping("/{id}/cancel")
public Result<String> cancel(@PathVariable Long id, @RequestBody PickingOrder cancelOrder) {
    boolean success = orderService.cancelOrder(id, cancelOrder.getCancelReason());
    return success ? Result.success("取消成功") : Result.fail("取消失败");
}
```

### 3. 统计与报表服务重构

**原问题**：`DashboardController` 和 `ReportController` 中包含大量统计计算逻辑

**重构方案**：

```java
// 新增统计服务
public interface IDashboardService {
    Map<String, Object> getStats();
    List<Map<String, Object>> getWeeklyTrend();
    List<Map<String, Object>> getFruitRanking();
    List<PickingOrder> getRecentOrders();
    List<Comment> getRecentComments();
}

public interface IReportService {
    Map<String, Object> getRevenueStats(int days);
    Map<String, Object> getOrderStats(int days);
}

// 实现类
@Service
public class DashboardServiceImpl implements IDashboardService {
    
    @Autowired
    private IPickingOrderService orderService;
    
    @Autowired
    private IUserService userService;
    
    @Autowired
    private ICommentService commentService;
    
    @Override
    public Map<String, Object> getStats() {
        Map<String, Object> result = new HashMap<>();
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        
        // 1. 今日订单数
        long todayOrders = orderService.count(new QueryWrapper<PickingOrder>()
                .eq("deleted", 0)
                .apply("DATE(create_time) = {0}", today));
        result.put("todayOrders", todayOrders);
        
        // 2. 今日收入
        List<PickingOrder> todayPaidOrders = orderService.list(new QueryWrapper<PickingOrder>()
                .eq("deleted", 0)
                .apply("DATE(create_time) = {0}", today)
                .ge("status", 1));
        
        BigDecimal todayIncome = todayPaidOrders.stream()
                .map(PickingOrder::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        result.put("todayIncome", todayIncome);
        
        // 3. 累计访客
        long totalUsers = userService.count();
        result.put("todayVisitors", totalUsers);
        
        // 4. 待处理订单
        long pendingOrders = orderService.count(new QueryWrapper<PickingOrder>()
                .eq("status", 0));
        result.put("pendingOrders", pendingOrders);
        
        return result;
    }
    
    // 其他方法类似实现
}
```

## 重构收益

1. **可维护性**：业务逻辑集中，修改一处即可影响所有调用
2. **可测试性**：Service层可以独立单元测试，无需启动Web容器
3. **可扩展性**：新增功能只需扩展Service层，不影响Controller
4. **代码复用**：多个Controller可以复用同一个Service方法
5. **团队协作**：前端和后端开发可以并行工作，接口定义清晰

## 实施步骤
1. 为每个Controller创建对应的Service方法
2. 将Controller中的业务逻辑迁移到Service层
3. 重构Controller，仅保留请求响应逻辑
4. 编写单元测试验证Service层功能
5. 进行集成测试确保系统正常运行
6. 部署到测试环境验证

> **注意**：重构过程中需要保持API接口不变，确保前端调用不受影响。