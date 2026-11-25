package com.parking.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 预约记录实体类
 */
@Data
public class Reservation {

    /** 预约ID */
    private Long id;

    /** 预约编号（系统生成） */
    private String reservationCode;

    /** 预约用户ID */
    private Long userId;

    /** 车位ID */
    private Long spaceId;

    /** 停车场ID */
    private Long lotId;

    /** 车牌号 */
    private String plateNumber;

    /** 预约开始时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date startTime;

    /** 预约结束时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date endTime;

    /** 实际入场时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date checkInTime;

    /** 实际离场时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date checkOutTime;

    /** 预约状态：0-待审核，1-已通过，2-已拒绝，3-已取消，4-已入场，5-已完成 */
    private Integer status;

    /** 预约费用 */
    private BigDecimal fee;

    /** 备注 */
    private String remark;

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

    /** 身份类型（1-教职工，2-学生，3-访客，关联查询） */
    private Integer identityType;

    /** 车位编号（关联查询） */
    private String spaceCode;

    /** 停车场名称（关联查询） */
    private String lotName;
}
