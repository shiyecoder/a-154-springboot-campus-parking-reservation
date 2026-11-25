package com.parking.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.parking.common.PageResult;
import com.parking.entity.ParkingLot;
import com.parking.mapper.ParkingLotMapper;
import com.parking.mapper.ParkingSpaceMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 停车场管理服务类
 */
@Service
public class ParkingLotService {

    @Autowired
    private ParkingLotMapper parkingLotMapper;

    @Autowired
    private ParkingSpaceMapper parkingSpaceMapper;

    /**
     * 分页查询停车场列表
     * 同时计算每个停车场的实际车位总数和已用车位数
     */
    public PageResult findList(int pageNum, int pageSize, String name, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<ParkingLot> list = parkingLotMapper.findList(name, status);
        for (ParkingLot lot : list) {
            int total = parkingSpaceMapper.countTotalByLotId(lot.getId());
            int used = parkingSpaceMapper.countUsedByLotId(lot.getId());
            if (total > 0) {
                lot.setTotalSpaces(total);
            }
            lot.setUsedSpaces(used);
        }
        PageInfo<ParkingLot> pageInfo = new PageInfo<>(list);
        return PageResult.of(pageInfo.getTotal(), pageInfo.getList());
    }

    /**
     * 查询所有启用的停车场（含实际车位总数和已用车位数）
     */
    public List<ParkingLot> findAllEnabled() {
        List<ParkingLot> list = parkingLotMapper.findAllEnabled();
        for (ParkingLot lot : list) {
            int total = parkingSpaceMapper.countTotalByLotId(lot.getId());
            int used = parkingSpaceMapper.countUsedByLotId(lot.getId());
            if (total > 0) {
                lot.setTotalSpaces(total);
            }
            lot.setUsedSpaces(used);
        }
        return list;
    }

    /**
     * 根据ID查询停车场
     */
    public ParkingLot findById(Long id) {
        return parkingLotMapper.findById(id);
    }

    /**
     * 新增停车场
     */
    public void add(ParkingLot parkingLot) {
        parkingLotMapper.insert(parkingLot);
    }

    /**
     * 更新停车场信息
     */
    public void update(ParkingLot parkingLot) {
        parkingLotMapper.update(parkingLot);
    }

    /**
     * 删除停车场
     */
    public void deleteById(Long id) {
        parkingLotMapper.deleteById(id);
    }

    /**
     * 切换停车场状态（启用/停用）
     */
    public void updateStatus(Long id, Integer status) {
        parkingLotMapper.updateStatus(id, status);
    }
}
