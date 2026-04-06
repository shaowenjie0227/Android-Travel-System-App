package com.travel.repository;

import com.travel.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    // 根据用户名查找用户
    Optional<User> findByUsername(String username);
    
    // 根据邮箱查找用户
    Optional<User> findByEmail(String email);
    
    // 根据用户名或邮箱查找用户
    @Query("SELECT u FROM User u WHERE u.username = :usernameOrEmail OR u.email = :usernameOrEmail")
    Optional<User> findByUsernameOrEmail(@Param("usernameOrEmail") String usernameOrEmail);

    // 根据角色查找用户
    List<User> findByRole(String role);

    // 根据状态查找用户
    List<User> findByStatus(String status);

    // 根据角色和状态查找用户
    List<User> findByRoleAndStatus(String role, String status);

    // 根据用户名模糊查询
    List<User> findByUsernameContainingIgnoreCase(String username);

    // 根据全名模糊查询
    List<User> findByFullNameContainingIgnoreCase(String fullName);

    // 根据邮箱模糊查询
    List<User> findByEmailContainingIgnoreCase(String email);

    // 检查用户名是否存在
    boolean existsByUsername(String username);

    // 检查邮箱是否存在
    boolean existsByEmail(String email);

    // 按创建时间倒序排列
    List<User> findAllByOrderByCreatedAtDesc();

    // 按最后登录时间倒序查询用户
    List<User> findAllByOrderByLastLoginDesc();

    // 统计各角色用户数量
    @Query("SELECT u.role, COUNT(u) FROM User u GROUP BY u.role")
    List<Object[]> countUsersByRole();

    // 统计各状态用户数量
    @Query("SELECT u.status, COUNT(u) FROM User u GROUP BY u.status")
    List<Object[]> countUsersByStatus();
}
