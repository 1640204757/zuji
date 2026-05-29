package com.zuji.zuji.generator;



import java.util.Collections;
import java.util.Scanner;

import com.baomidou.mybatisplus.generator.FastAutoGenerator;
import com.baomidou.mybatisplus.generator.config.OutputFile;
import com.baomidou.mybatisplus.generator.engine.FreemarkerTemplateEngine;

public class CodeGenerator {

    /**
     * @Description: mybatis-plus的生成器逆向工程工具
     * @Return: void
     * @Author HY
     * @Date: 2026/5/16 20:40
     */

    public static void main(String[] args) {
        // 1. 数据库连接信息
        String url = "jdbc:mysql://localhost:3306/zuji?useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai";
        String username = "root"; // 替换为你的数据库用户名
        String password = "123456"; // 替换为你的数据库密码

        // 2. 获取项目路径
        String projectPath = System.getProperty("user.dir");

        // 3. 交互式输入模块名和表名
        Scanner scanner = new Scanner(System.in);
        System.out.println("请输入模块名（如果没有，直接回车）：");
        String moduleName = scanner.nextLine();

        System.out.println("请输入表名，多个表名用英文逗号分割：");
        String tablesInput = scanner.nextLine();
        String[] tables = tablesInput.split(",");

        // 4. 父包名配置
        String parentPackage = "com.zuji.zuji.modules";

        // 5. 执行生成
        FastAutoGenerator.create(url, username, password)
                // 全局配置
                .globalConfig(builder -> {
                    builder.author("HY") // 设置作者
                            .outputDir(projectPath + "/src/main/java") // 输出目录
                            .enableSpringdoc() // 开启 SpringDoc (OpenAPI 3) 模式，使用 @Schema 注解
                            .commentDate("yyyy-MM-dd") // 注释日期格式
                            .disableOpenDir(); // 生成后不打开目录
                })

                // 包配置
                .packageConfig(builder -> {
                    builder.parent(parentPackage) // 父包名
                            .entity("entity") // 实体类包名
                            .service("service") // Service 包名
                            .serviceImpl("service.impl") // ServiceImpl 包名
                            .mapper("mapper") // Mapper 包名
                            .controller("controller") // Controller 包名
                            // 配置 mapper xml 的输出路径
                            .pathInfo(Collections.singletonMap(
                                    OutputFile.xml,
                                    projectPath + "/src/main/resources/mapper"
                            ));

                    // 如果输入了模块名，则追加到父包名后面
                    if (!moduleName.isBlank()) {
                        builder.moduleName(moduleName);
                    }
                })

                // 策略配置
                .strategyConfig(builder -> {
                    builder.addInclude(tables) // 设置需要生成的表名
                            .addTablePrefix("t_", "sys_") // 设置过滤表前缀

                            // Entity 配置
                            .entityBuilder()
                            .enableLombok() // 开启 Lombok
                            .enableChainModel() // 开启链式模型
                            .enableTableFieldAnnotation() // 开启生成实体时生成字段注解
                            .idType(com.baomidou.mybatisplus.annotation.IdType.AUTO) // 设置主键生成策略为自增
                            .logicDeleteColumnName("deleted") // 逻辑删除字段名

                            // Mapper 配置
                            .mapperBuilder()
                            .enableMapperAnnotation() // 开启 @Mapper 注解
                            .enableBaseResultMap() // 启用 BaseResultMap 生成

                            // Service 配置
                            .serviceBuilder()
                            .formatServiceFileName("%sService") // 格式化 Service 接口名（去掉默认的 I 前缀）
                            .formatServiceImplFileName("%sServiceImpl") // 格式化 ServiceImpl 类名

                            // Controller 配置
                            .controllerBuilder()
                            .enableRestStyle() // 开启 @RestController
                            .enableHyphenStyle(); // 开启驼峰转连字符
                })

                // 使用 Freemarker 模板引擎
                .templateEngine(new FreemarkerTemplateEngine())

                // 执行生成
                .execute();
    }
}