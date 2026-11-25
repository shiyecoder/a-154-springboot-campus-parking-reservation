package com.parking.controller;

import com.parking.common.PageResult;
import com.parking.common.Result;
import com.parking.entity.SysRole;
import com.parking.service.SysRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 角色管理控制器
 * 提供角色的增删改查和菜单分配功能
 */
@RestController
@RequestMapping("/api/role")
public class SysRoleController {

    @Autowired
    private SysRoleService sysRoleService;

    /**
     * 分页查询角色列表
     */
    @GetMapping("/list")
    public Result list(@RequestParam(defaultValue = "1") int pageNum,
                       @RequestParam(defaultValue = "10") int pageSize,
                       @RequestParam(required = false) String roleName) {
        PageResult pageResult = sysRoleService.findList(pageNum, pageSize, roleName);
        return Result.success(pageResult);
    }

    /**
     * 查询所有角色（下拉选择用）
     */
    @GetMapping("/all")
    public Result all() {
        List<SysRole> roles = sysRoleService.findAll();
        return Result.success(roles);
    }

    /**
     * 新增角色
     */
    @PostMapping("/add")
    public Result add(@RequestBody SysRole role) {
        sysRoleService.add(role);
        return Result.success("新增角色成功");
    }

    /**
     * 更新角色
     */
    @PutMapping("/update")
    public Result update(@RequestBody SysRole role) {
        sysRoleService.update(role);
        return Result.success("更新角色成功");
    }

    /**
     * 删除角色
     */
    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Long id) {
        sysRoleService.deleteById(id);
        return Result.success("删除角色成功");
    }

    /**
     * 为角色分配菜单
     * 请求体格式：{ "roleId": 1, "menuIds": [1, 2, 3] }
     */
    @PostMapping("/assignMenus")
    public Result assignMenus(@RequestBody Map<String, Object> params) {
        Long roleId = Long.valueOf(params.get("roleId").toString());
        List<Integer> menuIdInts = (List<Integer>) params.get("menuIds");
        // 将Integer列表转换为Long列表
        List<Long> menuIds = new java.util.ArrayList<>();
        if (menuIdInts != null) {
            for (Integer menuId : menuIdInts) {
                menuIds.add(menuId.longValue());
            }
        }
        sysRoleService.assignMenus(roleId, menuIds);
        return Result.success("菜单分配成功");
    }
}
