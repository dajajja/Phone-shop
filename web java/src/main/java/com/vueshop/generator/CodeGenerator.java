package com.vueshop.generator;

import com.baomidou.mybatisplus.generator.FastAutoGenerator;
import com.baomidou.mybatisplus.generator.config.OutputFile;
import com.baomidou.mybatisplus.generator.engine.FreemarkerTemplateEngine;

import java.util.Collections;

/**
 * MyBatis-Plus 代码生成器。
 *
 * <p>用法：在 IDEA 中直接运行 {@link #main(String[])}，或 {@code java -cp ... com.vueshop.generator.CodeGenerator}。</p>
 *
 * <p><b>输出目录默认是 {@code generator/output}，不会覆盖现有手写代码。</b>
 * 原因：entity / mapper / service / controller 都已有手写实现，
 * 直接生成到 {@code src/main/java} 会覆盖掉带业务逻辑的文件
 * （例如 {@code User.password} 上的 {@code @JsonIgnore}、各个 ServiceImpl 里的业务代码）。
 * 生成后按需拷贝即可；确实要原地覆盖时，把 {@link #OUTPUT_DIR} 改成 {@code PROJECT_DIR + "/src/main/java"}。</p>
 *
 * <p>生成结果与现有代码的两处差异，拷贝时需注意：</p>
 * <ul>
 *   <li>{@code user} 表生成的实体注解是 {@code @TableName("user")}，现有 {@code User} 用的是
 *       {@code @TableName("`user`")}（反引号避免关键字冲突），需要手动改回。</li>
 *   <li>{@code orders} 表生成的实体类名是 {@code Orders}，现有实体叫 {@code Order}。</li>
 * </ul>
 */
public class CodeGenerator {

    /** 数据库连接，与 application.yml 保持一致 */
    private static final String URL =
            "jdbc:mysql://localhost:3306/vueshop?serverTimezone=GMT%2B8&useUnicode=true&characterEncoding=utf8&useSSL=false&allowPublicKeyRetrieval=true";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "Lai15917522542";

    /** 项目根目录（IDEA 运行时 user.dir 即项目根目录） */
    private static final String PROJECT_DIR = System.getProperty("user.dir");

    /** 生成输出目录：独立目录，避免覆盖手写代码 */
    private static final String OUTPUT_DIR = PROJECT_DIR + "/generator/output";

    /** 父包名，与现有代码保持一致 */
    private static final String PARENT_PACKAGE = "com.vueshop";

    /** 需要生成的表；不写则生成库中全部表 */
    private static final String[] TABLES = {
            "user", "category", "product", "cart", "address", "orders", "order_item"
    };

    public static void main(String[] args) {
        FastAutoGenerator.create(URL, USERNAME, PASSWORD)
                // ---------- 全局配置 ----------
                .globalConfig(builder -> builder
                        .author("vueshop")
                        .outputDir(OUTPUT_DIR)
                        .commentDate("yyyy-MM-dd")
                        .disableOpenDir()          // 生成完不自动弹出文件夹
                )
                // ---------- 包配置 ----------
                .packageConfig(builder -> builder
                        .parent(PARENT_PACKAGE)
                        .entity("entity")
                        .mapper("mapper")
                        .service("service")
                        .serviceImpl("service.impl")
                        .controller("controller")
                        .xml("mapper")
                        // XML 单独放到 resources/mapper，避免混在 java 目录里
                        .pathInfo(Collections.singletonMap(
                                OutputFile.xml, OUTPUT_DIR + "/resources/mapper"))
                )
                // ---------- 策略配置 ----------
                .strategyConfig(builder -> builder
                        .addInclude(TABLES)

                        // 实体：Lombok + 字段注解
                        .entityBuilder()
                        .enableLombok()
                        .enableTableFieldAnnotation()

                        // Service：去掉 I 前缀，生成 UserService / UserServiceImpl，与现有命名一致
                        .serviceBuilder()
                        .formatServiceFileName("%sService")
                        .formatServiceImplFileName("%sServiceImpl")

                        // Mapper：生成 UserMapper
                        .mapperBuilder()
                        .enableBaseResultMap()
                        .enableBaseColumnList()

                        // Controller：@RestController 风格
                        .controllerBuilder()
                        .enableRestStyle()
                )
                // ---------- 模板引擎 ----------
                .templateEngine(new FreemarkerTemplateEngine())
                .execute();

        System.out.println("代码已生成到: " + OUTPUT_DIR);
    }
}
