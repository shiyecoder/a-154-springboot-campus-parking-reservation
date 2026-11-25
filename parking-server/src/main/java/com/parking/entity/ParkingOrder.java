package com.parking.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 停车订单实体类
 */
@Data
public class ParkingOrder {

    /** 订单ID */
    private Long id;

    /** 订单编号 */
    private String orderCode;

    /** 预约ID */
    private Long reservationId;

    /** 用户ID */
    private Long userId;

    /** 停车场ID */
    private Long lotId;

    /** 车位ID */
    private Long spaceId;

    /** 车牌号 */
    private String plateNumber;

    /** 入场时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date checkInTime;

    /** 离场时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date checkOutTime;

    /** 停车时长（分钟） */
    private Integer duration;

    /** 订单金额 */
    private BigDecimal amount;

    /** 支付方式：cash-现金，wechat-微信，alipay-支付宝 */
    private String payMethod;

    /** 订单状态：0-待支付，1-已支付 */
    private Integer status;

    /** 支付时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date payTime;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date updateTime;

    // ========= 非数据库字段 =========

    /** 用户名（关联查询） */
    private String username;

    /** 真实姓名（关联查询） */
    private String realName;

    /** 车位编号（关联查询） */
    private String spaceCode;

    /** 停车场名称（关联查询） */
    private String lotName;
}
