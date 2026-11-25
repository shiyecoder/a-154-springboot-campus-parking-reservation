package com.parking.controller;

import com.parking.common.PageResult;
import com.parking.common.Result;
import com.parking.entity.ParkingLot;
import com.parking.service.ParkingLotService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 停车场管理控制器
 * 提供停车场的增删改查和状态管理功能
 */
@RestController
@RequestMapping("/api/parkingLot")
public class ParkingLotController {

    @Autowired
    private ParkingLotService parkingLotService;

    /**
     * 分页查询停车场列表
     * 支持按名称和状态搜索
     */
    @GetMapping("/list")
    public Result list(@RequestParam(defaultValue = "1") int pageNum,
                       @RequestParam(defaultValue = "10") int pageSize,
                       @RequestParam(required = false) String name,
                       @RequestParam(required = false) Integer status) {
        PageResult pageResult = parkingLotService.findList(pageNum, pageSize, name, status);
        return Result.success(pageResult);
    }

    /**
     * 查询所有启用的停车场（下拉选择用）
     */
    @GetMapping("/all")
    public Result all() {
        List<ParkingLot> lots = parkingLotService.findAllEnabled();
        return Result.success(lots);
    }

    /**
     * 新增停车场
     */
    @PostMapping("/add")
    public Result add(@RequestBody ParkingLot parkingLot) {
        parkingLotService.add(parkingLot);
        return Result.success("新增停车场成功");
    }

    /**
     * 更新停车场信息
     */
    @PutMapping("/update")
    public Result update(@RequestBody ParkingLot parkingLot) {
        parkingLotService.update(parkingLot);
        return Result.success("更新停车场成功");
    }

    /**
     * 删除停车场
     */
    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Long id) {
        parkingLotService.deleteById(id);
        return Result.success("删除停车场成功");
    }

    /**
     * 切换停车场状态（启用/停用）
     */
    @PutMapping("/updateStatus")
    public Result updateStatus(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        Integer status = Integer.valueOf(params.get("status").toString());
        parkingLotService.updateStatus(id, status);
        return Result.success("状态更新成功");
    }
}
