package com.parking.mapper;

import com.parking.entity.SysMenu;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 菜单Mapper接口
 */
@Mapper
public interface SysMenuMapper {

    /**
     * 查询所有菜单
     */
    List<SysMenu> findAll();

    /**
     * 根据ID查询菜单
     */
    SysMenu findById(@Param("id") Long id);

    /**
     * 新增菜单
     */
    int insert(SysMenu menu);

    /**
     * 更新菜单
     */
    int update(SysMenu menu);

    /**
     * 删除菜单
     */
    int deleteById(@Param("id") Long id);

    /**
     * 根据用户ID查询菜单列表（通过角色关联）
     */
    List<SysMenu> findByUserId(@Param("userId") Long userId);

    /**
     * 根据父ID查询子菜单数量
     */
    int countByParentId(@Param("parentId") Long parentId);
}
