package com.parking.common;

/**
 * 系统常量定义类
 */
public class Constants {

    /** 默认密码（重置密码时使用） */
    public static final String DEFAULT_PASSWORD = "123456";

    /** 用户状态：启用 */
    public static final Integer USER_STATUS_ENABLED = 1;
    /** 用户状态：禁用 */
    public static final Integer USER_STATUS_DISABLED = 0;

    /** 停车场状态：启用 */
    public static final Integer LOT_STATUS_ENABLED = 1;
    /** 停车场状态：禁用 */
    public static final Integer LOT_STATUS_DISABLED = 0;

    /** 车位状态：空闲 */
    public static final Integer SPACE_STATUS_FREE = 0;
    /** 车位状态：已预约 */
    public static final Integer SPACE_STATUS_RESERVED = 1;
    /** 车位状态：使用中 */
    public static final Integer SPACE_STATUS_IN_USE = 2;
    /** 车位状态：维护中 */
    public static final Integer SPACE_STATUS_MAINTENANCE = 3;

    /** 预约状态：待审核 */
    public static final Integer RESERVATION_STATUS_PENDING = 0;
    /** 预约状态：已通过 */
    public static final Integer RESERVATION_STATUS_APPROVED = 1;
    /** 预约状态：已拒绝 */
    public static final Integer RESERVATION_STATUS_REJECTED = 2;
    /** 预约状态：已取消 */
    public static final Integer RESERVATION_STATUS_CANCELLED = 3;
    /** 预约状态：已入场 */
    public static final Integer RESERVATION_STATUS_CHECKED_IN = 4;
    /** 预约状态：已完成 */
    public static final Integer RESERVATION_STATUS_COMPLETED = 5;

    /** 订单状态：待支付 */
    public static final Integer ORDER_STATUS_UNPAID = 0;
    /** 订单状态：已支付 */
    public static final Integer ORDER_STATUS_PAID = 1;

    /** 违规状态：未处理 */
    public static final Integer VIOLATION_STATUS_UNHANDLED = 0;
    /** 违规状态：已处理 */
    public static final Integer VIOLATION_STATUS_HANDLED = 1;

    /** 公告状态：草稿 */
    public static final Integer NOTICE_STATUS_DRAFT = 0;
    /** 公告状态：已发布 */
    public static final Integer NOTICE_STATUS_PUBLISHED = 1;

    /** 默认角色名称 */
    public static final String DEFAULT_ROLE_USER = "user";
    public static final String DEFAULT_ROLE_ADMIN = "admin";
}
