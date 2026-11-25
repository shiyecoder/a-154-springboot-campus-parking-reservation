package com.parking.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 系统菜单实体类
 */
@Data
public class SysMenu {

    /** 菜单ID */
    private Long id;

    /** 菜单名称 */
    private String menuName;

    /** 路由路径 */
    private String path;

    /** 组件路径 */
    private String component;

    /** 菜单图标 */
    private String icon;

    /** 父菜单ID（0表示顶级菜单） */
    private Long parentId;

    /** 排序号 */
    private Integer sortOrder;

    /** 菜单类型：0-目录，1-菜单，2-按钮 */
    private Integer menuType;

    /** 权限标识 */
    private String permission;

    /** 状态：0-禁用，1-启用 */
    private Integer status;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date updateTime;

    // ========= 非数据库字段 =========

    /** 子菜单列表（树形结构） */
    private List<SysMenu> children;
}
