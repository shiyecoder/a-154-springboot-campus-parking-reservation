package com.parking.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.parking.common.PageResult;
import com.parking.entity.SysRole;
import com.parking.mapper.SysRoleMapper;
import com.parking.mapper.SysRoleMenuMapper;
import com.parking.mapper.SysUserRoleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 角色管理服务类
 */
@Service
public class SysRoleService {

    @Autowired
    private SysRoleMapper sysRoleMapper;

    @Autowired
    private SysRoleMenuMapper sysRoleMenuMapper;

    @Autowired
    private SysUserRoleMapper sysUserRoleMapper;

    /**
     * 分页查询角色列表
     */
    public PageResult findList(int pageNum, int pageSize, String roleName) {
        PageHelper.startPage(pageNum, pageSize);
        List<SysRole> list = sysRoleMapper.findList(roleName);
        // 为每个角色查询关联的菜单ID
        for (SysRole role : list) {
            List<Long> menuIds = sysRoleMenuMapper.findMenuIdsByRoleId(role.getId());
            role.setMenuIds(menuIds);
        }
        PageInfo<SysRole> pageInfo = new PageInfo<>(list);
        return PageResult.of(pageInfo.getTotal(), pageInfo.getList());
    }

    /**
     * 查询所有启用的角色（下拉选择用）
     */
    public List<SysRole> findAll() {
        return sysRoleMapper.findAll();
    }

    /**
     * 根据ID查询角色
     */
    public SysRole findById(Long id) {
        SysRole role = sysRoleMapper.findById(id);
        if (role != null) {
            List<Long> menuIds = sysRoleMenuMapper.findMenuIdsByRoleId(id);
            role.setMenuIds(menuIds);
        }
        return role;
    }

    /**
     * 新增角色
     */
    public void add(SysRole role) {
        // 检查角色编码是否已存在
        SysRole existing = sysRoleMapper.findByRoleCode(role.getRoleCode());
        if (existing != null) {
            throw new RuntimeException("角色编码已存在");
        }
        sysRoleMapper.insert(role);
    }

    /**
     * 更新角色
     */
    public void update(SysRole role) {
        sysRoleMapper.update(role);
    }

    /**
     * 删除角色
     * 同时删除角色菜单关联和用户角色关联
     */
    @Transactional
    public void deleteById(Long id) {
        sysRoleMapper.deleteById(id);
        sysRoleMenuMapper.deleteByRoleId(id);
        sysUserRoleMapper.deleteByRoleId(id);
    }

    /**
     * 为角色分配菜单
     * 先删除旧的关联，再批量插入新的
     */
    @Transactional
    public void assignMenus(Long roleId, List<Long> menuIds) {
        // 先删除该角色原有的菜单关联
        sysRoleMenuMapper.deleteByRoleId(roleId);
        // 批量插入新的菜单关联
        if (menuIds != null && !menuIds.isEmpty()) {
            sysRoleMenuMapper.batchInsert(roleId, menuIds);
        }
    }
}
