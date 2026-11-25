package com.parking.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.parking.common.PageResult;
import com.parking.entity.ChargeRule;
import com.parking.mapper.ChargeRuleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 收费规则管理服务类
 */
@Service
public class ChargeRuleService {

    @Autowired
    private ChargeRuleMapper chargeRuleMapper;

    /**
     * 分页查询收费规则列表
     */
    public PageResult findList(int pageNum, int pageSize, String ruleName) {
        PageHelper.startPage(pageNum, pageSize);
        List<ChargeRule> list = chargeRuleMapper.findList(ruleName);
        PageInfo<ChargeRule> pageInfo = new PageInfo<>(list);
        return PageResult.of(pageInfo.getTotal(), pageInfo.getList());
    }

    /**
     * 根据ID查询收费规则
     */
    public ChargeRule findById(Long id) {
        return chargeRuleMapper.findById(id);
    }

    /**
     * 新增收费规则
     */
    public void add(ChargeRule chargeRule) {
        chargeRuleMapper.insert(chargeRule);
    }

    /**
     * 更新收费规则
     */
    public void update(ChargeRule chargeRule) {
        chargeRuleMapper.update(chargeRule);
    }

    /**
     * 删除收费规则
     */
    public void deleteById(Long id) {
        chargeRuleMapper.deleteById(id);
    }
}
