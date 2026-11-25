package com.parking.controller;

import com.parking.common.Result;
import com.parking.entity.SysMenu;
import com.parking.entity.SysUser;
import com.parking.service.SysMenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 菜单管理控制器
 * 提供菜单的增删改查和用户菜单查询功能
 */
@RestController
@RequestMapping("/api/menu")
public class SysMenuController {

    @Autowired
    private SysMenuService sysMenuService;

    /**
     * 查询所有菜单（树形结构）
     */
    @GetMapping("/list")
    public Result list() {
        List<SysMenu> menus = sysMenuService.findAll();
        return Result.success(menus);
    }

    /**
     * 查询菜单树（用于角色分配菜单时的选择）
     */
    @GetMapping("/tree")
    public Result tree() {
        List<SysMenu> menus = sysMenuService.findTree();
        return Result.success(menus);
    }

    /**
     * 新增菜单
     */
    @PostMapping("/add")
    public Result add(@RequestBody SysMenu menu) {
        sysMenuService.add(menu);
        return Result.success("新增菜单成功");
    }

    /**
     * 更新菜单
     */
    @PutMapping("/update")
    public Result update(@RequestBody SysMenu menu) {
        sysMenuService.update(menu);
        return Result.success("更新菜单成功");
    }

    /**
     * 删除菜单
     */
    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Long id) {
        sysMenuService.deleteById(id);
        return Result.success("删除菜单成功");
    }

    /**
     * 查询当前登录用户的菜单
     * 根据用户角色查询对应的菜单权限
     */
    @GetMapping("/user")
    public Result userMenus(@RequestHeader("Authorization") String token) {
        SysUser user = AuthController.getLoginUser(token);
        if (user == null) {
            return Result.error(401, "请先登录");
        }
        List<SysMenu> menus = sysMenuService.findByUserId(user.getId());
        return Result.success(menus);
    }
}
