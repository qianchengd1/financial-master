package com.fms.sys.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fms.sys.entity.User;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;
import java.util.Map;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author zhurui
 * @since 2026-03-05
 */
public interface IUserService extends IService<User> {

    Map<String, Object> login(User user);

    Map<String, Object> getUserInfo(String token);

    void logout(String token);

    void addUser(User user);

    void updateUser(User user);

    /**
     * 获取用户列表（分页）
     */
    Page<User> getUserList(String username, String phone, Long pageNo, Long pageSize);

    /**
     * 根据用户ID获取角色名称列表
     */
    List<String> getRoleNamesByUserId(Integer userId);

    /**
     * 用户注册
     */
    boolean register(User user);

    /**
     * 更新用户基本信息
     */
    boolean updateUserInfo(User user);
}
