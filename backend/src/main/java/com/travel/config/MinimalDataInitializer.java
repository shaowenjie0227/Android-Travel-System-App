package com.travel.config;

import com.travel.entity.User;
import com.travel.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(2) // 在DatabaseMigration之后执行
public class MinimalDataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Override
    public void run(String... args) throws Exception {
        // 只检查是否有管理员账户，如果没有则创建一个
        if (userRepository.findByUsername("admin").isEmpty()) {
            System.out.println("=== 创建默认管理员账户 ===");
            createDefaultAdmin();
        } else {
            System.out.println("管理员账户已存在，跳过初始化");
        }
    }

    private void createDefaultAdmin() {
        User admin = new User();
        admin.setUsername("admin");
        admin.setPassword("admin123");
        admin.setEmail("admin@travel.com");
        admin.setFullName("系统管理员");
        admin.setPhone("13800138000");
        admin.setRole("admin");
        admin.setStatus("active");
        
        userRepository.save(admin);
        System.out.println("创建默认管理员账户: admin / admin123");
        System.out.println("=== 管理员账户创建完成 ===");
    }
}
