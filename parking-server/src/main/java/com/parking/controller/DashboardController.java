package com.parking.controller;

import com.parking.common.Result;
import com.parking.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 首页统计数据控制器
 * 提供仪表盘所需的各项统计数据
 */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    /**
     * 获取首页统计数据
     * 一次性返回所有统计指标和图表数据
     * 包括：
     * - todayReservations: 今日预约数
     * - todayIncome: 今日收入
     * - totalUsers: 用户总数
     * - totalSpaces: 车位总数
     * - lotUsageRates: 各停车场使用率（柱状图）
     * - weeklyReservationTrend: 近7天预约趋势（折线图）
     * - incomeStats: 近7天收入统计（折线图）
     * - spaceTypeDistribution: 车位类型分布（饼图）
     * - violationTypeDistribution: 违规类型分布（饼图）
     * - reservationStatusDistribution: 预约状态分布（环形图）
     */
    @GetMapping("/statistics")
    public Result statistics() {
        Map<String, Object> statistics = dashboardService.getStatistics();
        return Result.success(statistics);
    }
}
