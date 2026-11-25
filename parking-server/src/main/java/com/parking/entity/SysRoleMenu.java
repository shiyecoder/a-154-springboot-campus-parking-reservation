package com.parking.entity;

import lombok.Data;

/**
 * 角色菜单关联实体类
 */
@Data
public class SysRoleMenu {

    /** 主键ID */
    private Long id;

    /** 角色ID */
    private Long roleId;

    /** 菜单ID */
    private Long menuId;
}
