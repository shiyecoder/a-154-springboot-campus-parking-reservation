package com.parking.mapper;

import com.parking.entity.Reservation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 预约记录Mapper接口
 */
@Mapper
public interface ReservationMapper {

    /**
     * 分页查询预约列表（管理员查看全部）
     */
    List<Reservation> findList(@Param("userId") Long userId,
                                @Param("status") Integer status,
                                @Param("plateNumber") String plateNumber);

    /**
     * 根据ID查询预约详情
     */
    Reservation findById(@Param("id") Long id);

    /**
     * 新增预约
     */
    int insert(Reservation reservation);

    /**
     * 更新预约
     */
    int update(Reservation reservation);

    /**
     * 更新预约状态
     */
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    /**
     * 查询今日预约数量
     */
    int countToday();

    /**
     * 查询最近7天每日预约数量
     */
    List<Map<String, Object>> countWeeklyTrend();

    /**
     * 按预约状态统计数量
     */
    List<Map<String, Object>> countByStatus();
}
