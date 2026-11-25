package com.parking.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.parking.common.Constants;
import com.parking.common.PageResult;
import com.parking.entity.ViolationRecord;
import com.parking.mapper.ViolationRecordMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 违规记录管理服务类
 */
@Service
public class ViolationRecordService {

    @Autowired
    private ViolationRecordMapper violationRecordMapper;

    /**
     * 分页查询违规记录列表
     * 管理员传userId=null查全部，普通用户传自己的userId
     */
    public PageResult findList(int pageNum, int pageSize, Long userId, String plateNumber, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<ViolationRecord> list = violationRecordMapper.findList(userId, plateNumber, status);
        PageInfo<ViolationRecord> pageInfo = new PageInfo<>(list);
        return PageResult.of(pageInfo.getTotal(), pageInfo.getList());
    }

    /**
     * 根据ID查询违规记录
     */
    public ViolationRecord findById(Long id) {
        return violationRecordMapper.findById(id);
    }

    /**
     * 新增违规记录（管理员操作）
     */
    public void add(ViolationRecord record) {
        record.setStatus(Constants.VIOLATION_STATUS_UNHANDLED);
        violationRecordMapper.insert(record);
    }

    /**
     * 处理违规记录（管理员操作）
     * 记录处理结果和处理时间
     */
    public void handle(Long id, String handleResult) {
        ViolationRecord record = violationRecordMapper.findById(id);
        if (record == null) {
            throw new RuntimeException("违规记录不存在");
        }
        record.setStatus(Constants.VIOLATION_STATUS_HANDLED);
        record.setHandleResult(handleResult);
        record.setHandleTime(new Date());
        violationRecordMapper.update(record);
    }
}
