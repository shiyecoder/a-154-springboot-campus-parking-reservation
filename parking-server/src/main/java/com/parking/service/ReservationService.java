package com.parking.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.parking.common.Constants;
import com.parking.common.PageResult;
import com.parking.entity.*;
import com.parking.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * 预约管理服务类
 */
@Service
public class ReservationService {

    @Autowired
    private ReservationMapper reservationMapper;

    @Autowired
    private ParkingSpaceMapper parkingSpaceMapper;

    @Autowired
    private ParkingOrderMapper parkingOrderMapper;

    @Autowired
    private ChargeRuleMapper chargeRuleMapper;

    /**
     * 分页查询预约列表
     * 管理员传userId=null查全部，普通用户传自己的userId
     */
    public PageResult findList(int pageNum, int pageSize, Long userId, Integer status, String plateNumber) {
        PageHelper.startPage(pageNum, pageSize);
        List<Reservation> list = reservationMapper.findList(userId, status, plateNumber);
        PageInfo<Reservation> pageInfo = new PageInfo<>(list);
        return PageResult.of(pageInfo.getTotal(), pageInfo.getList());
    }

    /**
     * 查询预约详情
     */
    public Reservation findById(Long id) {
        return reservationMapper.findById(id);
    }

    /**
     * 创建预约
     * 生成预约编号，更新车位状态为已预约
     */
    @Transactional
    public void add(Reservation reservation) {
        // 生成预约编号：RES + 日期 + 随机4位
        String code = "RES" + new SimpleDateFormat("yyyyMMddHHmmss").format(new Date())
                + String.format("%04d", (int)(Math.random() * 10000));
        reservation.setReservationCode(code);
        reservation.setStatus(Constants.RESERVATION_STATUS_PENDING);
        reservationMapper.insert(reservation);
        // 将车位状态更新为已预约
        parkingSpaceMapper.updateStatus(reservation.getSpaceId(), Constants.SPACE_STATUS_RESERVED);
    }

    /**
     * 审核通过预约
     */
    public void approve(Long id) {
        reservationMapper.updateStatus(id, Constants.RESERVATION_STATUS_APPROVED);
    }

    /**
     * 拒绝预约
     * 同时释放车位
     */
    @Transactional
    public void reject(Long id) {
        Reservation reservation = reservationMapper.findById(id);
        if (reservation != null) {
            reservationMapper.updateStatus(id, Constants.RESERVATION_STATUS_REJECTED);
            // 释放车位
            parkingSpaceMapper.updateStatus(reservation.getSpaceId(), Constants.SPACE_STATUS_FREE);
        }
    }

    /**
     * 取消预约
     * 同时释放车位
     */
    @Transactional
    public void cancel(Long id) {
        Reservation reservation = reservationMapper.findById(id);
        if (reservation != null) {
            reservationMapper.updateStatus(id, Constants.RESERVATION_STATUS_CANCELLED);
            // 释放车位
            parkingSpaceMapper.updateStatus(reservation.getSpaceId(), Constants.SPACE_STATUS_FREE);
        }
    }

    /**
     * 入场签到
     * 记录实际入场时间，更新车位状态为使用中
     */
    @Transactional
    public void checkIn(Long id) {
        Reservation reservation = reservationMapper.findById(id);
        if (reservation == null) {
            throw new RuntimeException("预约记录不存在");
        }
        // 更新预约状态和入场时间
        reservation.setStatus(Constants.RESERVATION_STATUS_CHECKED_IN);
        reservation.setCheckInTime(new Date());
        reservationMapper.update(reservation);
        // 更新车位状态为使用中
        parkingSpaceMapper.updateStatus(reservation.getSpaceId(), Constants.SPACE_STATUS_IN_USE);
    }

    /**
     * 离场签退
     * 记录离场时间，计算费用，创建停车订单，释放车位
     */
    @Transactional
    public void checkOut(Long id) {
        Reservation reservation = reservationMapper.findById(id);
        if (reservation == null) {
            throw new RuntimeException("预约记录不存在");
        }

        Date checkOutTime = new Date();
        reservation.setCheckOutTime(checkOutTime);
        reservation.setStatus(Constants.RESERVATION_STATUS_COMPLETED);

        // 计算停车时长（分钟）
        long durationMs = checkOutTime.getTime() - reservation.getCheckInTime().getTime();
        int durationMinutes = (int) (durationMs / (1000 * 60));
        if (durationMinutes < 1) durationMinutes = 1;

        // 查询该停车场+车位类型对应的收费规则
        ParkingSpace space = parkingSpaceMapper.findById(reservation.getSpaceId());
        BigDecimal fee = BigDecimal.ZERO;
        if (space != null) {
            ChargeRule rule = chargeRuleMapper.findByLotAndSpaceType(reservation.getLotId(), space.getSpaceType());
            if (rule != null) {
                if (durationMinutes > rule.getFreeMinutes()) {
                    int chargeMinutes = durationMinutes - rule.getFreeMinutes();
                    double hours = Math.ceil(chargeMinutes / 60.0);
                    fee = rule.getPricePerHour().multiply(BigDecimal.valueOf(hours));
                    if (rule.getMaxPricePerDay() != null && fee.compareTo(rule.getMaxPricePerDay()) > 0) {
                        fee = rule.getMaxPricePerDay();
                    }
                }
            }
        }
        fee = fee.setScale(2, RoundingMode.HALF_UP);
        reservation.setFee(fee);
        reservationMapper.update(reservation);

        // 创建停车订单
        ParkingOrder order = new ParkingOrder();
        String orderCode = "ORD" + new SimpleDateFormat("yyyyMMddHHmmss").format(new Date())
                + String.format("%04d", (int)(Math.random() * 10000));
        order.setOrderCode(orderCode);
        order.setReservationId(reservation.getId());
        order.setUserId(reservation.getUserId());
        order.setLotId(reservation.getLotId());
        order.setSpaceId(reservation.getSpaceId());
        order.setPlateNumber(reservation.getPlateNumber());
        order.setCheckInTime(reservation.getCheckInTime());
        order.setCheckOutTime(checkOutTime);
        order.setDuration(durationMinutes);
        order.setAmount(fee);
        order.setStatus(Constants.ORDER_STATUS_UNPAID);
        parkingOrderMapper.insert(order);

        // 释放车位
        parkingSpaceMapper.updateStatus(reservation.getSpaceId(), Constants.SPACE_STATUS_FREE);
    }
}
