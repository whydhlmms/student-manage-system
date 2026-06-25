package com.student.controller;

import com.student.model.College;
import com.student.service.CollegeService;
import com.student.util.AlertUtil;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.util.Callback;

import java.util.List;

/**
 * 学院管理页面控制器
 */
public class CollegeController {
    
    @FXML
    private TextField searchNameField;
    
    @FXML
    private TableView<College> collegeTable;
    
    @FXML
    private TableColumn<College, String> collegeNameCol;
    
    @FXML
    private TableColumn<College, String> directorCol;
    
    @FXML
    private TableColumn<College, Integer> classCountCol;
    
    @FXML
    private TableColumn<College, Integer> studentCountCol;
    
    @FXML
    private TableColumn<College, String> createTimeCol;
    
    @FXML
    private TableColumn<College, Integer> actionCol;
    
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
    
    private final CollegeService collegeService = new CollegeService();
    
    private int currentPage = 1;
    private int pageSize = 20;
    private int totalCount = 0;
    private int totalPages = 0;
    
    private ObservableList<College> collegeList = FXCollections.observableArrayList();
    
    /**
     * 初始化
     */
    @FXML
    private void initialize() {
        initTableColumns();
        loadCollegeData();
    }
    
    /**
     * 初始化表格列
     */
    private void initTableColumns() {
        collegeNameCol.setCellValueFactory(new PropertyValueFactory<>("collegeName"));
        directorCol.setCellValueFactory(new PropertyValueFactory<>("director"));
        classCountCol.setCellValueFactory(new PropertyValueFactory<>("classCount"));
        studentCountCol.setCellValueFactory(new PropertyValueFactory<>("studentCount"));
        createTimeCol.setCellValueFactory(new PropertyValueFactory<>("createTime"));
        
        // 操作列
        actionCol.setCellValueFactory(cellData -> 
            new SimpleIntegerProperty(cellData.getValue().getCollegeId()).asObject());
        
        Callback<TableColumn<College, Integer>, TableCell<College, Integer>> cellFactory = 
            new Callback<TableColumn<College, Integer>, TableCell<College, Integer>>() {
            @Override
            public TableCell<College, Integer> call(final TableColumn<College, Integer> param) {
                final TableCell<College, Integer> cell = new TableCell<College, Integer>() {
                    private final Button editBtn = new Button("编辑");
                    private final Button deleteBtn = new Button("删除");
                    private final HBox btnBox = new HBox(5, editBtn, deleteBtn);
                    
                    {
                        editBtn.getStyleClass().add("btn-link");
                        deleteBtn.getStyleClass().add("btn-link-danger");
                        
                        editBtn.setOnAction(event -> {
                            College college = getTableView().getItems().get(getIndex());
                            handleEdit(college);
                        });
                        
                        deleteBtn.setOnAction(event -> {
                            College college = getTableView().getItems().get(getIndex());
                            handleDelete(college);
                        });
                    }
                    
                    @Override
                    protected void updateItem(Integer item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty) {
                            setGraphic(null);
                        } else {
                            setGraphic(btnBox);
                        }
                    }
                };
                return cell;
            }
        };
        actionCol.setCellFactory(cellFactory);
        
        collegeTable.setItems(collegeList);
    }
    
    /**
     * 加载学院数据
     */
    private void loadCollegeData() {
        try {
            String name = searchNameField.getText().trim();
            
            List<College> allColleges = collegeService.findAll();
            
            // 过滤
            if (name != null && !name.isEmpty()) {
                allColleges.removeIf(college -> !college.getCollegeName().contains(name));
            }
            
            totalCount = allColleges.size();
            totalPages = (totalCount + pageSize - 1) / pageSize;
            
            if (currentPage > totalPages && totalPages > 0) {
                currentPage = totalPages;
            }
            if (currentPage < 1) {
                currentPage = 1;
            }
            
            // 分页
            int fromIndex = (currentPage - 1) * pageSize;
            int toIndex = Math.min(fromIndex + pageSize, totalCount);
            
            collegeList.clear();
            if (fromIndex < totalCount) {
                collegeList.addAll(allColleges.subList(fromIndex, toIndex));
            }
            
            updatePaginationInfo();
            
        } catch (Exception e) {
            e.printStackTrace();
            AlertUtil.showError("查询失败", "加载学院数据失败：" + e.getMessage());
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
        loadCollegeData();
    }
    
    /**
     * 重置
     */
    @FXML
    private void handleReset() {
        searchNameField.clear();
        currentPage = 1;
        loadCollegeData();
    }
    
    /**
     * 首页
     */
    @FXML
    private void handleFirstPage() {
        currentPage = 1;
        loadCollegeData();
    }
    
    /**
     * 上一页
     */
    @FXML
    private void handlePrevPage() {
        if (currentPage > 1) {
            currentPage--;
            loadCollegeData();
        }
    }
    
    /**
     * 下一页
     */
    @FXML
    private void handleNextPage() {
        if (currentPage < totalPages) {
            currentPage++;
            loadCollegeData();
        }
    }
    
    /**
     * 末页
     */
    @FXML
    private void handleLastPage() {
        currentPage = totalPages > 0 ? totalPages : 1;
        loadCollegeData();
    }
    
    /**
     * 新增学院
     */
    @FXML
    private void handleAdd() {
        showCollegeDialog(null);
    }
    
    /**
     * 编辑学院
     */
    private void handleEdit(College college) {
        showCollegeDialog(college);
    }
    
    /**
     * 删除学院
     */
    private void handleDelete(College college) {
        // 检查是否有班级
        if (collegeService.hasClasses(college.getCollegeId())) {
            AlertUtil.showError("删除失败", "该学院下还有班级，不能删除");
            return;
        }
        
        boolean confirmed = AlertUtil.showConfirm("删除确认", 
            "确定要删除学院【" + college.getCollegeName() + "】吗？");
        
        if (confirmed) {
            try {
                boolean success = collegeService.delete(college.getCollegeId());
                if (success) {
                    AlertUtil.showSuccess("删除成功", "学院已删除");
                    loadCollegeData();
                } else {
                    AlertUtil.showError("删除失败", "删除学院失败");
                }
            } catch (Exception e) {
                e.printStackTrace();
                AlertUtil.showError("删除失败", "删除学院失败：" + e.getMessage());
            }
        }
    }
    
    /**
     * 显示学院编辑对话框
     */
    private void showCollegeDialog(College collegeInfo) {
        Dialog<College> dialog = new Dialog<>();
        dialog.setTitle(collegeInfo == null ? "新增学院" : "编辑学院");
        dialog.setHeaderText(null);
        
        // 创建表单
        TextField collegeNameField = new TextField();
        collegeNameField.setPromptText("请输入学院名称");
        TextField directorField = new TextField();
        directorField.setPromptText("请输入负责人姓名");
        
        // 如果是编辑，填充数据
        if (collegeInfo != null) {
            collegeNameField.setText(collegeInfo.getCollegeName());
            collegeNameField.setDisable(true);
            directorField.setText(collegeInfo.getDirector());
        }
        
        // 布局
        javafx.scene.layout.GridPane grid = new javafx.scene.layout.GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new javafx.geometry.Insets(20, 150, 10, 10));
        
        grid.add(new Label("学院名称："), 0, 0);
        grid.add(collegeNameField, 1, 0);
        grid.add(new Label("负责人："), 0, 1);
        grid.add(directorField, 1, 1);
        
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        
        // 结果转换器
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == ButtonType.OK) {
                String collegeName = collegeNameField.getText().trim();
                String director = directorField.getText().trim();
                
                if (collegeName.isEmpty()) {
                    AlertUtil.showError("输入错误", "请输入学院名称");
                    return null;
                }
                if (director.isEmpty()) {
                    AlertUtil.showError("输入错误", "请输入负责人姓名");
                    return null;
                }
                
                College college = new College();
                if (collegeInfo != null) {
                    college.setCollegeId(collegeInfo.getCollegeId());
                }
                college.setCollegeName(collegeName);
                college.setDirector(director);
                
                return college;
            }
            return null;
        });
        
        // 显示对话框
        java.util.Optional<College> result = dialog.showAndWait();
        result.ifPresent(college -> {
            try {
                boolean success;
                if (collegeInfo == null) {
                    // 检查学院名称是否已存在
                    if (collegeService.existsByName(college.getCollegeName())) {
                        AlertUtil.showError("添加失败", "该学院名称已存在");
                        return;
                    }
                    success = collegeService.add(college);
                } else {
                    success = collegeService.update(college);
                }
                
                if (success) {
                    AlertUtil.showSuccess("操作成功", 
                        collegeInfo == null ? "学院添加成功" : "学院信息更新成功");
                    loadCollegeData();
                } else {
                    AlertUtil.showError("操作失败", 
                        collegeInfo == null ? "添加学院失败" : "更新学院信息失败");
                }
            } catch (Exception e) {
                e.printStackTrace();
                AlertUtil.showError("操作失败", "操作失败：" + e.getMessage());
            }
        });
    }
}
