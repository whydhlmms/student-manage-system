package com.student.controller;

import com.student.model.OperationLog;
import com.student.service.OperationLogService;
import com.student.util.AlertUtil;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.List;

/**
 * 操作日志页面控制器
 */
public class LogController {
    
    @FXML
    private ComboBox<String> searchAdminCombo;
    
    @FXML
    private ComboBox<String> searchTypeCombo;
    
    @FXML
    private TableView<OperationLog> logTable;
    
    @FXML
    private TableColumn<OperationLog, String> operateTimeCol;
    
    @FXML
    private TableColumn<OperationLog, String> adminNameCol;
    
    @FXML
    private TableColumn<OperationLog, String> operateTypeCol;
    
    @FXML
    private TableColumn<OperationLog, String> targetDataCol;
    
    @FXML
    private TableColumn<OperationLog, String> operateDetailCol;
    
    @FXML
    private Label totalCountLabel;
    
    @FXML
    private Button firstPageBtn;
    
    @FXML
    private Button prevPageBtn;
    
    @FXML
    private Button nextPageBtn;
    
    @FXML
    private Button lastPageBtn;
    
    @FXML
    private Label pageInfoLabel;
    
    private final OperationLogService operationLogService = new OperationLogService();
    
    private int currentPage = 1;
    private int pageSize = 20;
    private int totalCount = 0;
    private int totalPages = 0;
    
    private ObservableList<OperationLog> logList = FXCollections.observableArrayList();
    
    /**
     * 初始化
     */
    @FXML
    private void initialize() {
        initTableColumns();
        initSearchCombos();
        loadLogData();
    }
    
    /**
     * 初始化表格列
     */
    private void initTableColumns() {
        operateTimeCol.setCellValueFactory(new PropertyValueFactory<>("operateTime"));
        adminNameCol.setCellValueFactory(new PropertyValueFactory<>("adminName"));
        operateTypeCol.setCellValueFactory(new PropertyValueFactory<>("operateType"));
        targetDataCol.setCellValueFactory(new PropertyValueFactory<>("targetData"));
        operateDetailCol.setCellValueFactory(new PropertyValueFactory<>("operateDetail"));
        
        logTable.setItems(logList);
    }
    
    /**
     * 初始化搜索下拉框
     */
    private void initSearchCombos() {
        searchTypeCombo.setItems(FXCollections.observableArrayList(
            "全部", "登录", "新增学生", "编辑学生", "删除学生", 
            "导入学生", "导出学生", "新增班级", "编辑班级", 
            "删除班级", "新增学院", "编辑学院", "删除学院"
        ));
        searchTypeCombo.setValue("全部");
        
        // 管理员下拉框简化处理，只显示全部
        searchAdminCombo.setItems(FXCollections.observableArrayList("全部"));
        searchAdminCombo.setValue("全部");
    }
    
    /**
     * 加载日志数据
     */
    private void loadLogData() {
        try {
            String adminName = searchAdminCombo.getValue();
            String operateType = searchTypeCombo.getValue();
            
            Integer adminId = null;
            
            if (operateType != null && operateType.equals("全部")) {
                operateType = null;
            }
            
            // 查询总数
            totalCount = operationLogService.countByCondition(adminId, operateType);
            totalPages = (totalCount + pageSize - 1) / pageSize;
            
            if (currentPage > totalPages && totalPages > 0) {
                currentPage = totalPages;
            }
            if (currentPage < 1) {
                currentPage = 1;
            }
            
            // 查询数据
            List<OperationLog> logs = operationLogService.findByPage(
                currentPage, pageSize, adminId, operateType);
            logList.clear();
            logList.addAll(logs);
            
            updatePaginationInfo();
            
        } catch (Exception e) {
            e.printStackTrace();
            AlertUtil.showError("查询失败", "加载日志数据失败：" + e.getMessage());
        }
    }
    
    /**
     * 更新分页信息
     */
    private void updatePaginationInfo() {
        totalCountLabel.setText("共 " + totalCount + " 条数据");
        pageInfoLabel.setText("第 " + currentPage + " / " + (totalPages > 0 ? totalPages : 1) + " 页");
        
        firstPageBtn.setDisable(currentPage <= 1);
        prevPageBtn.setDisable(currentPage <= 1);
        nextPageBtn.setDisable(currentPage >= totalPages || totalPages == 0);
        lastPageBtn.setDisable(currentPage >= totalPages || totalPages == 0);
    }
    
    /**
     * 搜索
     */
    @FXML
    private void handleSearch() {
        currentPage = 1;
        loadLogData();
    }
    
    /**
     * 重置
     */
    @FXML
    private void handleReset() {
        searchAdminCombo.setValue("全部");
        searchTypeCombo.setValue("全部");
        currentPage = 1;
        loadLogData();
    }
    
    /**
     * 首页
     */
    @FXML
    private void handleFirstPage() {
        currentPage = 1;
        loadLogData();
    }
    
    /**
     * 上一页
     */
    @FXML
    private void handlePrevPage() {
        if (currentPage > 1) {
            currentPage--;
            loadLogData();
        }
    }
    
    /**
     * 下一页
     */
    @FXML
    private void handleNextPage() {
        if (currentPage < totalPages) {
            currentPage++;
            loadLogData();
        }
    }
    
    /**
     * 末页
     */
    @FXML
    private void handleLastPage() {
        currentPage = totalPages > 0 ? totalPages : 1;
        loadLogData();
    }
}
