package com.parking.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 违规记录实体类
 */
@Data
public class ViolationRecord {

    /** 违规记录ID */
    private Long id;

    /** 用户ID */
    private Long userId;

    /** 车牌号 */
    private String plateNumber;

    /** 违规类型：overtime-超时停车，illegal-违规停车，damage-损坏设施，other-其他 */
    private String violationType;

    /** 违规描述 */
    private String description;

    /** 违规地点 */
    private String location;

    /** 违规图片 */
    private String image;

    /** 罚款金额 */
    private BigDecimal fineAmount;

    /** 处理状态：0-未处理，1-已处理 */
    private Integer status;

    /** 处理结果 */
    private String handleResult;

    /** 处理时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date handleTime;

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
}
