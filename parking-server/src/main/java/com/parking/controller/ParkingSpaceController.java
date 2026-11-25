package com.parking.controller;

import com.parking.common.PageResult;
import com.parking.common.Result;
import com.parking.entity.ParkingSpace;
import com.parking.service.ParkingSpaceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 车位管理控制器
 * 提供车位的增删改查、批量删除和可用车位查询功能
 */
@RestController
@RequestMapping("/api/parkingSpace")
public class ParkingSpaceController {

    @Autowired
    private ParkingSpaceService parkingSpaceService;

    /**
     * 分页查询车位列表
     * 支持按停车场、车位编号、车位类型、状态搜索
     */
    @GetMapping("/list")
    public Result list(@RequestParam(defaultValue = "1") int pageNum,
                       @RequestParam(defaultValue = "10") int pageSize,
                       @RequestParam(required = false) Long lotId,
                       @RequestParam(required = false) String spaceCode,
                       @RequestParam(required = false) String spaceType,
                       @RequestParam(required = false) Integer status) {
        PageResult pageResult = parkingSpaceService.findList(pageNum, pageSize, lotId, spaceCode, spaceType, status);
        return Result.success(pageResult);
    }

    /**
     * 查询某停车场的可用（空闲）车位
     */
    @GetMapping("/available")
    public Result available(@RequestParam Long lotId) {
        List<ParkingSpace> spaces = parkingSpaceService.findAvailable(lotId);
        return Result.success(spaces);
    }

    /**
     * 新增车位
     */
    @PostMapping("/add")
    public Result add(@RequestBody ParkingSpace space) {
        parkingSpaceService.add(space);
        return Result.success("新增车位成功");
    }

    /**
     * 更新车位信息
     */
    @PutMapping("/update")
    public Result update(@RequestBody ParkingSpace space) {
        parkingSpaceService.update(space);
        return Result.success("更新车位成功");
    }

    /**
     * 删除车位
     */
    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Long id) {
        parkingSpaceService.deleteById(id);
        return Result.success("删除车位成功");
    }

    /**
     * 批量删除车位
     */
    @DeleteMapping("/deleteBatch")
    public Result deleteBatch(@RequestBody List<Long> ids) {
        parkingSpaceService.deleteBatch(ids);
        return Result.success("批量删除成功");
    }
}
