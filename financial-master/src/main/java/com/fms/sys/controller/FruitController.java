package com.fms.sys.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fms.common.vo.Result;
import com.fms.sys.entity.Fruit;
import com.fms.sys.service.IFruitService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/fruit")
public class FruitController {

    @Autowired
    private IFruitService fruitService;

    /**
     * 水果列表（分页）
     */
    @GetMapping("/list")
    public Result<Page<Fruit>> list(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String name,
            // 👇 只改这一行！！！
            @RequestParam(required = false) Integer status
    ) {
        Page<Fruit> page = new Page<>(current, size);
        QueryWrapper<Fruit> wrapper = new QueryWrapper<>();
        wrapper.eq("deleted", 0);

        if (name != null && !name.isEmpty()) {
            wrapper.like("name", name);
        }


        // 👇 这里判断也改一下（null代表不传，0/1正常生效）
        if (status != null) {
            wrapper.eq("status", status);
        }

        wrapper.orderByDesc("create_time");
        Page<Fruit> result = fruitService.page(page, wrapper);
        return Result.success(result);
    }

    /**
     * 添加水果
     */
    @PostMapping
    public Result<String> add(@RequestBody Fruit fruit) {
        fruit.setCreateTime(LocalDateTime.now());
        fruit.setUpdateTime(LocalDateTime.now());
        fruit.setDeleted(0);
        boolean success = fruitService.save(fruit);
        return success ? Result.success("添加成功") : Result.fail("添加失败");
    }

    /**
     * 修改水果
     */
    @PutMapping
    public Result<String> update(@RequestBody Fruit fruit) {
        fruit.setUpdateTime(LocalDateTime.now());
        boolean success = fruitService.updateById(fruit);
        return success ? Result.success("修改成功") : Result.fail("修改失败");
    }

    /**
     * 删除水果
     */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        boolean success = fruitService.removeById(id);
        return success ? Result.success("删除成功") : Result.fail("删除失败");
    }

    /**
     * 更新库存
     */
    @PutMapping("/stock")
    public Result<String> updateStock(@RequestBody Fruit fruit) {
        Fruit existFruit = fruitService.getById(fruit.getId());
        if (existFruit == null) {
            return Result.fail("水果不存在");
        }
        existFruit.setStock(fruit.getStock());
        existFruit.setUpdateTime(LocalDateTime.now());
        boolean success = fruitService.updateById(existFruit);
        return success ? Result.success("更新成功") : Result.fail("更新失败");
    }

    /**
     * 调整价格
     */
    @PutMapping("/price")
    public Result<String> updatePrice(@RequestBody Fruit fruit) {
        Fruit existFruit = fruitService.getById(fruit.getId());
        if (existFruit == null) {
            return Result.fail("水果不存在");
        }
        existFruit.setPrice(fruit.getPrice());
        existFruit.setUpdateTime(LocalDateTime.now());
        boolean success = fruitService.updateById(existFruit);
        return success ? Result.success("更新成功") : Result.fail("更新失败");
    }
    
    /**
     * 根据ID获取水果详情
     */
    @GetMapping("/{id}")
    public Result<Fruit> getFruitById(@PathVariable Long id) {
        Fruit fruit = fruitService.getById(id);
        if (fruit == null) {
            return Result.fail("水果不存在");
        }
        return Result.success(fruit);
    }
}
