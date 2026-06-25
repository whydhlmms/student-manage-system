package com.student.util;

import com.student.model.Admin;

/**
 * 会话管理工具类
 * 保存当前登录用户信息
 */
public class SessionManager {
    
    private static Admin currentAdmin;
    
    /**
     * 设置当前登录用户
     */
    public static void setCurrentAdmin(Admin admin) {
        currentAdmin = admin;
    }
    
    /**
     * 获取当前登录用户
     */
    public static Admin getCurrentAdmin() {
        return currentAdmin;
    }
    
    /**
     * 获取当前登录用户ID
     */
    public static Integer getCurrentAdminId() {
        return currentAdmin != null ? currentAdmin.getAdminId() : null;
    }
    
    /**
     * 获取当前登录用户名
     */
    public static String getCurrentUsername() {
        return currentAdmin != null ? currentAdmin.getUsername() : "";
    }
    
    /**
     * 获取当前登录用户真实姓名
     */
    public static String getCurrentRealName() {
        return currentAdmin != null ? currentAdmin.getRealName() : "";
    }
    
    /**
     * 判断是否已登录
     */
    public static boolean isLoggedIn() {
        return currentAdmin != null;
    }
    
    /**
     * 退出登录，清除会话
     */
    public static void logout() {
        currentAdmin = null;
    }
}
