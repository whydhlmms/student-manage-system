package com.student.util;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Alert.AlertType;
import javafx.stage.Stage;

import java.util.Optional;

/**
 * 弹窗提示工具类
 */
public class AlertUtil {
    
    /**
     * 信息提示框
     */
    public static void showInfo(String title, String message) {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.getDialogPane().getStylesheets().add(
            AlertUtil.class.getResource("/css/style.css").toExternalForm()
        );
        alert.showAndWait();
    }
    
    /**
     * 错误提示框
     */
    public static void showError(String title, String message) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.getDialogPane().getStylesheets().add(
            AlertUtil.class.getResource("/css/style.css").toExternalForm()
        );
        alert.showAndWait();
    }
    
    /**
     * 警告提示框
     */
    public static void showWarning(String title, String message) {
        Alert alert = new Alert(AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.getDialogPane().getStylesheets().add(
            AlertUtil.class.getResource("/css/style.css").toExternalForm()
        );
        alert.showAndWait();
    }
    
    /**
     * 确认对话框
     * @return 用户点击确定返回true，取消返回false
     */
    public static boolean showConfirm(String title, String message) {
        Alert alert = new Alert(AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.getDialogPane().getStylesheets().add(
            AlertUtil.class.getResource("/css/style.css").toExternalForm()
        );
        
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }
    
    /**
     * 简单信息提示（无标题）
     */
    public static void info(String message) {
        showInfo("提示", message);
    }
    
    /**
     * 简单错误提示（无标题）
     */
    public static void error(String message) {
        showError("错误", message);
    }
    
    /**
     * 简单警告提示（无标题）
     */
    public static void warning(String message) {
        showWarning("警告", message);
    }
    
    /**
     * 简单确认对话框（无标题）
     */
    public static boolean confirm(String message) {
        return showConfirm("确认", message);
    }
}
