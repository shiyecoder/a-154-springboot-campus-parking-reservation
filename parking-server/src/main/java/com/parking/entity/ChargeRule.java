package com.parking.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 收费规则实体类
 */
@Data
public class ChargeRule {

    /** 规则ID */
    private Long id;

    /** 规则名称 */
    private String ruleName;

    /** 所属停车场ID（NULL表示通用规则） */
    private Long lotId;

    /** 停车场名称（关联查询） */
    private String lotName;

    /** 车位类型：normal-普通，disabled-无障碍，charging-充电桩 */
    private String spaceType;

    /** 每小时费用（元） */
    private BigDecimal pricePerHour;

    /** 每日封顶费用（元） */
    private BigDecimal maxPricePerDay;

    /** 免费时长（分钟） */
    private Integer freeMinutes;

    /** 描述 */
    private String description;

    /** 状态：0-禁用，1-启用 */
    private Integer status;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date updateTime;
}
