package com.parking.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.parking.common.Constants;
import com.parking.common.PageResult;
import com.parking.entity.SysRole;
import com.parking.entity.SysUser;
import com.parking.mapper.SysRoleMapper;
import com.parking.mapper.SysUserMapper;
import com.parking.mapper.SysUserRoleMapper;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 用户管理服务类
 */
@Service
public class SysUserService {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private SysRoleMapper sysRoleMapper;

    @Autowired
    private SysUserRoleMapper sysUserRoleMapper;

    /**
     * 根据用户名查询用户（登录用）
     */
    public SysUser findByUsername(String username) {
        return sysUserMapper.findByUsername(username);
    }

    /**
     * 根据ID查询用户（包含角色信息）
     */
    public SysUser findById(Long id) {
        SysUser user = sysUserMapper.findById(id);
        if (user != null) {
            // 查询用户的角色列表
            List<SysRole> roles = sysRoleMapper.findByUserId(id);
            user.setRoles(roles);
            // 查询用户角色ID列表
            List<Long> roleIds = sysUserRoleMapper.findRoleIdsByUserId(id);
            user.setRoleIds(roleIds);
        }
        return user;
    }

    /**
     * 分页查询用户列表
     * @param pageNum 当前页码
     * @param pageSize 每页大小
     * @param username 用户名（模糊查询）
     * @param realName 真实姓名（模糊查询）
     * @param phone 手机号（模糊查询）
     */
    public PageResult findList(int pageNum, int pageSize, String username, String realName, String phone) {
        // 使用PageHelper进行分页
        PageHelper.startPage(pageNum, pageSize);
        List<SysUser> list = sysUserMapper.findList(username, realName, phone);
        // 查询每个用户的角色信息
        for (SysUser user : list) {
            List<SysRole> roles = sysRoleMapper.findByUserId(user.getId());
            user.setRoles(roles);
            user.setPassword(null); // 不返回密码
        }
        PageInfo<SysUser> pageInfo = new PageInfo<>(list);
        return PageResult.of(pageInfo.getTotal(), pageInfo.getList());
    }

    /**
     * 新增用户
     * 密码进行MD5加密后存储
     */
    @Transactional
    public void add(SysUser user) {
        // 检查用户名是否已存在
        SysUser existing = sysUserMapper.findByUsername(user.getUsername());
        if (existing != null) {
            throw new RuntimeException("用户名已存在");
        }
        // 密码MD5加密
        user.setPassword(DigestUtils.md5Hex(user.getPassword()));
        user.setStatus(Constants.USER_STATUS_ENABLED);
        sysUserMapper.insert(user);
        // 保存用户角色关联
        if (user.getRoleIds() != null && !user.getRoleIds().isEmpty()) {
            sysUserRoleMapper.batchInsert(user.getId(), user.getRoleIds());
        }
    }

    /**
     * 更新用户信息
     */
    @Transactional
    public void update(SysUser user) {
        sysUserMapper.update(user);
        // 更新用户角色关联：先删除旧的，再插入新的
        if (user.getRoleIds() != null) {
            sysUserRoleMapper.deleteByUserId(user.getId());
            if (!user.getRoleIds().isEmpty()) {
                sysUserRoleMapper.batchInsert(user.getId(), user.getRoleIds());
            }
        }
    }

    /**
     * 删除用户
     * 同时删除用户角色关联
     */
    @Transactional
    public void deleteById(Long id) {
        sysUserMapper.deleteById(id);
        sysUserRoleMapper.deleteByUserId(id);
    }

    /**
     * 重置用户密码为默认密码（123456）
     */
    public void resetPassword(Long id) {
        String defaultPwd = DigestUtils.md5Hex(Constants.DEFAULT_PASSWORD);
        sysUserMapper.updatePassword(id, defaultPwd);
    }

    /**
     * 修改用户启用/禁用状态
     */
    public void updateStatus(Long id, Integer status) {
        SysUser user = new SysUser();
        user.setId(id);
        user.setStatus(status);
        sysUserMapper.update(user);
    }

    /**
     * 修改用户密码
     * @param id 用户ID
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     */
    public void updatePassword(Long id, String oldPassword, String newPassword) {
        SysUser user = sysUserMapper.findById(id);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        // 验证旧密码是否正确
        String oldPwdMd5 = DigestUtils.md5Hex(oldPassword);
        if (!oldPwdMd5.equals(user.getPassword())) {
            throw new RuntimeException("旧密码不正确");
        }
        // 更新为新密码
        String newPwdMd5 = DigestUtils.md5Hex(newPassword);
        sysUserMapper.updatePassword(id, newPwdMd5);
    }

    /**
     * 更新用户头像
     */
    public void updateAvatar(Long id, String avatar) {
        sysUserMapper.updateAvatar(id, avatar);
    }

    /**
     * 查询用户总数
     */
    public int countTotal() {
        return sysUserMapper.countTotal();
    }
}
