package com.parking.mapper;

import com.parking.entity.ParkingOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 停车订单Mapper接口
 */
@Mapper
public interface ParkingOrderMapper {

    /**
     * 分页查询订单列表
     */
    List<ParkingOrder> findList(@Param("userId") Long userId,
                                @Param("orderCode") String orderCode,
                                @Param("status") Integer status);

    /**
     * 根据ID查询订单详情
     */
    ParkingOrder findById(@Param("id") Long id);

    /**
     * 新增订单
     */
    int insert(ParkingOrder order);

    /**
     * 更新订单
     */
    int update(ParkingOrder order);

    /**
     * 查询今日收入
     */
    Map<String, Object> sumTodayIncome();

    /**
     * 查询最近7天每日收入
     */
    List<Map<String, Object>> sumWeeklyIncome();
}
