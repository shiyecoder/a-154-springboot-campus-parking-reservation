package com.parking.controller;

import com.parking.common.PageResult;
import com.parking.common.Result;
import com.parking.entity.SysUser;
import com.parking.entity.ViolationRecord;
import com.parking.service.ViolationRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 违规记录管理控制器
 * 提供违规记录的查询、新增和处理功能
 */
@RestController
@RequestMapping("/api/violation")
public class ViolationRecordController {

    @Autowired
    private ViolationRecordService violationRecordService;

    /**
     * 分页查询违规记录列表
     * 管理员可查看所有记录，普通用户只能查看自己的
     */
    @GetMapping("/list")
    public Result list(@RequestParam(defaultValue = "1") int pageNum,
                       @RequestParam(defaultValue = "10") int pageSize,
                       @RequestParam(required = false) String plateNumber,
                       @RequestParam(required = false) Integer status,
                       @RequestHeader("Authorization") String token) {
        SysUser loginUser = AuthController.getLoginUser(token);
        boolean isAdmin = isAdmin(loginUser);
        Long queryUserId = isAdmin ? null : loginUser.getId();
        PageResult pageResult = violationRecordService.findList(pageNum, pageSize, queryUserId, plateNumber, status);
        return Result.success(pageResult);
    }

    /**
     * 新增违规记录（管理员操作）
     */
    @PostMapping("/add")
    public Result add(@RequestBody ViolationRecord record) {
        violationRecordService.add(record);
        return Result.success("新增违规记录成功");
    }

    /**
     * 处理违规记录（管理员操作）
     * 请求体格式：{ "handleResult": "处理结果描述" }
     */
    @PutMapping("/handle/{id}")
    public Result handle(@PathVariable Long id, @RequestBody Map<String, String> params) {
        String handleResult = params.get("handleResult");
        violationRecordService.handle(id, handleResult);
        return Result.success("违规记录处理成功");
    }

    /**
     * 判断用户是否为管理员
     */
    private boolean isAdmin(SysUser user) {
        if (user == null || user.getRoles() == null) return false;
        return user.getRoles().stream()
                .anyMatch(role -> "admin".equals(role.getRoleCode()));
    }
}
