package com.parking.mapper;

import com.parking.entity.SysUserRole;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户角色关联Mapper接口
 */
@Mapper
public interface SysUserRoleMapper {

    /**
     * 新增用户角色关联
     */
    int insert(SysUserRole userRole);

    /**
     * 根据用户ID删除关联
     */
    int deleteByUserId(@Param("userId") Long userId);

    /**
     * 根据角色ID删除关联
     */
    int deleteByRoleId(@Param("roleId") Long roleId);

    /**
     * 批量新增用户角色关联
     */
    int batchInsert(@Param("userId") Long userId, @Param("roleIds") List<Long> roleIds);

    /**
     * 根据用户ID查询角色ID列表
     */
    List<Long> findRoleIdsByUserId(@Param("userId") Long userId);
}
