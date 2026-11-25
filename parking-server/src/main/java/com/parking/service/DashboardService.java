package com.parking.service;

import com.parking.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 首页仪表盘统计服务类
 * 提供系统首页所需的各项统计数据
 */
@Service
public class DashboardService {

    @Autowired
    private ReservationMapper reservationMapper;

    @Autowired
    private ParkingOrderMapper parkingOrderMapper;

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private ParkingSpaceMapper parkingSpaceMapper;

    @Autowired
    private ParkingLotMapper parkingLotMapper;

    @Autowired
    private ViolationRecordMapper violationRecordMapper;

    /**
     * 获取首页所有统计数据
     * 包括：今日预约数、今日收入、用户总数、车位总数、各类图表数据
     */
    public Map<String, Object> getStatistics() {
        Map<String, Object> result = new HashMap<>();

        // 今日预约数量
        int todayReservations = reservationMapper.countToday();
        result.put("todayReservations", todayReservations);

        // 今日收入
        Map<String, Object> incomeMap = parkingOrderMapper.sumTodayIncome();
        result.put("todayIncome", incomeMap != null ? incomeMap.get("todayIncome") : 0);

        // 用户总数
        int totalUsers = sysUserMapper.countTotal();
        result.put("totalUsers", totalUsers);

        // 车位总数
        int totalSpaces = parkingSpaceMapper.countTotal();
        result.put("totalSpaces", totalSpaces);

        // 各停车场使用率（柱状图数据）
        List<Map<String, Object>> lotUsageRates = parkingLotMapper.getLotUsageRates();
        result.put("lotUsageRates", lotUsageRates);

        // 最近7天预约趋势（折线图数据）
        List<Map<String, Object>> weeklyReservationTrend = reservationMapper.countWeeklyTrend();
        result.put("weeklyReservationTrend", weeklyReservationTrend);

        // 最近7天收入统计（折线图数据）
        List<Map<String, Object>> incomeStats = parkingOrderMapper.sumWeeklyIncome();
        result.put("incomeStats", incomeStats);

        // 车位类型分布（饼图数据）
        List<Map<String, Object>> spaceTypeDistribution = parkingSpaceMapper.countBySpaceType();
        result.put("spaceTypeDistribution", spaceTypeDistribution);

        // 违规类型分布（饼图数据）
        List<Map<String, Object>> violationTypeDistribution = violationRecordMapper.countByViolationType();
        result.put("violationTypeDistribution", violationTypeDistribution);

        // 预约状态分布（环形图数据）
        List<Map<String, Object>> reservationStatusDistribution = reservationMapper.countByStatus();
        result.put("reservationStatusDistribution", reservationStatusDistribution);

        return result;
    }
}
