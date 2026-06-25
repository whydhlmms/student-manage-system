package com.student.controller;

import com.student.model.OperationLog;
import com.student.service.ClassInfoService;
import com.student.service.CollegeService;
import com.student.service.OperationLogService;
import com.student.service.StudentService;
import com.student.util.AlertUtil;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 仪表盘页面控制器
 */
public class DashboardController {
    
    @FXML
    private Label totalStudentLabel;
    
    @FXML
    private Label totalClassLabel;
    
    @FXML
    private Label totalCollegeLabel;
    
    @FXML
    private Label todayNewLabel;
    
    @FXML
    private TextField searchStuNoField;
    
    @FXML
    private VBox recentLogList;
    
    private final StudentService studentService = new StudentService();
    private final ClassInfoService classInfoService = new ClassInfoService();
    private final CollegeService collegeService = new CollegeService();
    private final OperationLogService operationLogService = new OperationLogService();
    
    private DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    /**
     * 初始化
     */
    @FXML
    private void initialize() {
        loadStatistics();
        loadRecentLogs();
    }
    
    /**
     * 加载统计数据
     */
    private void loadStatistics() {
        try {
            int totalStudents = studentService.countAll();
            int totalClasses = classInfoService.countAll();
            int totalColleges = collegeService.countAll();
            int todayNew = studentService.countTodayNew();
            
            totalStudentLabel.setText(String.valueOf(totalStudents));
            totalClassLabel.setText(String.valueOf(totalClasses));
            totalCollegeLabel.setText(String.valueOf(totalColleges));
            todayNewLabel.setText(String.valueOf(todayNew));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    /**
     * 加载最近操作日志
     */
    private void loadRecentLogs() {
        try {
            List<OperationLog> logs = operationLogService.findRecent(10);
            recentLogList.getChildren().clear();
            
            if (logs.isEmpty()) {
                Label emptyLabel = new Label("暂无操作记录");
                emptyLabel.getStyleClass().add("log-empty");
                recentLogList.getChildren().add(emptyLabel);
                return;
            }
            
            for (OperationLog log : logs) {
                HBox logItem = new HBox();
                logItem.getStyleClass().add("log-item");
                logItem.setSpacing(15.0);
                
                Label timeLabel = new Label(log.getOperateTime() != null ? 
                    log.getOperateTime().format(dateFormatter) : "");
                timeLabel.getStyleClass().add("log-time");
                timeLabel.setPrefWidth(160);
                
                Label typeLabel = new Label(log.getOperateType());
                typeLabel.getStyleClass().add("log-type");
                typeLabel.setPrefWidth(80);
                
                Label detailLabel = new Label(log.getOperateDetail());
                detailLabel.getStyleClass().add("log-detail");
                detailLabel.setPrefWidth(600);
                
                logItem.getChildren().addAll(timeLabel, typeLabel, detailLabel);
                recentLogList.getChildren().add(logItem);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    /**
     * 搜索学生
     */
    @FXML
    private void handleSearchStudent() {
        String stuNo = searchStuNoField.getText().trim();
        if (stuNo.isEmpty()) {
            AlertUtil.showInfo("提示", "请输入学号");
            return;
        }
        
        // 这里可以跳转到学生管理页面并搜索
        // 由于是在仪表盘，简单显示结果
        try {
            com.student.model.Student student = studentService.findByStuNo(stuNo);
            if (student != null) {
                AlertUtil.showInfo("查询结果", 
                    "学号：" + student.getStuNo() + "\n" +
                    "姓名：" + student.getName() + "\n" +
                    "学院：" + student.getCollegeName() + "\n" +
                    "班级：" + student.getClassName());
            } else {
                AlertUtil.showInfo("查询结果", "未找到该学号的学生");
            }
        } catch (Exception e) {
            e.printStackTrace();
            AlertUtil.showError("查询失败", "查询学生信息失败：" + e.getMessage());
        }
    }
    
    /**
     * 导入Excel
     */
    @FXML
    private void handleImportExcel() {
        AlertUtil.showInfo("提示", "请前往学生管理页面进行Excel导入操作");
    }
    
    /**
     * 导出Excel
     */
    @FXML
    private void handleExportExcel() {
        AlertUtil.showInfo("提示", "请前往学生管理页面进行Excel导出操作");
    }
}
