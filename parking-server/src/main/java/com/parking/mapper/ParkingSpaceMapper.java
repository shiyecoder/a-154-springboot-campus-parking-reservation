package com.parking.mapper;

import com.parking.entity.ParkingSpace;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 车位Mapper接口
 */
@Mapper
public interface ParkingSpaceMapper {

    /**
     * 分页查询车位列表
     */
    List<ParkingSpace> findList(@Param("lotId") Long lotId,
                                @Param("spaceCode") String spaceCode,
                                @Param("spaceType") String spaceType,
                                @Param("status") Integer status);

    /**
     * 查询某停车场的空闲车位
     */
    List<ParkingSpace> findAvailable(@Param("lotId") Long lotId);

    /**
     * 根据ID查询车位
     */
    ParkingSpace findById(@Param("id") Long id);

    /**
     * 新增车位
     */
    int insert(ParkingSpace space);

    /**
     * 更新车位
     */
    int update(ParkingSpace space);

    /**
     * 删除车位
     */
    int deleteById(@Param("id") Long id);

    /**
     * 批量删除车位
     */
    int deleteBatch(@Param("ids") List<Long> ids);

    /**
     * 更新车位状态
     */
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    /**
     * 查询车位总数
     */
    int countTotal();

    /**
     * 按车位类型统计数量
     */
    List<Map<String, Object>> countBySpaceType();

    /**
     * 查询某停车场已占用车位数
     */
    int countUsedByLotId(@Param("lotId") Long lotId);

    /**
     * 查询某停车场总车位数
     */
    int countTotalByLotId(@Param("lotId") Long lotId);
}
