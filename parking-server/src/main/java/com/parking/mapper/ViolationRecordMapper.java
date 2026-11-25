package com.parking.mapper;

import com.parking.entity.ViolationRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 违规记录Mapper接口
 */
@Mapper
public interface ViolationRecordMapper {

    /**
     * 分页查询违规记录列表
     */
    List<ViolationRecord> findList(@Param("userId") Long userId,
                                   @Param("plateNumber") String plateNumber,
                                   @Param("status") Integer status);

    /**
     * 根据ID查询违规记录
     */
    ViolationRecord findById(@Param("id") Long id);

    /**
     * 新增违规记录
     */
    int insert(ViolationRecord record);

    /**
     * 更新违规记录
     */
    int update(ViolationRecord record);

    /**
     * 按违规类型统计数量
     */
    List<Map<String, Object>> countByViolationType();
}
