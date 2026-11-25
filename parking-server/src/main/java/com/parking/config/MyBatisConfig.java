package com.parking.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis配置类
 * 扫描Mapper接口所在包
 */
@Configuration
@MapperScan("com.parking.mapper")
public class MyBatisConfig {
    // MyBatis相关配置已在application.yml中完成
    // 此处可扩展自定义TypeHandler、插件等
}
