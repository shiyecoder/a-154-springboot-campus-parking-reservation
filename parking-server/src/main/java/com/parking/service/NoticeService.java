package com.parking.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.parking.common.Constants;
import com.parking.common.PageResult;
import com.parking.entity.Notice;
import com.parking.mapper.NoticeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 公告通知管理服务类
 */
@Service
public class NoticeService {

    @Autowired
    private NoticeMapper noticeMapper;

    /**
     * 分页查询公告列表
     */
    public PageResult findList(int pageNum, int pageSize, String title, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<Notice> list = noticeMapper.findList(title, status);
        PageInfo<Notice> pageInfo = new PageInfo<>(list);
        return PageResult.of(pageInfo.getTotal(), pageInfo.getList());
    }

    /**
     * 查询已发布的公告列表（用户端使用）
     */
    public List<Notice> findPublished() {
        return noticeMapper.findPublished();
    }

    /**
     * 根据ID查询公告
     */
    public Notice findById(Long id) {
        return noticeMapper.findById(id);
    }

    /**
     * 新增公告（默认状态为草稿）
     */
    public void add(Notice notice) {
        if (notice.getStatus() == null) {
            notice.setStatus(Constants.NOTICE_STATUS_DRAFT);
        }
        noticeMapper.insert(notice);
    }

    /**
     * 更新公告
     */
    public void update(Notice notice) {
        noticeMapper.update(notice);
    }

    /**
     * 删除公告
     */
    public void deleteById(Long id) {
        noticeMapper.deleteById(id);
    }

    /**
     * 发布公告
     * 更新状态为已发布，记录发布时间
     */
    public void publish(Long id) {
        Notice notice = new Notice();
        notice.setId(id);
        notice.setStatus(Constants.NOTICE_STATUS_PUBLISHED);
        notice.setPublishTime(new Date());
        noticeMapper.update(notice);
    }

    /**
     * 撤回公告
     * 更新状态为草稿
     */
    public void revoke(Long id) {
        noticeMapper.updateStatus(id, Constants.NOTICE_STATUS_DRAFT);
    }
}
