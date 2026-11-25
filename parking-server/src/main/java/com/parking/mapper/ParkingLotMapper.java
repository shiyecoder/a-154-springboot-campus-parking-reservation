package com.parking.mapper;

import com.parking.entity.ParkingLot;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 停车场Mapper接口
 */
@Mapper
public interface ParkingLotMapper {

    /**
     * 分页查询停车场列表
     */
    List<ParkingLot> findList(@Param("name") String name, @Param("status") Integer status);

    /**
     * 查询所有启用的停车场
     */
    List<ParkingLot> findAllEnabled();

    /**
     * 根据ID查询停车场
     */
    ParkingLot findById(@Param("id") Long id);

    /**
     * 新增停车场
     */
    int insert(ParkingLot parkingLot);

    /**
     * 更新停车场
     */
    int update(ParkingLot parkingLot);

    /**
     * 删除停车场
     */
    int deleteById(@Param("id") Long id);

    /**
     * 更新停车场状态
     */
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    /**
     * 查询各停车场使用率（统计用）
     */
    List<Map<String, Object>> getLotUsageRates();

    /**
     * 查询停车场总车位数
     */
    int countTotalSpaces();
}
