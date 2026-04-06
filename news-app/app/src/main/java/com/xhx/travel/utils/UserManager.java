package com.xhx.travel.utils;

import com.blankj.utilcode.util.CacheDiskUtils;
import com.xhx.travel.api.ApiService;
import com.xhx.travel.bean.User;

/**
 * 用户管理工具类
 * 用于管理用户登录状态和用户信息
 */
public class UserManager {
    
    private static final String KEY_USER_ID = "userId";
    private static final String KEY_USER_NAME = "userName";
    private static final String KEY_USER_EMAIL = "userEmail";
    private static final String KEY_USER_FULL_NAME = "userFullName";
    private static final String KEY_USER_ROLE = "userRole";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";
    
    /**
     * 保存用户登录信息
     */
    public static void saveUserInfo(User user) {
        CacheDiskUtils.getInstance().put(KEY_USER_ID, user.getUserId() != null ? user.getUserId().toString() : "");
        CacheDiskUtils.getInstance().put(KEY_USER_NAME, user.getUserName() != null ? user.getUserName() : "");
        CacheDiskUtils.getInstance().put(KEY_USER_EMAIL, user.getEmail() != null ? user.getEmail() : "");
        CacheDiskUtils.getInstance().put(KEY_USER_FULL_NAME, user.getFullName() != null ? user.getFullName() : "");
        CacheDiskUtils.getInstance().put(KEY_USER_ROLE, user.getRole() != null ? user.getRole() : "");
        CacheDiskUtils.getInstance().put(KEY_IS_LOGGED_IN, "true");
    }

    /**
     * 保存用户登录信息（ApiService.User版本）
     */
    public static void saveUserInfo(ApiService.User user) {
        CacheDiskUtils.getInstance().put(KEY_USER_ID, user.getId() != null ? user.getId().toString() : "");
        CacheDiskUtils.getInstance().put(KEY_USER_NAME, user.getUsername() != null ? user.getUsername() : "");
        CacheDiskUtils.getInstance().put(KEY_USER_EMAIL, user.getEmail() != null ? user.getEmail() : "");
        CacheDiskUtils.getInstance().put(KEY_USER_FULL_NAME, user.getFullName() != null ? user.getFullName() : "");
        CacheDiskUtils.getInstance().put(KEY_USER_ROLE, user.getRole() != null ? user.getRole() : "user");
        CacheDiskUtils.getInstance().put(KEY_IS_LOGGED_IN, "true");
    }
    
    /**
     * 获取当前登录用户信息
     */
    public static User getCurrentUser() {
        if (!isLoggedIn()) {
            return null;
        }

        User user = new User();
        String userIdStr = CacheDiskUtils.getInstance().getString(KEY_USER_ID);
        if (userIdStr != null && !userIdStr.isEmpty()) {
            try {
                user.setUserId(Long.parseLong(userIdStr));
            } catch (NumberFormatException e) {
                // 忽略解析错误
            }
        }
        user.setUserName(CacheDiskUtils.getInstance().getString(KEY_USER_NAME));
        user.setEmail(CacheDiskUtils.getInstance().getString(KEY_USER_EMAIL));
        user.setFullName(CacheDiskUtils.getInstance().getString(KEY_USER_FULL_NAME));
        user.setRole(CacheDiskUtils.getInstance().getString(KEY_USER_ROLE));
        return user;
    }
    
    /**
     * 检查用户是否已登录
     */
    public static boolean isLoggedIn() {
        String isLoggedInStr = CacheDiskUtils.getInstance().getString(KEY_IS_LOGGED_IN);
        return "true".equals(isLoggedInStr);
    }
    
    /**
     * 获取用户ID
     */
    public static Long getUserId() {
        String userIdStr = CacheDiskUtils.getInstance().getString(KEY_USER_ID);
        if (userIdStr != null && !userIdStr.isEmpty()) {
            try {
                return Long.parseLong(userIdStr);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }
    
    /**
     * 获取用户名
     */
    public static String getUserName() {
        return CacheDiskUtils.getInstance().getString(KEY_USER_NAME);
    }
    
    /**
     * 获取用户全名
     */
    public static String getUserFullName() {
        return CacheDiskUtils.getInstance().getString(KEY_USER_FULL_NAME);
    }
    
    /**
     * 获取用户邮箱
     */
    public static String getUserEmail() {
        return CacheDiskUtils.getInstance().getString(KEY_USER_EMAIL);
    }
    
    /**
     * 获取用户角色
     */
    public static String getUserRole() {
        return CacheDiskUtils.getInstance().getString(KEY_USER_ROLE);
    }
    
    /**
     * 检查是否为管理员
     */
    public static boolean isAdmin() {
        return "admin".equals(getUserRole());
    }
    
    /**
     * 用户登出
     */
    public static void logout() {
        CacheDiskUtils.getInstance().put(KEY_USER_ID, "");
        CacheDiskUtils.getInstance().put(KEY_USER_NAME, "");
        CacheDiskUtils.getInstance().put(KEY_USER_EMAIL, "");
        CacheDiskUtils.getInstance().put(KEY_USER_FULL_NAME, "");
        CacheDiskUtils.getInstance().put(KEY_USER_ROLE, "");
        CacheDiskUtils.getInstance().put(KEY_IS_LOGGED_IN, "false");
    }
    
    /**
     * 清除所有用户数据
     */
    public static void clearAllUserData() {
        logout();
    }

    /**
     * 调试方法：打印当前用户信息
     */
    public static void debugPrintUserInfo() {
        System.out.println("=== UserManager Debug Info ===");
        System.out.println("Is Logged In: " + isLoggedIn());
        System.out.println("User ID: " + getUserId());
        System.out.println("User Name: " + getUserName());
        System.out.println("User Email: " + getUserEmail());
        System.out.println("User Full Name: " + getUserFullName());
        System.out.println("User Role: " + getUserRole());
        System.out.println("Is Admin: " + isAdmin());
        System.out.println("===============================");
    }
}
