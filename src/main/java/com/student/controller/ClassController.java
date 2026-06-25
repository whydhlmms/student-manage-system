package com.student.controller;

import com.student.model.ClassInfo;
import com.student.model.College;
import com.student.service.ClassInfoService;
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
 * 班级管理页面控制器
 */
public class ClassController {
    
    @FXML
    private TextField searchNameField;
    
    @FXML
    private ComboBox<String> searchCollegeCombo;
    
    @FXML
    private ComboBox<String> searchGradeCombo;
    
    @FXML
    private TableView<ClassInfo> classTable;
    
    @FXML
    private TableColumn<ClassInfo, String> classNameCol;
    
    @FXML
    private TableColumn<ClassInfo, String> gradeCol;
    
    @FXML
    private TableColumn<ClassInfo, String> majorCol;
    
    @FXML
    private TableColumn<ClassInfo, String> collegeNameCol;
    
    @FXML
    private TableColumn<ClassInfo, String> headTeacherCol;
    
    @FXML
    private TableColumn<ClassInfo, Integer> studentCountCol;
    
    @FXML
    private TableColumn<ClassInfo, Integer> maleCountCol;
    
    @FXML
    private TableColumn<ClassInfo, Integer> femaleCountCol;
    
    @FXML
    private TableColumn<ClassInfo, Integer> actionCol;
    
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
    
    private final ClassInfoService classInfoService = new ClassInfoService();
    private final CollegeService collegeService = new CollegeService();
    
    private int currentPage = 1;
    private int pageSize = 20;
    private int totalCount = 0;
    private int totalPages = 0;
    
    private ObservableList<ClassInfo> classList = FXCollections.observableArrayList();
    private ObservableList<String> collegeNameList = FXCollections.observableArrayList();
    
    /**
     * 初始化
     */
    @FXML
    private void initialize() {
        initTableColumns();
        initSearchCombos();
        loadCollegeData();
        loadClassData();
    }
    
    /**
     * 初始化表格列
     */
    private void initTableColumns() {
        classNameCol.setCellValueFactory(new PropertyValueFactory<>("className"));
        gradeCol.setCellValueFactory(new PropertyValueFactory<>("grade"));
        majorCol.setCellValueFactory(new PropertyValueFactory<>("major"));
        collegeNameCol.setCellValueFactory(new PropertyValueFactory<>("collegeName"));
        headTeacherCol.setCellValueFactory(new PropertyValueFactory<>("headTeacher"));
        studentCountCol.setCellValueFactory(new PropertyValueFactory<>("studentCount"));
        maleCountCol.setCellValueFactory(new PropertyValueFactory<>("maleCount"));
        femaleCountCol.setCellValueFactory(new PropertyValueFactory<>("femaleCount"));
        
        // 操作列
        actionCol.setCellValueFactory(cellData -> 
            new SimpleIntegerProperty(cellData.getValue().getClassId()).asObject());
        
        Callback<TableColumn<ClassInfo, Integer>, TableCell<ClassInfo, Integer>> cellFactory = 
            new Callback<TableColumn<ClassInfo, Integer>, TableCell<ClassInfo, Integer>>() {
            @Override
            public TableCell<ClassInfo, Integer> call(final TableColumn<ClassInfo, Integer> param) {
                final TableCell<ClassInfo, Integer> cell = new TableCell<ClassInfo, Integer>() {
                    private final Button editBtn = new Button("编辑");
                    private final Button deleteBtn = new Button("删除");
                    private final HBox btnBox = new HBox(5, editBtn, deleteBtn);
                    
                    {
                        editBtn.getStyleClass().add("btn-link");
                        deleteBtn.getStyleClass().add("btn-link-danger");
                        
                        editBtn.setOnAction(event -> {
                            ClassInfo cls = getTableView().getItems().get(getIndex());
                            handleEdit(cls);
                        });
                        
                        deleteBtn.setOnAction(event -> {
                            ClassInfo cls = getTableView().getItems().get(getIndex());
                            handleDelete(cls);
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
        
        classTable.setItems(classList);
    }
    
    /**
     * 初始化搜索下拉框
     */
    private void initSearchCombos() {
        searchCollegeCombo.setItems(collegeNameList);
        searchGradeCombo.setItems(FXCollections.observableArrayList(
            "全部", "2022级", "2023级", "2024级", "2025级"
        ));
        searchGradeCombo.setValue("全部");
    }
    
    /**
     * 加载学院数据
     */
    private void loadCollegeData() {
        try {
            List<College> colleges = collegeService.findAll();
            collegeNameList.clear();
            collegeNameList.add("全部");
            for (College college : colleges) {
                collegeNameList.add(college.getCollegeName());
            }
            searchCollegeCombo.setValue("全部");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    /**
     * 加载班级数据
     */
    private void loadClassData() {
        try {
            String className = searchNameField.getText().trim();
            String collegeName = searchCollegeCombo.getValue();
            String grade = searchGradeCombo.getValue();
            
            Integer collegeId = null;
            
            if (collegeName != null && !collegeName.equals("全部")) {
                College college = collegeService.findByName(collegeName);
                if (college != null) {
                    collegeId = college.getCollegeId();
                }
            }
            
            // 简化处理：一次性加载所有班级数据，前端分页
            List<ClassInfo> allClasses = classInfoService.findAll();
            
            // 过滤
            if (className != null && !className.isEmpty()) {
                allClasses.removeIf(cls -> !cls.getClassName().contains(className));
            }
            if (collegeId != null) {
                allClasses.removeIf(cls -> !cls.getCollegeId().equals(collegeId));
            }
            if (grade != null && !grade.equals("全部")) {
                allClasses.removeIf(cls -> !cls.getGrade().equals(grade));
            }
            
            totalCount = allClasses.size();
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
            
            classList.clear();
            if (fromIndex < totalCount) {
                classList.addAll(allClasses.subList(fromIndex, toIndex));
            }
            
            updatePaginationInfo();
            
        } catch (Exception e) {
            e.printStackTrace();
            AlertUtil.showError("查询失败", "加载班级数据失败：" + e.getMessage());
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
        loadClassData();
    }
    
    /**
     * 重置
     */
    @FXML
    private void handleReset() {
        searchNameField.clear();
        searchCollegeCombo.setValue("全部");
        searchGradeCombo.setValue("全部");
        currentPage = 1;
        loadClassData();
    }
    
    /**
     * 首页
     */
    @FXML
    private void handleFirstPage() {
        currentPage = 1;
        loadClassData();
    }
    
    /**
     * 上一页
     */
    @FXML
    private void handlePrevPage() {
        if (currentPage > 1) {
            currentPage--;
            loadClassData();
        }
    }
    
    /**
     * 下一页
     */
    @FXML
    private void handleNextPage() {
        if (currentPage < totalPages) {
            currentPage++;
            loadClassData();
        }
    }
    
    /**
     * 末页
     */
    @FXML
    private void handleLastPage() {
        currentPage = totalPages > 0 ? totalPages : 1;
        loadClassData();
    }
    
    /**
     * 新增班级
     */
    @FXML
    private void handleAdd() {
        showClassDialog(null);
    }
    
    /**
     * 编辑班级
     */
    private void handleEdit(ClassInfo cls) {
        showClassDialog(cls);
    }
    
    /**
     * 删除班级
     */
    private void handleDelete(ClassInfo cls) {
        // 检查是否有学生
        if (classInfoService.hasStudents(cls.getClassId())) {
            AlertUtil.showError("删除失败", "该班级下还有学生，不能删除");
            return;
        }
        
        boolean confirmed = AlertUtil.showConfirm("删除确认", 
            "确定要删除班级【" + cls.getClassName() + "】吗？");
        
        if (confirmed) {
            try {
                boolean success = classInfoService.delete(cls.getClassId());
                if (success) {
                    AlertUtil.showSuccess("删除成功", "班级已删除");
                    loadClassData();
                } else {
                    AlertUtil.showError("删除失败", "删除班级失败");
                }
            } catch (Exception e) {
                e.printStackTrace();
                AlertUtil.showError("删除失败", "删除班级失败：" + e.getMessage());
            }
        }
    }
    
    /**
     * 显示班级编辑对话框
     */
    private void showClassDialog(ClassInfo classInfo) {
        Dialog<ClassInfo> dialog = new Dialog<>();
        dialog.setTitle(classInfo == null ? "新增班级" : "编辑班级");
        dialog.setHeaderText(null);
        
        // 创建表单
        TextField classNameField = new TextField();
        classNameField.setPromptText("请输入班级名称");
        TextField gradeField = new TextField();
        gradeField.setPromptText("如：2024级");
        TextField majorField = new TextField();
        majorField.setPromptText("请输入专业名称");
        ComboBox<String> collegeCombo = new ComboBox<>();
        TextField headTeacherField = new TextField();
        headTeacherField.setPromptText("请输入班主任姓名");
        TextField maxNumField = new TextField();
        maxNumField.setPromptText("请输入最大人数");
        
        // 加载学院数据
        try {
            List<College> colleges = collegeService.findAll();
            for (College college : colleges) {
                collegeCombo.getItems().add(college.getCollegeName());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // 如果是编辑，填充数据
        if (classInfo != null) {
            classNameField.setText(classInfo.getClassName());
            classNameField.setDisable(true);
            gradeField.setText(classInfo.getGrade());
            majorField.setText(classInfo.getMajor());
            collegeCombo.setValue(classInfo.getCollegeName());
            headTeacherField.setText(classInfo.getHeadTeacher());
            maxNumField.setText(String.valueOf(classInfo.getMaxNum()));
        }
        
        // 布局
        javafx.scene.layout.GridPane grid = new javafx.scene.layout.GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new javafx.geometry.Insets(20, 150, 10, 10));
        
        grid.add(new Label("班级名称："), 0, 0);
        grid.add(classNameField, 1, 0);
        grid.add(new Label("年级："), 0, 1);
        grid.add(gradeField, 1, 1);
        grid.add(new Label("专业："), 0, 2);
        grid.add(majorField, 1, 2);
        grid.add(new Label("所属学院："), 0, 3);
        grid.add(collegeCombo, 1, 3);
        grid.add(new Label("班主任："), 0, 4);
        grid.add(headTeacherField, 1, 4);
        grid.add(new Label("最大人数："), 0, 5);
        grid.add(maxNumField, 1, 5);
        
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        
        // 结果转换器
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == ButtonType.OK) {
                String className = classNameField.getText().trim();
                String grade = gradeField.getText().trim();
                String major = majorField.getText().trim();
                String collegeName = collegeCombo.getValue();
                String headTeacher = headTeacherField.getText().trim();
                String maxNumStr = maxNumField.getText().trim();
                
                if (className.isEmpty()) {
                    AlertUtil.showError("输入错误", "请输入班级名称");
                    return null;
                }
                if (grade.isEmpty()) {
                    AlertUtil.showError("输入错误", "请输入年级");
                    return null;
                }
                if (major.isEmpty()) {
                    AlertUtil.showError("输入错误", "请输入专业");
                    return null;
                }
                if (collegeName == null) {
                    AlertUtil.showError("输入错误", "请选择学院");
                    return null;
                }
                if (headTeacher.isEmpty()) {
                    AlertUtil.showError("输入错误", "请输入班主任姓名");
                    return null;
                }
                
                ClassInfo cls = new ClassInfo();
                if (classInfo != null) {
                    cls.setClassId(classInfo.getClassId());
                }
                cls.setClassName(className);
                cls.setGrade(grade);
                cls.setMajor(major);
                cls.setHeadTeacher(headTeacher);
                
                try {
                    if (!maxNumStr.isEmpty()) {
                        cls.setMaxNum(Integer.parseInt(maxNumStr));
                    } else {
                        cls.setMaxNum(30);
                    }
                    
                    College college = collegeService.findByName(collegeName);
                    if (college != null) {
                        cls.setCollegeId(college.getCollegeId());
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                
                return cls;
            }
            return null;
        });
        
        // 显示对话框
        java.util.Optional<ClassInfo> result = dialog.showAndWait();
        result.ifPresent(cls -> {
            try {
                boolean success;
                if (classInfo == null) {
                    // 检查班级名称是否已存在
                    if (classInfoService.existsByName(cls.getClassName())) {
                        AlertUtil.showError("添加失败", "该班级名称已存在");
                        return;
                    }
                    success = classInfoService.add(cls);
                } else {
                    success = classInfoService.update(cls);
                }
                
                if (success) {
                    AlertUtil.showSuccess("操作成功", 
                        classInfo == null ? "班级添加成功" : "班级信息更新成功");
                    loadClassData();
                } else {
                    AlertUtil.showError("操作失败", 
                        classInfo == null ? "添加班级失败" : "更新班级信息失败");
                }
            } catch (Exception e) {
                e.printStackTrace();
                AlertUtil.showError("操作失败", "操作失败：" + e.getMessage());
            }
        });
    }
}
