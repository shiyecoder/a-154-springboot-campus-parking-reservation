package com.parking.mapper;

import com.parking.entity.SysRole;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 角色Mapper接口
 */
@Mapper
public interface SysRoleMapper {

    /**
     * 分页查询角色列表
     */
    List<SysRole> findList(@Param("roleName") String roleName);

    /**
     * 查询所有角色
     */
    List<SysRole> findAll();

    /**
     * 根据ID查询角色
     */
    SysRole findById(@Param("id") Long id);

    /**
     * 根据角色编码查询
     */
    SysRole findByRoleCode(@Param("roleCode") String roleCode);

    /**
     * 新增角色
     */
    int insert(SysRole role);

    /**
     * 更新角色
     */
    int update(SysRole role);

    /**
     * 删除角色
     */
    int deleteById(@Param("id") Long id);

    /**
     * 根据用户ID查询角色列表
     */
    List<SysRole> findByUserId(@Param("userId") Long userId);
}
