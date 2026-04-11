package com.fms.sys.service.impl;

import com.fms.common.utils.JwtUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fms.sys.entity.User;
import com.fms.sys.entity.UserRole;
import com.fms.sys.mapper.UserMapper;
import com.fms.sys.service.IUserService;
import com.fms.sys.service.IUserRoleService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fms.common.utils.JwtUtil;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author zhurui
 * @since 2026-03-05
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements IUserService {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private IUserRoleService userRoleService;

    @Override
    public Map<String, Object> login(User user) { //登录逻辑
        //根据用户名和密码查询
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername,user.getUsername());
        wrapper.eq(User::getPassword,user.getPassword());
        User loginUser = this.baseMapper.selectOne(wrapper);
        //结果不为空，则生成token，并将用户信息存入redis
        if(loginUser != null){
            // 使用 JWT 生成 Token
            String token = jwtUtil.createToken(loginUser.getId(), loginUser.getUsername());

            //返回数据
            Map<String, Object> data = new HashMap<>();
            data.put("token", token);
            return data;
        }
        return null;
    }

    @Override
    public Map<String, Object> getUserInfo(String token) {
        // 根据token获取用户信息，解析 JWT
        try {
            Claims claims = jwtUtil.parseToken(token);
            String username = claims.getSubject();
            Integer userId = claims.get("userId", Integer.class);
            
            // 可以直接从数据库查最新的用户信息，或者只返回 Token 里的信息
            // 这里为了获取最新的头像和角色，建议查库
            User loginUser = this.baseMapper.selectById(userId);

            if (loginUser != null) {
                Map<String, Object> data = new HashMap<>();
                data.put("id", loginUser.getId());
                data.put("name", loginUser.getUsername());
                data.put("avatar", loginUser.getAvatar());

                //角色
                List<String> roleList = ((com.fms.sys.mapper.UserMapper) this.baseMapper).getRoleNameByUserId(loginUser.getId());
                data.put("roles", roleList);
                return data;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public void logout(String token) {
        // JWT 是无状态的，服务端无法直接废除。
        // 如果需要强制登出，可以将 Token 加入 Redis 黑名单。
        // 简单实现：这里不做处理，前端清除 Token 即可。
    }

    @Override
    @Transactional
    public void addUser(User user) {
        // 保存用户基本信息
        this.save(user);
        
        // 保存用户角色关系
        if (user.getRoles() != null && !user.getRoles().isEmpty()) {
            for (String roleName : user.getRoles()) {
                // 根据角色名称查询角色ID
                Integer roleId = getRoleIdByRoleName(roleName);
                if (roleId != null) {
                    UserRole userRole = new UserRole();
                    userRole.setUserId(user.getId());
                    userRole.setRoleId(roleId);
                    userRoleService.save(userRole);
                }
            }
        }
    }

    @Override
    @Transactional
    public void updateUser(User user) {
        // 更新用户基本信息
        this.updateById(user);
        
        // 删除用户原有的角色关系
        LambdaQueryWrapper<UserRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserRole::getUserId, user.getId());
        userRoleService.remove(wrapper);
        
        // 保存新的用户角色关系
        if (user.getRoles() != null && !user.getRoles().isEmpty()) {
            for (String roleName : user.getRoles()) {
                // 根据角色名称查询角色ID
                Integer roleId = getRoleIdByRoleName(roleName);
                if (roleId != null) {
                    UserRole userRole = new UserRole();
                    userRole.setUserId(user.getId());
                    userRole.setRoleId(roleId);
                    userRoleService.save(userRole);
                }
            }
        }
    }

    /**
     * 根据角色名称查询角色ID
     */
    private Integer getRoleIdByRoleName(String roleName) {
        // 这里需要注入 RoleService 或者直接查询数据库
        // 为了简化，我们假设角色名称和ID的映射关系
        // admin -> 1, user -> 2
        if ("admin".equals(roleName)) {
            return 1;
        } else if ("user".equals(roleName)) {
            return 2;
        }
        return null;
    }
}
