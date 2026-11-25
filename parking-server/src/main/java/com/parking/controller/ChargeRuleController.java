package com.parking.controller;

import com.parking.common.PageResult;
import com.parking.common.Result;
import com.parking.entity.ChargeRule;
import com.parking.service.ChargeRuleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 收费规则管理控制器
 * 提供收费规则的增删改查功能
 */
@RestController
@RequestMapping("/api/chargeRule")
public class ChargeRuleController {

    @Autowired
    private ChargeRuleService chargeRuleService;

    /**
     * 分页查询收费规则列表
     */
    @GetMapping("/list")
    public Result list(@RequestParam(defaultValue = "1") int pageNum,
                       @RequestParam(defaultValue = "10") int pageSize,
                       @RequestParam(required = false) String ruleName) {
        PageResult pageResult = chargeRuleService.findList(pageNum, pageSize, ruleName);
        return Result.success(pageResult);
    }

    /**
     * 新增收费规则
     */
    @PostMapping("/add")
    public Result add(@RequestBody ChargeRule chargeRule) {
        chargeRuleService.add(chargeRule);
        return Result.success("新增收费规则成功");
    }

    /**
     * 更新收费规则
     */
    @PutMapping("/update")
    public Result update(@RequestBody ChargeRule chargeRule) {
        chargeRuleService.update(chargeRule);
        return Result.success("更新收费规则成功");
    }

    /**
     * 删除收费规则
     */
    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Long id) {
        chargeRuleService.deleteById(id);
        return Result.success("删除收费规则成功");
    }
}
