package com.student.controller;

import com.student.model.Admin;
import com.student.service.AdminService;
import com.student.util.AlertUtil;
import com.student.util.SessionManager;
import com.student.util.StageManager;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;

/**
 * 登录页面控制器
 */
public class LoginController {
    
    @FXML
    private TextField usernameField;
    
    @FXML
    private PasswordField passwordField;
    
    private final AdminService adminService = new AdminService();
    
    /**
     * 处理登录
     */
    @FXML
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();
        
        if (username.isEmpty()) {
            AlertUtil.showError("登录失败", "请输入账号");
            return;
        }
        
        if (password.isEmpty()) {
            AlertUtil.showError("登录失败", "请输入密码");
            return;
        }
        
        Admin admin = adminService.login(username, password);
        
        if (admin != null) {
            // 保存登录状态
            SessionManager.setCurrentAdmin(admin);
            
            // 跳转到主界面
            try {
                Stage currentStage = (Stage) usernameField.getScene().getWindow();
                StageManager.switchScene(currentStage, "/fxml/main.fxml", "学籍管理系统", 1280, 800);
            } catch (Exception e) {
                e.printStackTrace();
                AlertUtil.showError("系统错误", "加载主界面失败：" + e.getMessage());
            }
        } else {
            AlertUtil.showError("登录失败", "账号或密码错误");
        }
    }
    
    /**
     * 跳转到注册页面
     */
    @FXML
    private void handleGoRegister(MouseEvent event) {
        try {
            Stage currentStage = (Stage) usernameField.getScene().getWindow();
            StageManager.switchScene(currentStage, "/fxml/register.fxml", "注册账号", 900, 650);
        } catch (Exception e) {
            e.printStackTrace();
            AlertUtil.showError("系统错误", "加载注册页面失败：" + e.getMessage());
        }
    }
}
