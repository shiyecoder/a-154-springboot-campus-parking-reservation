package com.parking.mapper;

import com.parking.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户Mapper接口
 */
@Mapper
public interface SysUserMapper {

    /**
     * 根据用户名查询用户
     */
    SysUser findByUsername(@Param("username") String username);

    /**
     * 根据ID查询用户
     */
    SysUser findById(@Param("id") Long id);

    /**
     * 分页查询用户列表（带搜索条件）
     */
    List<SysUser> findList(@Param("username") String username,
                           @Param("realName") String realName,
                           @Param("phone") String phone);

    /**
     * 新增用户
     */
    int insert(SysUser user);

    /**
     * 更新用户信息
     */
    int update(SysUser user);

    /**
     * 删除用户
     */
    int deleteById(@Param("id") Long id);

    /**
     * 更新用户密码
     */
    int updatePassword(@Param("id") Long id, @Param("password") String password);

    /**
     * 更新用户头像
     */
    int updateAvatar(@Param("id") Long id, @Param("avatar") String avatar);

    /**
     * 查询用户总数
     */
    int countTotal();
}
