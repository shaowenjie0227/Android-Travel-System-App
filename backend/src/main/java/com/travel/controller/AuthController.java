package com.travel.controller;

import com.travel.entity.User;
import com.travel.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000"})
public class AuthController {

    @Autowired
    private UserService userService;

    // 用户登录
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
        try {
            System.out.println("=== 用户登录请求 ===");
            System.out.println("用户名: " + loginRequest.getUsername());
            
            // 根据用户名或邮箱查找用户
            Optional<User> userOptional = userService.getUserByUsernameOrEmail(loginRequest.getUsername());
            
            if (userOptional.isPresent()) {
                User user = userOptional.get();
                
                // 验证密码（这里简化处理，实际应该使用加密）
                if (user.getPassword().equals(loginRequest.getPassword())) {
                    // 检查用户状态
                    if (!"active".equals(user.getStatus())) {
                        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                                .body(new LoginResponse(false, "账户已被禁用", null));
                    }
                    
                    // 更新最后登录时间
                    userService.updateLastLogin(user.getId());
                    
                    // 不返回密码
                    user.setPassword(null);
                    
                    System.out.println("登录成功: " + user.getUsername());
                    return ResponseEntity.ok(new LoginResponse(true, "登录成功", user));
                } else {
                    System.out.println("密码错误");
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                            .body(new LoginResponse(false, "用户名或密码错误", null));
                }
            } else {
                System.out.println("用户不存在");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(new LoginResponse(false, "用户名或密码错误", null));
            }
        } catch (Exception e) {
            System.err.println("登录失败: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new LoginResponse(false, "登录失败", null));
        }
    }

    // 登录请求类
    public static class LoginRequest {
        private String username;
        private String password;

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }
    }

    // 登录响应类
    public static class LoginResponse {
        private boolean success;
        private String message;
        private User data;

        public LoginResponse(boolean success, String message, User data) {
            this.success = success;
            this.message = message;
            this.data = data;
        }

        public boolean isSuccess() {
            return success;
        }

        public void setSuccess(boolean success) {
            this.success = success;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

        public User getData() {
            return data;
        }

        public void setData(User data) {
            this.data = data;
        }
    }
}
