package com.parking.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

/**
 * 车位实体类
 */
@Data
public class ParkingSpace {

    /** 车位ID */
    private Long id;

    /** 所属停车场ID */
    private Long lotId;

    /** 车位编号 */
    private String spaceCode;

    /** 车位类型：normal-普通，vip-VIP，disabled-无障碍，charging-充电桩 */
    private String spaceType;

    /** 车位状态：0-空闲，1-已预约，2-使用中，3-维护中 */
    private Integer status;

    /** 楼层 */
    private String floor;

    /** 区域 */
    private String area;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date updateTime;

    // ========= 非数据库字段 =========

    /** 停车场名称（关联查询） */
    private String lotName;
}
