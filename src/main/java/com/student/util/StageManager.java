package com.student.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * 窗口管理工具类
 * 管理所有窗口的切换
 */
public class StageManager {
    
    private static Stage primaryStage;
    private static final Map<String, Stage> stageMap = new HashMap<>();
    
    /**
     * 设置主舞台
     */
    public static void setPrimaryStage(Stage stage) {
        primaryStage = stage;
    }
    
    /**
     * 获取主舞台
     */
    public static Stage getPrimaryStage() {
        return primaryStage;
    }
    
    /**
     * 切换场景（在主舞台中）
     * @param fxmlPath FXML文件路径
     * @param title 窗口标题
     */
    public static void switchScene(String fxmlPath, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(StageManager.class.getResource(fxmlPath));
            Parent root = loader.load();
            Scene scene = new Scene(root);
            scene.getStylesheets().add(StageManager.class.getResource("/css/style.css").toExternalForm());
            
            primaryStage.setTitle(title);
            primaryStage.setScene(scene);
            primaryStage.show();
        } catch (IOException e) {
            e.printStackTrace();
            AlertUtil.error("页面加载失败：" + e.getMessage());
        }
    }
    
    /**
     * 切换场景（带控制器返回）
     */
    public static <T> T switchSceneWithController(String fxmlPath, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(StageManager.class.getResource(fxmlPath));
            Parent root = loader.load();
            Scene scene = new Scene(root);
            scene.getStylesheets().add(StageManager.class.getResource("/css/style.css").toExternalForm());
            
            primaryStage.setTitle(title);
            primaryStage.setScene(scene);
            primaryStage.show();
            
            return loader.getController();
        } catch (IOException e) {
            e.printStackTrace();
            AlertUtil.error("页面加载失败：" + e.getMessage());
            return null;
        }
    }
    
    /**
     * 打开新窗口
     * @param fxmlPath FXML文件路径
     * @param title 窗口标题
     * @return 新窗口的Stage
     */
    public static Stage openNewWindow(String fxmlPath, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(StageManager.class.getResource(fxmlPath));
            Parent root = loader.load();
            Scene scene = new Scene(root);
            scene.getStylesheets().add(StageManager.class.getResource("/css/style.css").toExternalForm());
            
            Stage newStage = new Stage();
            newStage.setTitle(title);
            newStage.setScene(scene);
            newStage.show();
            
            stageMap.put(title, newStage);
            return newStage;
        } catch (IOException e) {
            e.printStackTrace();
            AlertUtil.error("窗口打开失败：" + e.getMessage());
            return null;
        }
    }
    
    /**
     * 关闭窗口
     */
    public static void closeWindow(String title) {
        Stage stage = stageMap.get(title);
        if (stage != null) {
            stage.close();
            stageMap.remove(title);
        }
    }
    
    /**
     * 关闭当前窗口
     */
    public static void closeStage(Stage stage) {
        if (stage != null) {
            stage.close();
        }
    }
    
    /**
     * 加载FXML并返回控制器
     */
    public static <T> T loadFXML(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(StageManager.class.getResource(fxmlPath));
            loader.load();
            return loader.getController();
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * 加载FXML并返回Parent
     */
    public static Parent loadFXMLParent(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(StageManager.class.getResource(fxmlPath));
            return loader.load();
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}
