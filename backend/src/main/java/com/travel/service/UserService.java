package com.travel.service;

import com.travel.entity.User;
import com.travel.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    // 获取所有用户
    public List<User> getAllUsers() {
        return userRepository.findAllByOrderByCreatedAtDesc();
    }
    
    // 根据ID获取用户
    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }
    
    // 根据用户名获取用户
    public Optional<User> getUserByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    // 根据邮箱获取用户
    public Optional<User> getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    // 根据用户名或邮箱获取用户
    public Optional<User> getUserByUsernameOrEmail(String usernameOrEmail) {
        return userRepository.findByUsernameOrEmail(usernameOrEmail);
    }

    // 创建新用户
    @Transactional
    public User createUser(User user) {
        // 检查用户名是否已存在
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new RuntimeException("用户名已存在");
        }
        
        // 检查邮箱是否已存在（如果提供了邮箱）
        if (user.getEmail() != null && !user.getEmail().isEmpty() && 
            userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("邮箱已存在");
        }
        
        return userRepository.save(user);
    }
    
    // 更新用户
    @Transactional
    public User updateUser(Long id, User userDetails) {
        Optional<User> optionalUser = userRepository.findById(id);
        if (optionalUser.isPresent()) {
            User user = optionalUser.get();
            
            // 检查用户名是否被其他用户使用
            if (!user.getUsername().equals(userDetails.getUsername()) && 
                userRepository.existsByUsername(userDetails.getUsername())) {
                throw new RuntimeException("用户名已存在");
            }
            
            // 检查邮箱是否被其他用户使用
            if (userDetails.getEmail() != null && !userDetails.getEmail().isEmpty() &&
                !userDetails.getEmail().equals(user.getEmail()) &&
                userRepository.existsByEmail(userDetails.getEmail())) {
                throw new RuntimeException("邮箱已存在");
            }
            
            user.setUsername(userDetails.getUsername());
            if (userDetails.getPassword() != null && !userDetails.getPassword().isEmpty()) {
                user.setPassword(userDetails.getPassword());
            }
            user.setEmail(userDetails.getEmail());
            user.setFullName(userDetails.getFullName());
            user.setPhone(userDetails.getPhone());
            user.setRole(userDetails.getRole());
            user.setStatus(userDetails.getStatus());
            
            return userRepository.save(user);
        }
        return null;
    }
    
    // 删除用户
    @Transactional
    public boolean deleteUser(Long id) {
        if (userRepository.existsById(id)) {
            userRepository.deleteById(id);
            return true;
        }
        return false;
    }

    // 根据角色获取用户
    public List<User> getUsersByRole(String role) {
        return userRepository.findByRole(role);
    }

    // 根据状态获取用户
    public List<User> getUsersByStatus(String status) {
        return userRepository.findByStatus(status);
    }

    // 搜索用户（根据用户名、全名、邮箱）
    public List<User> searchUsers(String keyword) {
        List<User> usersByUsername = userRepository.findByUsernameContainingIgnoreCase(keyword);
        List<User> usersByFullName = userRepository.findByFullNameContainingIgnoreCase(keyword);
        List<User> usersByEmail = userRepository.findByEmailContainingIgnoreCase(keyword);

        // 合并结果并去重
        usersByUsername.addAll(usersByFullName);
        usersByUsername.addAll(usersByEmail);

        return usersByUsername.stream().distinct().toList();
    }

    // 更新用户状态
    @Transactional
    public User updateUserStatus(Long id, String status) {
        Optional<User> optionalUser = userRepository.findById(id);
        if (optionalUser.isPresent()) {
            User user = optionalUser.get();
            user.setStatus(status);
            return userRepository.save(user);
        }
        return null;
    }

    // 更新最后登录时间
    @Transactional
    public void updateLastLogin(Long id) {
        Optional<User> optionalUser = userRepository.findById(id);
        if (optionalUser.isPresent()) {
            User user = optionalUser.get();
            user.updateLastLogin();
            userRepository.save(user);
            System.out.println("更新用户最后登录时间: " + user.getUsername());
        }
    }

    // 修改密码
    @Transactional
    public boolean changePassword(Long userId, String oldPassword, String newPassword) {
        System.out.println("UserService.changePassword - 开始修改密码");

        Optional<User> optionalUser = userRepository.findById(userId);
        if (optionalUser.isEmpty()) {
            System.out.println("用户不存在: " + userId);
            return false;
        }

        User user = optionalUser.get();
        System.out.println("找到用户: " + user.getUsername());

        // 验证旧密码
        if (!user.getPassword().equals(oldPassword)) {
            System.out.println("旧密码验证失败");
            return false;
        }

        // 更新密码
        user.setPassword(newPassword);
        userRepository.save(user);

        System.out.println("密码修改成功");
        return true;
    }

    // 获取用户统计信息
    public Object getUserStats() {
        long totalUsers = userRepository.count();
        List<Object[]> roleStats = userRepository.countUsersByRole();
        List<Object[]> statusStats = userRepository.countUsersByStatus();

        return new Object() {
            public final long total = totalUsers;
            public final List<Object[]> byRole = roleStats;
            public final List<Object[]> byStatus = statusStats;
        };
    }
}
