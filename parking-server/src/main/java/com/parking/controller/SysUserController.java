package com.parking.controller;

import com.parking.common.PageResult;
import com.parking.common.Result;
import com.parking.entity.SysUser;
import com.parking.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 用户管理控制器
 * 提供用户的增删改查和密码重置功能
 */
@RestController
@RequestMapping("/api/user")
public class SysUserController {

    @Autowired
    private SysUserService sysUserService;

    /**
     * 分页查询用户列表
     * 支持按用户名、真实姓名、手机号搜索
     */
    @GetMapping("/list")
    public Result list(@RequestParam(defaultValue = "1") int pageNum,
                       @RequestParam(defaultValue = "10") int pageSize,
                       @RequestParam(required = false) String username,
                       @RequestParam(required = false) String realName,
                       @RequestParam(required = false) String phone) {
        PageResult pageResult = sysUserService.findList(pageNum, pageSize, username, realName, phone);
        return Result.success(pageResult);
    }

    /**
     * 新增用户
     */
    @PostMapping("/add")
    public Result add(@RequestBody SysUser user) {
        sysUserService.add(user);
        return Result.success("新增用户成功");
    }

    /**
     * 更新用户信息
     */
    @PutMapping("/update")
    public Result update(@RequestBody SysUser user) {
        sysUserService.update(user);
        return Result.success("更新用户成功");
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Long id) {
        sysUserService.deleteById(id);
        return Result.success("删除用户成功");
    }

    /**
     * 重置用户密码为默认密码（123456）
     */
    @PutMapping("/resetPassword/{id}")
    public Result resetPassword(@PathVariable Long id) {
        sysUserService.resetPassword(id);
        return Result.success("密码重置成功，新密码为：123456");
    }

    /**
     * 修改用户启用/禁用状态
     * @param id 用户ID
     * @param status 状态（1-启用，0-禁用）
     */
    @PutMapping("/updateStatus/{id}")
    public Result updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        sysUserService.updateStatus(id, status);
        return Result.success("状态修改成功");
    }
}
