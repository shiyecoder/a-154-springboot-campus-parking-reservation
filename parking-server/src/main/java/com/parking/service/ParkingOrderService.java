package com.parking.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.parking.common.Constants;
import com.parking.common.PageResult;
import com.parking.entity.ParkingOrder;
import com.parking.mapper.ParkingOrderMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 停车订单管理服务类
 */
@Service
public class ParkingOrderService {

    @Autowired
    private ParkingOrderMapper parkingOrderMapper;

    /**
     * 分页查询订单列表
     * 管理员传userId=null查全部，普通用户传自己的userId
     */
    public PageResult findList(int pageNum, int pageSize, Long userId, String orderCode, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<ParkingOrder> list = parkingOrderMapper.findList(userId, orderCode, status);
        PageInfo<ParkingOrder> pageInfo = new PageInfo<>(list);
        return PageResult.of(pageInfo.getTotal(), pageInfo.getList());
    }

    /**
     * 查询订单详情
     */
    public ParkingOrder findById(Long id) {
        return parkingOrderMapper.findById(id);
    }

    /**
     * 模拟支付订单
     * 更新订单状态为已支付，记录支付时间和支付方式
     */
    public void pay(Long id, String payMethod) {
        ParkingOrder order = parkingOrderMapper.findById(id);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (Constants.ORDER_STATUS_PAID.equals(order.getStatus())) {
            throw new RuntimeException("订单已支付，请勿重复支付");
        }
        order.setStatus(Constants.ORDER_STATUS_PAID);
        order.setPayMethod(payMethod != null ? payMethod : "wechat");
        order.setPayTime(new Date());
        parkingOrderMapper.update(order);
    }
}
