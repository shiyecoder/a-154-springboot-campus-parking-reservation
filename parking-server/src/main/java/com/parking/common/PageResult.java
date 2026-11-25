package com.parking.common;

import lombok.Data;

import java.util.List;

/**
 * 分页结果封装类
 * 用于返回分页查询的数据
 */
@Data
public class PageResult {

    /** 总记录数 */
    private long total;

    /** 当前页数据列表 */
    private List<?> list;

    public PageResult() {}

    public PageResult(long total, List<?> list) {
        this.total = total;
        this.list = list;
    }

    /**
     * 构建分页结果
     */
    public static PageResult of(long total, List<?> list) {
        return new PageResult(total, list);
    }
}
