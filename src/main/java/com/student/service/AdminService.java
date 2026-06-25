package com.student.service;

import com.student.dao.AdminDao;
import com.student.dao.OperationLogDao;
import com.student.model.Admin;
import com.student.model.OperationLog;
import com.student.util.MD5Util;
import com.student.util.SessionManager;

/**
 * 管理员业务逻辑类
 */
public class AdminService {
    
    private final AdminDao adminDao = new AdminDao();
    private final OperationLogDao logDao = new OperationLogDao();
    
    /**
     * 登录
     */
    public Admin login(String username, String password) {
        Admin admin = adminDao.findByUsername(username);
        if (admin == null) {
            return null;
        }
        
        String md5Password = MD5Util.encrypt(password);
        if (!md5Password.equals(admin.getPassword())) {
            return null;
        }
        
        // 记录登录日志
        OperationLog log = new OperationLog();
        log.setAdminId(admin.getAdminId());
        log.setOperateType("登录");
        log.setOperateDetail("管理员登录系统");
        log.setTargetData(username);
        logDao.insert(log);
        
        return admin;
    }
    
    /**
     * 注册
     */
    public boolean register(String username, String password, String realName, String phone) {
        // 检查用户名是否已存在
        if (adminDao.existsByUsername(username)) {
            return false;
        }
        
        Admin admin = new Admin();
        admin.setUsername(username);
        admin.setPassword(MD5Util.encrypt(password));
        admin.setRealName(realName);
        admin.setPhone(phone);
        
        return adminDao.insert(admin);
    }
    
    /**
     * 根据用户名查询
     */
    public Admin findByUsername(String username) {
        return adminDao.findByUsername(username);
    }
    
    /**
     * 根据ID查询
     */
    public Admin findById(Integer adminId) {
        return adminDao.findById(adminId);
    }
    
    /**
     * 更新管理员信息
     */
    public boolean update(Admin admin) {
        boolean result = adminDao.update(admin);
        
        if (result) {
            // 更新会话中的用户信息
            Admin updatedAdmin = adminDao.findById(admin.getAdminId());
            SessionManager.setCurrentAdmin(updatedAdmin);
            
            // 记录操作日志
            OperationLog log = new OperationLog();
            log.setAdminId(SessionManager.getCurrentAdminId());
            log.setOperateType("编辑管理员");
            log.setOperateDetail("修改个人信息");
            log.setTargetData(admin.getUsername());
            logDao.insert(log);
        }
        
        return result;
    }
    
    /**
     * 修改密码
     */
    public boolean changePassword(Integer adminId, String oldPassword, String newPassword) {
        Admin admin = adminDao.findById(adminId);
        if (admin == null) {
            return false;
        }
        
        // 验证旧密码
        String oldMd5 = MD5Util.encrypt(oldPassword);
        if (!oldMd5.equals(admin.getPassword())) {
            return false;
        }
        
        String newMd5 = MD5Util.encrypt(newPassword);
        boolean result = adminDao.updatePassword(adminId, newMd5);
        
        if (result) {
            // 记录操作日志
            OperationLog log = new OperationLog();
            log.setAdminId(adminId);
            log.setOperateType("修改密码");
            log.setOperateDetail("修改登录密码");
            log.setTargetData(admin.getUsername());
            logDao.insert(log);
        }
        
        return result;
    }
    
    /**
     * 检查用户名是否存在
     */
    public boolean existsByUsername(String username) {
        return adminDao.existsByUsername(username);
    }
}
