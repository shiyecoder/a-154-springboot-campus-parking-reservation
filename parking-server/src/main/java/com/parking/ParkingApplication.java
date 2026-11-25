package com.parking;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 校园安停 - 车位预约管理系统启动类
 */
@SpringBootApplication
@MapperScan("com.parking.mapper")
public class ParkingApplication {

    public static void main(String[] args) {
        SpringApplication.run(ParkingApplication.class, args);
        System.out.println("===== 校园安停车位预约管理系统启动成功 =====");
    }
}
