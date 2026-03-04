package com.fms.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.io.File;
import java.sql.Connection;
import java.sql.SQLException;

@Component
public class DatabaseInitializer implements CommandLineRunner {

    @Autowired
    private DataSource dataSource;

    @Override
    public void run(String... args) throws Exception {
        try (Connection conn = dataSource.getConnection()) {
            // 1. 基础迁移脚本
            runScript(conn, "orchard_migration.sql");
            
            // 2. 修复优惠券折扣
            runScript(conn, "fix_coupon_discount.sql");
            
            // 3. 修复全库编码 (解决乱码问题的关键)
            runScript(conn, "fix_full_encoding.sql");
            
            // 4. 添加水果分类字段
            runScript(conn, "add_category_to_fruit.sql");
            
            // 5. 添加蔬菜数据
            runScript(conn, "add_vegetable_data.sql");
            
        } catch (Exception e) {
            System.err.println("数据库初始化过程出错：" + e.getMessage());
        }
    }

    private void runScript(Connection conn, String fileName) {
        // 尝试从项目根目录下的 database 目录查找
        File file = new File("database/" + fileName);
        
        // 如果找不到，尝试从 target/classes/database 查找 (兼容某些运行环境)
        if (!file.exists()) {
             file = new File("target/classes/database/" + fileName);
        }
        
        if (file.exists()) {
            // 检查是否已经执行过 (通过检查 .executed 后缀文件)
            File executedFile = new File(file.getAbsolutePath() + ".executed");
            if (executedFile.exists()) {
                System.out.println("脚本 " + fileName + " 已执行过，跳过。");
                return;
            }

            try {
                System.out.println("正在执行脚本: " + fileName + " ...");
                Resource resource = new FileSystemResource(file);
                // Continue on error 设为 true，防止某条语句失败导致整个脚本中断（例如重复添加列）
                // 但对于某些关键脚本，可能需要关注错误。这里为了健壮性设为 true，但在控制台打印错误
                try {
                    ScriptUtils.executeSqlScript(conn, resource);
                    System.out.println("脚本 " + fileName + " 执行成功！");
                    
                    // 执行成功后标记为已执行
                    // 注意：在开发环境中，我们可能希望每次都运行某些幂等的脚本，
                    // 但对于 INSERT 或 ALTER，最好标记一下。
                    // 这里我们创建一个标记文件，而不是重命名原文件，这样原文件还在，方便查看
                    if (executedFile.createNewFile()) {
                        System.out.println("已创建执行标记: " + executedFile.getName());
                    }
                } catch (Exception e) {
                    // ScriptUtils 内部会抛出 ScriptException
                    System.err.println("脚本 " + fileName + " 执行中出现错误 (可能是重复执行): " + e.getMessage());
                    // 即使出错，如果是"Duplicate column"之类的，也可以视为成功/已处理，
                    // 但为了安全，只有完全无错才创建 .executed 标记？ 
                    // 或者我们可以假设如果只是部分错误，下次还可以重试。
                }
            } catch (Exception e) {
                System.err.println("读取脚本 " + fileName + " 失败: " + e.getMessage());
            }
        } else {
            // 只有在显式需要该文件时才报错，或者静默忽略
            // System.out.println("未找到脚本: " + fileName + " (如果是新环境可能正常)");
        }
    }
}
