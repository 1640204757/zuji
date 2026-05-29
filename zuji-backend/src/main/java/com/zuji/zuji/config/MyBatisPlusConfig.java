package com.zuji.zuji.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @Description:
 * @Author: HY
 * @Date 2026/5/8 09:20
 */

/**
 * MyBatis-Plus 配置类
 *
 * 作用：
 *  1.配置MyBatis-Plus的插件
 *  2.当前主要是配置分页插件的
 *  3.后续使用Page<T> 来做分页查询
 */
@Configuration
public class MyBatisPlusConfig {
    /**
     * 配置 MyBatis-Plus 拦截器
     *
     * PaginationInnerInterceptor
     * MyBatis-Plus 提供的分页插件
     *
     * DbType.MYSQL:
     * 指定当前的项目使用的是MYSQL 数据库
     */

    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        // 创建一个MybatisPlusInterceptor对象
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();

        // 添加分页插件
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));

        // 直接返回给 刚刚创建好的对象里面
        return interceptor;
    }
}
