package com.parking.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 系统用户实体类
 */
@Data
public class SysUser {

    /** 用户ID */
    private Long id;

    /** 用户名（登录账号） */
    private String username;

    /** 密码（MD5加密） */
    private String password;

    /** 真实姓名 */
    private String realName;

    /** 手机号 */
    private String phone;

    /** 邮箱 */
    private String email;

    /** 头像路径 */
    private String avatar;

    /** 身份类型：1-教职工 2-学生 3-访客 */
    private Integer identityType;

    /** 状态：0-禁用，1-启用 */
    private Integer status;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date updateTime;

    // ========= 非数据库字段 =========

    /** 用户角色列表（关联查询） */
    private List<SysRole> roles;

    /** 用户角色ID列表 */
    private List<Long> roleIds;

    /** 用户菜单列表（登录时返回） */
    private List<SysMenu> menus;
}
