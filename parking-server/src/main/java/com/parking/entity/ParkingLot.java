package com.parking.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

/**
 * 停车场实体类
 */
@Data
public class ParkingLot {

    /** 停车场ID */
    private Long id;

    /** 停车场名称 */
    private String name;

    /** 停车场位置/地址 */
    private String location;

    /** 总车位数 */
    private Integer totalSpaces;

    /** 已用车位数（非数据库存储，动态计算） */
    private Integer usedSpaces;

    /** 停车场图片 */
    private String image;

    /** 描述信息 */
    private String description;

    /** 状态：0-停用，1-启用 */
    private Integer status;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date updateTime;
}
