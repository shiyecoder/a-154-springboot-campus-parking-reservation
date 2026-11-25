package com.parking.controller;

import com.parking.common.Result;
import com.parking.entity.SysUser;
import com.parking.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;
import java.util.UUID;

/**
 * 个人中心控制器
 * 提供用户个人信息查询、修改、密码修改和头像上传功能
 */
@RestController
@RequestMapping("/api/profile")
public class ProfileController {

    @Autowired
    private SysUserService sysUserService;

    /** 文件上传根路径 */
    @Value("${file.upload-path}")
    private String uploadPath;

    /**
     * 获取当前登录用户的个人信息
     */
    @GetMapping("/info")
    public Result info(@RequestHeader("Authorization") String token) {
        SysUser loginUser = AuthController.getLoginUser(token);
        if (loginUser == null) {
            return Result.error(401, "请先登录");
        }
        // 重新从数据库获取最新信息
        SysUser user = sysUserService.findById(loginUser.getId());
        user.setPassword(null); // 不返回密码
        return Result.success(user);
    }

    /**
     * 更新个人信息（真实姓名、手机号、邮箱、身份类型）
     */
    @PutMapping("/update")
    public Result update(@RequestBody SysUser user,
                         @RequestHeader("Authorization") String token) {
        SysUser loginUser = AuthController.getLoginUser(token);
        if (loginUser == null) {
            return Result.error(401, "请先登录");
        }
        // 只允许修改自己的信息
        user.setId(loginUser.getId());
        sysUserService.update(user);

        // 更新缓存中的用户信息
        SysUser updatedUser = sysUserService.findById(loginUser.getId());
        updatedUser.setPassword(null);
        updatedUser.setMenus(loginUser.getMenus());

        // 同步更新 TOKEN_MAP 中的缓存用户对象
        AuthController.updateLoginUser(token, updatedUser);

        return Result.success("个人信息更新成功", updatedUser);
    }

    /**
     * 修改密码
     * 需要验证旧密码
     */
    @PutMapping("/updatePassword")
    public Result updatePassword(@RequestBody Map<String, String> params,
                                 @RequestHeader("Authorization") String token) {
        SysUser loginUser = AuthController.getLoginUser(token);
        if (loginUser == null) {
            return Result.error(401, "请先登录");
        }

        String oldPassword = params.get("oldPassword");
        String newPassword = params.get("newPassword");

        if (oldPassword == null || newPassword == null) {
            return Result.error("旧密码和新密码不能为空");
        }

        sysUserService.updatePassword(loginUser.getId(), oldPassword, newPassword);
        return Result.success("密码修改成功");
    }

    /**
     * 上传头像
     * 保存文件后更新用户头像路径
     */
    @PostMapping("/uploadAvatar")
    public Result uploadAvatar(@RequestParam("file") MultipartFile file,
                               @RequestHeader("Authorization") String token) {
        SysUser loginUser = AuthController.getLoginUser(token);
        if (loginUser == null) {
            return Result.error(401, "请先登录");
        }

        if (file.isEmpty()) {
            return Result.error("头像文件不能为空");
        }

        try {
            // 创建头像存储目录
            String datePath = new SimpleDateFormat("yyyy/MM/dd").format(new Date());
            String dirPath = uploadPath + "avatar/" + datePath;
            File dir = new File(dirPath);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            // 生成唯一文件名
            String originalFilename = file.getOriginalFilename();
            String ext = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                ext = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String newFilename = UUID.randomUUID().toString().replace("-", "") + ext;

            // 保存文件
            String filePath = dirPath + "/" + newFilename;
            file.transferTo(new File(filePath));

            // 头像访问路径
            String avatarPath = "/uploads/avatar/" + datePath + "/" + newFilename;

            // 更新用户头像
            sysUserService.updateAvatar(loginUser.getId(), avatarPath);

            return Result.success("头像上传成功", avatarPath);
        } catch (IOException e) {
            return Result.error("头像上传失败：" + e.getMessage());
        }
    }
}
