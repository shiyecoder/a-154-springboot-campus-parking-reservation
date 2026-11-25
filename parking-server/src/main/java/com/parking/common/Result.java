package com.parking.common;

import lombok.Data;

/**
 * 统一响应结果封装类
 * 所有接口都返回此格式的JSON数据
 */
@Data
public class Result {

    /** 状态码：200成功，其他失败 */
    private int code;

    /** 提示信息 */
    private String message;

    /** 返回数据 */
    private Object data;

    public Result() {}

    public Result(int code, String message, Object data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    /**
     * 成功响应（无数据）
     */
    public static Result success() {
        return new Result(200, "操作成功", null);
    }

    /**
     * 成功响应（携带数据）
     */
    public static Result success(Object data) {
        return new Result(200, "操作成功", data);
    }

    /**
     * 成功响应（自定义消息和数据）
     */
    public static Result success(String message, Object data) {
        return new Result(200, message, data);
    }

    /**
     * 失败响应（默认错误码）
     */
    public static Result error(String message) {
        return new Result(500, message, null);
    }

    /**
     * 失败响应（自定义错误码）
     */
    public static Result error(int code, String message) {
        return new Result(code, message, null);
    }
}
