package com.student.controller;

import com.student.model.Admin;
import com.student.util.AlertUtil;
import com.student.util.SessionManager;
import com.student.util.StageManager;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 主界面控制器
 */
public class MainController {
    
    @FXML
    private Label pageTitle;
    
    @FXML
    private Label currentTimeLabel;
    
    @FXML
    private Label adminNameLabel;
    
    @FXML
    private AnchorPane contentPane;
    
    @FXML
    private HBox menuDashboard;
    
    @FXML
    private HBox menuStudent;
    
    @FXML
    private HBox menuClass;
    
    @FXML
    private HBox menuCollege;
    
    @FXML
    private HBox menuLog;
    
    private Timeline timeTimeline;
    
    /**
     * 初始化
     */
    @FXML
    private void initialize() {
        // 显示当前登录用户
        Admin admin = SessionManager.getCurrentAdmin();
        if (admin != null) {
            adminNameLabel.setText(admin.getRealName());
        }
        
        // 启动实时时间
        startTimeUpdater();
        
        // 默认加载仪表盘页面
        loadDashboardPage();
    }
    
    /**
     * 启动时间更新器
     */
    private void startTimeUpdater() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        timeTimeline = new Timeline(
            new KeyFrame(Duration.seconds(1), event -> {
                currentTimeLabel.setText(LocalDateTime.now().format(formatter));
            })
        );
        timeTimeline.setCycleCount(Timeline.INDEFINITE);
        timeTimeline.play();
    }
    
    /**
     * 重置所有菜单项的激活状态
     */
    private void resetMenuActive() {
        menuDashboard.getStyleClass().remove("menu-item-active");
        menuStudent.getStyleClass().remove("menu-item-active");
        menuClass.getStyleClass().remove("menu-item-active");
        menuCollege.getStyleClass().remove("menu-item-active");
        menuLog.getStyleClass().remove("menu-item-active");
    }
    
    /**
     * 加载仪表盘页面
     */
    @FXML
    private void handleMenuDashboard(MouseEvent event) {
        loadDashboardPage();
    }
    
    private void loadDashboardPage() {
        resetMenuActive();
        menuDashboard.getStyleClass().add("menu-item-active");
        pageTitle.setText("首页仪表盘");
        loadPage("/fxml/dashboard.fxml");
    }
    
    /**
     * 加载学生管理页面
     */
    @FXML
    private void handleMenuStudent(MouseEvent event) {
        resetMenuActive();
        menuStudent.getStyleClass().add("menu-item-active");
        pageTitle.setText("学生管理");
        loadPage("/fxml/student.fxml");
    }
    
    /**
     * 加载班级管理页面
     */
    @FXML
    private void handleMenuClass(MouseEvent event) {
        resetMenuActive();
        menuClass.getStyleClass().add("menu-item-active");
        pageTitle.setText("班级管理");
        loadPage("/fxml/class.fxml");
    }
    
    /**
     * 加载学院管理页面
     */
    @FXML
    private void handleMenuCollege(MouseEvent event) {
        resetMenuActive();
        menuCollege.getStyleClass().add("menu-item-active");
        pageTitle.setText("学院管理");
        loadPage("/fxml/college.fxml");
    }
    
    /**
     * 加载操作日志页面
     */
    @FXML
    private void handleMenuLog(MouseEvent event) {
        resetMenuActive();
        menuLog.getStyleClass().add("menu-item-active");
        pageTitle.setText("操作日志");
        loadPage("/fxml/log.fxml");
    }
    
    /**
     * 加载页面到内容区
     */
    private void loadPage(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            AnchorPane page = loader.load();
            
            // 设置页面自适应
            AnchorPane.setTopAnchor(page, 0.0);
            AnchorPane.setRightAnchor(page, 0.0);
            AnchorPane.setBottomAnchor(page, 0.0);
            AnchorPane.setLeftAnchor(page, 0.0);
            
            contentPane.getChildren().clear();
            contentPane.getChildren().add(page);
        } catch (Exception e) {
            e.printStackTrace();
            AlertUtil.showError("系统错误", "加载页面失败：" + e.getMessage());
        }
    }
    
    /**
     * 退出登录
     */
    @FXML
    private void handleLogout(MouseEvent event) {
        boolean confirmed = AlertUtil.showConfirm("退出确认", "确定要退出登录吗？");
        if (confirmed) {
            // 清除会话
            SessionManager.clear();
            
            // 停止时间更新
            if (timeTimeline != null) {
                timeTimeline.stop();
            }
            
            // 跳转到登录页面
            try {
                Stage currentStage = (Stage) contentPane.getScene().getWindow();
                StageManager.switchScene(currentStage, "/fxml/login.fxml", "学籍管理系统 - 登录", 900, 600);
            } catch (Exception e) {
                e.printStackTrace();
                AlertUtil.showError("系统错误", "退出登录失败：" + e.getMessage());
            }
        }
    }
}
