package com.campus.logistics.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.logistics.common.BusinessException;
import com.campus.logistics.common.PageResult;
import com.campus.logistics.dto.UserDTO;
import com.campus.logistics.entity.Role;
import com.campus.logistics.entity.User;
import com.campus.logistics.mapper.RoleMapper;
import com.campus.logistics.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;
    private final RoleMapper roleMapper;
    private final PasswordEncoder passwordEncoder;

    public PageResult<User> getUsers(int page, int size, String keyword, Integer roleId, Integer status) {
        IPage<User> pageParam = new Page<>(page, size);
        IPage<User> result = userMapper.selectUserPage(pageParam, keyword, roleId, status);
        return PageResult.of(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }

    public User getUserById(Long id) {
        User user = userMapper.selectUserById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        return user;
    }

    @Transactional
    public void createUser(UserDTO dto) {
        // 检查用户名是否存在
        User existing = userMapper.selectByUsername(dto.getUsername());
        if (existing != null) {
            throw new BusinessException("用户名已存在");
        }

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword() != null ? dto.getPassword() : "123456"));
        user.setRealName(dto.getRealName());
        user.setPhone(dto.getPhone());
        user.setEmail(dto.getEmail());
        user.setStudentNo(dto.getStudentNo());
        user.setRoleId(dto.getRoleId());
        user.setDormRoomId(dto.getDormRoomId());
        user.setAvatar(dto.getAvatar());
        user.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);

        userMapper.insert(user);
        log.info("创建用户成功: {}", user.getUsername());
    }

    @Transactional
    public void updateUser(Long id, UserDTO dto) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 检查用户名是否被其他用户使用
        if (!user.getUsername().equals(dto.getUsername())) {
            User existing = userMapper.selectByUsername(dto.getUsername());
            if (existing != null) {
                throw new BusinessException("用户名已存在");
            }
        }

        user.setUsername(dto.getUsername());
        user.setRealName(dto.getRealName());
        user.setPhone(dto.getPhone());
        user.setEmail(dto.getEmail());
        user.setStudentNo(dto.getStudentNo());
        user.setRoleId(dto.getRoleId());
        user.setDormRoomId(dto.getDormRoomId());
        user.setAvatar(dto.getAvatar());
        if (dto.getStatus() != null) {
            user.setStatus(dto.getStatus());
        }

        userMapper.updateById(user);
        log.info("更新用户成功: {}", user.getUsername());
    }

    @Transactional
    public void deleteUser(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if ("admin".equals(user.getUsername())) {
            throw new BusinessException("不能删除管理员账号");
        }
        userMapper.deleteById(id);
        log.info("删除用户成功: {}", user.getUsername());
    }

    @Transactional
    public void updateStatus(Long id, Integer status) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if ("admin".equals(user.getUsername())) {
            throw new BusinessException("不能禁用管理员账号");
        }
        User updateUser = new User();
        updateUser.setId(id);
        updateUser.setStatus(status);
        userMapper.updateById(updateUser);
        log.info("更新用户状态: {} -> {}", user.getUsername(), status);
    }

    @Transactional
    public void resetPassword(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        User updateUser = new User();
        updateUser.setId(id);
        updateUser.setPassword(passwordEncoder.encode("123456"));
        userMapper.updateById(updateUser);
        log.info("重置用户密码: {}", user.getUsername());
    }

    public List<Role> getRoles() {
        return roleMapper.selectList(new LambdaQueryWrapper<>());
    }
}
