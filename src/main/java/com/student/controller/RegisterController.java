package com.student.controller;

import com.student.service.AdminService;
import com.student.util.AlertUtil;
import com.student.util.StageManager;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;

/**
 * 注册页面控制器
 */
public class RegisterController {
    
    @FXML
    private TextField usernameField;
    
    @FXML
    private PasswordField passwordField;
    
    @FXML
    private PasswordField confirmPasswordField;
    
    @FXML
    private TextField realNameField;
    
    @FXML
    private TextField phoneField;
    
    private final AdminService adminService = new AdminService();
    
    /**
     * 处理注册
     */
    @FXML
    private void handleRegister() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();
        String confirmPassword = confirmPasswordField.getText().trim();
        String realName = realNameField.getText().trim();
        String phone = phoneField.getText().trim();
        
        // 表单校验
        if (username.isEmpty()) {
            AlertUtil.showError("注册失败", "请输入账号");
            return;
        }
        
        if (username.length() < 3 || username.length() > 20) {
            AlertUtil.showError("注册失败", "账号长度应为3-20位");
            return;
        }
        
        if (password.isEmpty()) {
            AlertUtil.showError("注册失败", "请输入密码");
            return;
        }
        
        if (password.length() < 6) {
            AlertUtil.showError("注册失败", "密码长度不能少于6位");
            return;
        }
        
        if (!password.equals(confirmPassword)) {
            AlertUtil.showError("注册失败", "两次输入的密码不一致");
            return;
        }
        
        if (realName.isEmpty()) {
            AlertUtil.showError("注册失败", "请输入真实姓名");
            return;
        }
        
        if (phone.isEmpty()) {
            AlertUtil.showError("注册失败", "请输入联系电话");
            return;
        }
        
        if (phone.length() != 11) {
            AlertUtil.showError("注册失败", "请输入正确的11位手机号");
            return;
        }
        
        // 检查用户名是否已存在
        if (adminService.existsByUsername(username)) {
            AlertUtil.showError("注册失败", "该账号已被注册");
            return;
        }
        
        // 执行注册
        boolean success = adminService.register(username, password, realName, phone);
        
        if (success) {
            AlertUtil.showSuccess("注册成功", "注册成功，请使用新账号登录");
            // 跳转到登录页面
            handleGoLogin(null);
        } else {
            AlertUtil.showError("注册失败", "注册失败，请稍后重试");
        }
    }
    
    /**
     * 跳转到登录页面
     */
    @FXML
    private void handleGoLogin(MouseEvent event) {
        try {
            Stage currentStage = (Stage) usernameField.getScene().getWindow();
            StageManager.switchScene(currentStage, "/fxml/login.fxml", "学籍管理系统 - 登录", 900, 600);
        } catch (Exception e) {
            e.printStackTrace();
            AlertUtil.showError("系统错误", "加载登录页面失败：" + e.getMessage());
        }
    }
}
