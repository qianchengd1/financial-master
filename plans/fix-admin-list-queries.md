# 修复管理员后台列表查询缺少 deleted=0 限制的问题

## 问题描述
在管理员后台的多个列表查询接口中，模糊查询（及其他查询条件）没有添加 `deleted=0` 限制，导致查询结果包含已删除的数据。这违反了逻辑删除的设计原则，可能在前端显示已删除的记录，造成数据不一致。

## 影响范围
通过代码分析，以下控制器的列表查询方法缺少 `deleted=0` 条件（CommentController 和 ClientController 已正确添加，无需修改）：

1. **ActivityController** - `GET /api/activity/list`
2. **CouponController** - `GET /api/coupon/list`
3. **FruitController** - `GET /api/fruit/list`
4. **OrderController** - `GET /api/order/list`
5. **NoticeController** - `GET /notice/list`
6. **ScheduleController** - `GET /api/schedule/list`
7. **UserController** - `GET /api/user/list`
8. **RoleController** - `GET /api/role/list`

## 修复方案
在每个列表查询方法中，创建 `QueryWrapper` 或 `LambdaQueryWrapper` 后，立即添加 `wrapper.eq("deleted", 0);` 条件，确保只查询未删除的记录。该条件应放在其他查询条件之前，并位于 `wrapper.orderByDesc` 之前。

## 具体修改步骤

### 对于使用 QueryWrapper 的控制器（ActivityController, CouponController, FruitController, OrderController, UserController, RoleController）

定位到 list 方法中创建 QueryWrapper 的代码行，通常如下：
```java
QueryWrapper<Entity> wrapper = new QueryWrapper<>();
```

在该行之后，添加：
```java
wrapper.eq("deleted", 0);
```

示例（ActivityController）：
```java
// 修改前
Page<Activity> page = new Page<>(current, size);
QueryWrapper<Activity> wrapper = new QueryWrapper<>();
if (type != null) {
    wrapper.eq("type", type);
}
wrapper.orderByDesc("create_time");

// 修改后
Page<Activity> page = new Page<>(current, size);
QueryWrapper<Activity> wrapper = new QueryWrapper<>();
wrapper.eq("deleted", 0); // 新增
if (type != null) {
    wrapper.eq("type", type);
}
wrapper.orderByDesc("create_time");
```

### 对于使用 LambdaQueryWrapper 的控制器（NoticeController）

修改方式类似，但使用字符串字段名：
```java
// 修改前
LambdaQueryWrapper<Notice> wrapper = new LambdaQueryWrapper<>();
wrapper.eq(StringUtils.hasLength(theme),Notice::getTheme,theme);

// 修改后
LambdaQueryWrapper<Notice> wrapper = new LambdaQueryWrapper<>();
wrapper.eq("deleted", 0); // 新增
wrapper.eq(StringUtils.hasLength(theme),Notice::getTheme,theme);
```

## 验证方法
修复后，对每个接口进行测试：
1. 调用列表接口，确认已删除的数据不再出现在结果中。
2. 确保其他查询条件（如模糊查询）仍然正常工作。
3. 检查 SQL 语句是否包含 `deleted = 0` 条件。

## 注意事项
- 所有实体类均应包含 `deleted` 字段（通常为 Integer 或 Boolean 类型），用于逻辑删除。根据现有代码，Comment 和 Fruit 实体已有该字段，其他实体应保持一致。
- 如果某个实体确实没有 `deleted` 字段，则无需添加该条件，但根据项目规范，所有表都应包含此字段。
- 修改时注意保持代码缩进和格式一致。

## 预期结果
所有管理员后台列表查询接口均只返回未删除的数据，确保数据一致性和正确性。