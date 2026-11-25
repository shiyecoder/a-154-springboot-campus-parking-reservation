package com.parking.controller;

import com.parking.common.PageResult;
import com.parking.common.Result;
import com.parking.entity.SysUser;
import com.parking.entity.Reservation;
import com.parking.service.ReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 预约管理控制器
 * 提供预约的增删改查、审核、入场签到、离场签退等功能
 */
@RestController
@RequestMapping("/api/reservation")
public class ReservationController {

    @Autowired
    private ReservationService reservationService;

    /**
     * 分页查询预约列表
     * 管理员可查看所有预约，普通用户只能查看自己的
     */
    @GetMapping("/list")
    public Result list(@RequestParam(defaultValue = "1") int pageNum,
                       @RequestParam(defaultValue = "10") int pageSize,
                       @RequestParam(required = false) Long userId,
                       @RequestParam(required = false) Integer status,
                       @RequestParam(required = false) String plateNumber,
                       @RequestHeader("Authorization") String token) {
        // 获取当前登录用户
        SysUser loginUser = AuthController.getLoginUser(token);
        // 判断是否为管理员，非管理员只能查看自己的预约
        boolean isAdmin = isAdmin(loginUser);
        Long queryUserId = isAdmin ? userId : loginUser.getId();
        PageResult pageResult = reservationService.findList(pageNum, pageSize, queryUserId, status, plateNumber);
        return Result.success(pageResult);
    }

    /**
     * 查询预约详情
     */
    @GetMapping("/detail/{id}")
    public Result detail(@PathVariable Long id) {
        Reservation reservation = reservationService.findById(id);
        return Result.success(reservation);
    }

    /**
     * 创建预约
     */
    @PostMapping("/add")
    public Result add(@RequestBody Reservation reservation,
                      @RequestHeader("Authorization") String token) {
        // 设置预约用户为当前登录用户
        SysUser loginUser = AuthController.getLoginUser(token);
        reservation.setUserId(loginUser.getId());
        reservationService.add(reservation);
        return Result.success("预约提交成功，等待审核");
    }

    /**
     * 审核通过预约（管理员操作）
     */
    @PutMapping("/approve/{id}")
    public Result approve(@PathVariable Long id) {
        reservationService.approve(id);
        return Result.success("预约审核通过");
    }

    /**
     * 拒绝预约（管理员操作）
     */
    @PutMapping("/reject/{id}")
    public Result reject(@PathVariable Long id) {
        reservationService.reject(id);
        return Result.success("预约已拒绝");
    }

    /**
     * 取消预约
     */
    @PutMapping("/cancel/{id}")
    public Result cancel(@PathVariable Long id) {
        reservationService.cancel(id);
        return Result.success("预约已取消");
    }

    /**
     * 入场签到
     */
    @PutMapping("/checkIn/{id}")
    public Result checkIn(@PathVariable Long id) {
        reservationService.checkIn(id);
        return Result.success("入场签到成功");
    }

    /**
     * 离场签退（自动计算费用并创建订单）
     */
    @PutMapping("/checkOut/{id}")
    public Result checkOut(@PathVariable Long id) {
        reservationService.checkOut(id);
        return Result.success("离场签退成功，已生成停车订单");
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
