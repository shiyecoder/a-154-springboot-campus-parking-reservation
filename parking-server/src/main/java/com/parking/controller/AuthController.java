package com.parking.controller;

import com.parking.common.Constants;
import com.parking.common.Result;
import com.parking.entity.SysMenu;
import com.parking.entity.SysRole;
import com.parking.entity.SysUser;
import com.parking.service.SysMenuService;
import com.parking.service.SysRoleService;
import com.parking.service.SysUserService;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 认证控制器
 * 处理用户登录、注册、退出等操作
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    /** 内存中存储已登录用户的token映射：token -> 用户信息 */
    private static final Map<String, SysUser> TOKEN_MAP = new ConcurrentHashMap<>();

    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private SysMenuService sysMenuService;

    @Autowired
    private SysRoleService sysRoleService;

    /**
     * 根据token获取已登录的用户信息
     * 供拦截器和其他控制器调用
     */
    public static SysUser getLoginUser(String token) {
        return TOKEN_MAP.get(token);
    }

    /**
     * 更新TOKEN_MAP中缓存的用户信息
     * 当用户修改个人信息后同步更新缓存
     */
    public static void updateLoginUser(String token, SysUser user) {
        if (token != null && TOKEN_MAP.containsKey(token)) {
            TOKEN_MAP.put(token, user);
        }
    }

    /**
     * 用户登录
     * 验证用户名和密码（MD5），成功后生成token
     */
    @PostMapping("/login")
    public Result login(@RequestBody Map<String, String> loginForm) {
        String username = loginForm.get("username");
        String password = loginForm.get("password");

        if (username == null || password == null) {
            return Result.error("用户名和密码不能为空");
        }

        // 根据用户名查询用户
        SysUser user = sysUserService.findByUsername(username);
        if (user == null) {
            return Result.error("用户名不存在");
        }

        // 验证密码（MD5比对）
        String md5Password = DigestUtils.md5Hex(password);
        if (!md5Password.equals(user.getPassword())) {
            return Result.error("密码错误");
        }

        // 检查用户状态
        if (!Constants.USER_STATUS_ENABLED.equals(user.getStatus())) {
            return Result.error("该账号已被禁用，请联系管理员");
        }

        // 生成token（UUID）
        String token = UUID.randomUUID().toString().replace("-", "");

        // 查询用户角色
        SysUser fullUser = sysUserService.findById(user.getId());
        fullUser.setPassword(null); // 不返回密码

        // 查询用户菜单（根据角色）
        List<SysMenu> menus = sysMenuService.findByUserId(user.getId());
        fullUser.setMenus(menus);

        // 存储token
        TOKEN_MAP.put(token, fullUser);

        // 返回登录信息
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("user", fullUser);
        data.put("menus", menus);

        return Result.success("登录成功", data);
    }

    /**
     * 用户注册
     * 注册后默认分配普通用户角色
     */
    @PostMapping("/register")
    public Result register(@RequestBody SysUser user) {
        if (user.getUsername() == null || user.getPassword() == null) {
            return Result.error("用户名和密码不能为空");
        }

        // 检查用户名是否已存在
        SysUser existing = sysUserService.findByUsername(user.getUsername());
        if (existing != null) {
            return Result.error("用户名已存在");
        }

        // 设置默认角色为普通用户
        List<Long> roleIds = new ArrayList<>();
        List<SysRole> allRoles = sysRoleService.findAll();
        for (SysRole role : allRoles) {
            if (Constants.DEFAULT_ROLE_USER.equals(role.getRoleCode())) {
                roleIds.add(role.getId());
                break;
            }
        }
        if (roleIds.isEmpty()) {
            return Result.error("系统未配置默认用户角色，请联系管理员");
        }
        user.setRoleIds(roleIds);

        // 新增用户
        sysUserService.add(user);

        return Result.success("注册成功");
    }

    /**
     * 用户退出登录
     * 从内存中移除token
     */
    @PostMapping("/logout")
    public Result logout(@RequestHeader(value = "Authorization", required = false) String token) {
        if (token != null) {
            TOKEN_MAP.remove(token);
        }
        return Result.success("退出成功");
    }
}
