package com.parking.controller;

import com.parking.common.PageResult;
import com.parking.common.Result;
import com.parking.entity.Notice;
import com.parking.entity.SysUser;
import com.parking.service.NoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 公告通知管理控制器
 * 提供公告的增删改查、发布和撤回功能
 */
@RestController
@RequestMapping("/api/notice")
public class NoticeController {

    @Autowired
    private NoticeService noticeService;

    /**
     * 分页查询公告列表（管理端）
     */
    @GetMapping("/list")
    public Result list(@RequestParam(defaultValue = "1") int pageNum,
                       @RequestParam(defaultValue = "10") int pageSize,
                       @RequestParam(required = false) String title,
                       @RequestParam(required = false) Integer status) {
        PageResult pageResult = noticeService.findList(pageNum, pageSize, title, status);
        return Result.success(pageResult);
    }

    /**
     * 查询已发布的公告列表（用户端展示）
     */
    @GetMapping("/published")
    public Result published() {
        List<Notice> notices = noticeService.findPublished();
        return Result.success(notices);
    }

    /**
     * 新增公告
     */
    @PostMapping("/add")
    public Result add(@RequestBody Notice notice,
                      @RequestHeader("Authorization") String token) {
        // 设置发布者为当前登录用户
        SysUser loginUser = AuthController.getLoginUser(token);
        notice.setPublisherId(loginUser.getId());
        noticeService.add(notice);
        return Result.success("新增公告成功");
    }

    /**
     * 更新公告
     */
    @PutMapping("/update")
    public Result update(@RequestBody Notice notice) {
        noticeService.update(notice);
        return Result.success("更新公告成功");
    }

    /**
     * 删除公告
     */
    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Long id) {
        noticeService.deleteById(id);
        return Result.success("删除公告成功");
    }

    /**
     * 发布公告
     */
    @PutMapping("/publish/{id}")
    public Result publish(@PathVariable Long id) {
        noticeService.publish(id);
        return Result.success("公告发布成功");
    }

    /**
     * 撤回公告
     */
    @PutMapping("/revoke/{id}")
    public Result revoke(@PathVariable Long id) {
        noticeService.revoke(id);
        return Result.success("公告已撤回");
    }
}
