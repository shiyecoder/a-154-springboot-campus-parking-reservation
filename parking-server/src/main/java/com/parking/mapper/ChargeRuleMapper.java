package com.parking.mapper;

import com.parking.entity.ChargeRule;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 收费规则Mapper接口
 */
@Mapper
public interface ChargeRuleMapper {

    /**
     * 分页查询收费规则列表
     */
    List<ChargeRule> findList(@Param("ruleName") String ruleName);

    /**
     * 根据ID查询收费规则
     */
    ChargeRule findById(@Param("id") Long id);

    /**
     * 根据停车场ID和车位类型查询启用的收费规则（优先匹配停车场专属，其次通用）
     */
    ChargeRule findByLotAndSpaceType(@Param("lotId") Long lotId, @Param("spaceType") String spaceType);

    /**
     * 根据车位类型查询启用的收费规则（兼容旧逻辑）
     */
    ChargeRule findBySpaceType(@Param("spaceType") String spaceType);

    /**
     * 新增收费规则
     */
    int insert(ChargeRule chargeRule);

    /**
     * 更新收费规则
     */
    int update(ChargeRule chargeRule);

    /**
     * 删除收费规则
     */
    int deleteById(@Param("id") Long id);
}
