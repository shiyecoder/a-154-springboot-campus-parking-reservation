package com.parking.mapper;

import com.parking.entity.Notice;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 公告通知Mapper接口
 */
@Mapper
public interface NoticeMapper {

    /**
     * 分页查询公告列表
     */
    List<Notice> findList(@Param("title") String title, @Param("status") Integer status);

    /**
     * 查询已发布的公告列表
     */
    List<Notice> findPublished();

    /**
     * 根据ID查询公告
     */
    Notice findById(@Param("id") Long id);

    /**
     * 新增公告
     */
    int insert(Notice notice);

    /**
     * 更新公告
     */
    int update(Notice notice);

    /**
     * 删除公告
     */
    int deleteById(@Param("id") Long id);

    /**
     * 更新公告状态
     */
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
}
