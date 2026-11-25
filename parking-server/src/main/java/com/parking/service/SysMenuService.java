package com.parking.service;

import com.parking.entity.SysMenu;
import com.parking.mapper.SysMenuMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 菜单管理服务类
 */
@Service
public class SysMenuService {

    @Autowired
    private SysMenuMapper sysMenuMapper;

    /**
     * 查询所有菜单并构建树形结构
     */
    public List<SysMenu> findAll() {
        List<SysMenu> allMenus = sysMenuMapper.findAll();
        return buildTree(allMenus, 0L);
    }

    /**
     * 查询菜单树（用于角色分配菜单时的选择）
     */
    public List<SysMenu> findTree() {
        List<SysMenu> allMenus = sysMenuMapper.findAll();
        return buildTree(allMenus, 0L);
    }

    /**
     * 根据ID查询菜单
     */
    public SysMenu findById(Long id) {
        return sysMenuMapper.findById(id);
    }

    /**
     * 新增菜单
     */
    public void add(SysMenu menu) {
        if (menu.getParentId() == null) {
            menu.setParentId(0L);
        }
        sysMenuMapper.insert(menu);
    }

    /**
     * 更新菜单
     */
    public void update(SysMenu menu) {
        sysMenuMapper.update(menu);
    }

    /**
     * 删除菜单
     * 如果有子菜单则不允许删除
     */
    public void deleteById(Long id) {
        int childCount = sysMenuMapper.countByParentId(id);
        if (childCount > 0) {
            throw new RuntimeException("存在子菜单，无法删除");
        }
        sysMenuMapper.deleteById(id);
    }

    /**
     * 查询当前用户的菜单（根据角色关联）
     * 构建树形结构后返回
     */
    public List<SysMenu> findByUserId(Long userId) {
        List<SysMenu> menus = sysMenuMapper.findByUserId(userId);
        return buildTree(menus, 0L);
    }

    /**
     * 将菜单列表构建成树形结构
     * @param allMenus 所有菜单列表
     * @param parentId 父菜单ID
     * @return 树形结构菜单
     */
    private List<SysMenu> buildTree(List<SysMenu> allMenus, Long parentId) {
        List<SysMenu> tree = new ArrayList<>();
        for (SysMenu menu : allMenus) {
            if (parentId.equals(menu.getParentId())) {
                // 递归查找子菜单
                List<SysMenu> children = buildTree(allMenus, menu.getId());
                menu.setChildren(children);
                tree.add(menu);
            }
        }
        return tree;
    }
}
