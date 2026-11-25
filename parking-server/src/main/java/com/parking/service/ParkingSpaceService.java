package com.parking.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.parking.common.PageResult;
import com.parking.entity.ParkingSpace;
import com.parking.mapper.ParkingSpaceMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 车位管理服务类
 */
@Service
public class ParkingSpaceService {

    @Autowired
    private ParkingSpaceMapper parkingSpaceMapper;

    /**
     * 分页查询车位列表（支持多条件搜索）
     */
    public PageResult findList(int pageNum, int pageSize, Long lotId, String spaceCode, String spaceType, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<ParkingSpace> list = parkingSpaceMapper.findList(lotId, spaceCode, spaceType, status);
        PageInfo<ParkingSpace> pageInfo = new PageInfo<>(list);
        return PageResult.of(pageInfo.getTotal(), pageInfo.getList());
    }

    /**
     * 查询某停车场的空闲车位
     */
    public List<ParkingSpace> findAvailable(Long lotId) {
        return parkingSpaceMapper.findAvailable(lotId);
    }

    /**
     * 根据ID查询车位
     */
    public ParkingSpace findById(Long id) {
        return parkingSpaceMapper.findById(id);
    }

    /**
     * 新增车位
     */
    public void add(ParkingSpace space) {
        if (space.getStatus() == null) {
            space.setStatus(0); // 默认空闲
        }
        parkingSpaceMapper.insert(space);
    }

    /**
     * 更新车位信息
     */
    public void update(ParkingSpace space) {
        parkingSpaceMapper.update(space);
    }

    /**
     * 删除车位
     */
    public void deleteById(Long id) {
        parkingSpaceMapper.deleteById(id);
    }

    /**
     * 批量删除车位
     */
    public void deleteBatch(List<Long> ids) {
        if (ids != null && !ids.isEmpty()) {
            parkingSpaceMapper.deleteBatch(ids);
        }
    }

    /**
     * 更新车位状态
     */
    public void updateStatus(Long id, Integer status) {
        parkingSpaceMapper.updateStatus(id, status);
    }
}
