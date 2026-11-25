package com.parking.controller;

import com.parking.common.PageResult;
import com.parking.common.Result;
import com.parking.entity.ParkingOrder;
import com.parking.entity.SysUser;
import com.parking.service.ParkingOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 停车订单管理控制器
 * 提供订单查询和支付功能
 */
@RestController
@RequestMapping("/api/order")
public class ParkingOrderController {

    @Autowired
    private ParkingOrderService parkingOrderService;

    /**
     * 分页查询订单列表
     * 管理员可查看所有订单，普通用户只能查看自己的
     */
    @GetMapping("/list")
    public Result list(@RequestParam(defaultValue = "1") int pageNum,
                       @RequestParam(defaultValue = "10") int pageSize,
                       @RequestParam(required = false) String orderCode,
                       @RequestParam(required = false) Integer status,
                       @RequestHeader("Authorization") String token) {
        SysUser loginUser = AuthController.getLoginUser(token);
        boolean isAdmin = isAdmin(loginUser);
        Long queryUserId = isAdmin ? null : loginUser.getId();
        PageResult pageResult = parkingOrderService.findList(pageNum, pageSize, queryUserId, orderCode, status);
        return Result.success(pageResult);
    }

    /**
     * 查询订单详情
     */
    @GetMapping("/detail/{id}")
    public Result detail(@PathVariable Long id) {
        ParkingOrder order = parkingOrderService.findById(id);
        return Result.success(order);
    }

    /**
     * 模拟支付订单
     */
    @PutMapping("/pay/{id}")
    public Result pay(@PathVariable Long id, @RequestBody(required = false) Map<String, String> params) {
        String payMethod = params != null ? params.get("payMethod") : "wechat";
        parkingOrderService.pay(id, payMethod);
        return Result.success("支付成功");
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
