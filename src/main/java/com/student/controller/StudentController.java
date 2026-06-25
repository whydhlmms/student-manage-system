package com.student.controller;

import com.student.model.ClassInfo;
import com.student.model.College;
import com.student.model.Student;
import com.student.service.ClassInfoService;
import com.student.service.CollegeService;
import com.student.service.StudentService;
import com.student.util.AlertUtil;
import com.student.util.ExcelUtil;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.Callback;

import java.io.File;
import java.util.List;

/**
 * 学生管理页面控制器
 */
public class StudentController {
    
    @FXML
    private TextField searchStuNoField;
    
    @FXML
    private TextField searchNameField;
    
    @FXML
    private ComboBox<String> searchCollegeCombo;
    
    @FXML
    private ComboBox<String> searchClassCombo;
    
    @FXML
    private ComboBox<String> searchGenderCombo;
    
    @FXML
    private TableView<Student> studentTable;
    
    @FXML
    private TableColumn<Student, String> stuNoCol;
    
    @FXML
    private TableColumn<Student, String> nameCol;
    
    @FXML
    private TableColumn<Student, String> genderCol;
    
    @FXML
    private TableColumn<Student, Integer> ageCol;
    
    @FXML
    private TableColumn<Student, String> idCardCol;
    
    @FXML
    private TableColumn<Student, String> majorCol;
    
    @FXML
    private TableColumn<Student, String> classNameCol;
    
    @FXML
    private TableColumn<Student, String> collegeNameCol;
    
    @FXML
    private TableColumn<Student, Integer> actionCol;
    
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
    
    private final StudentService studentService = new StudentService();
    private final CollegeService collegeService = new CollegeService();
    private final ClassInfoService classInfoService = new ClassInfoService();
    
    private int currentPage = 1;
    private int pageSize = 20;
    private int totalCount = 0;
    private int totalPages = 0;
    
    private ObservableList<Student> studentList = FXCollections.observableArrayList();
    private ObservableList<String> collegeNameList = FXCollections.observableArrayList();
    private ObservableList<String> classNameList = FXCollections.observableArrayList();
    
    /**
     * 初始化
     */
    @FXML
    private void initialize() {
        initTableColumns();
        initSearchCombos();
        loadCollegeData();
        loadStudentData();
    }
    
    /**
     * 初始化表格列
     */
    private void initTableColumns() {
        stuNoCol.setCellValueFactory(new PropertyValueFactory<>("stuNo"));
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        genderCol.setCellValueFactory(cellData -> {
            Student student = cellData.getValue();
            return new SimpleStringProperty(student.getGenderStr());
        });
        ageCol.setCellValueFactory(new PropertyValueFactory<>("age"));
        idCardCol.setCellValueFactory(new PropertyValueFactory<>("idCard"));
        majorCol.setCellValueFactory(new PropertyValueFactory<>("major"));
        classNameCol.setCellValueFactory(new PropertyValueFactory<>("className"));
        collegeNameCol.setCellValueFactory(new PropertyValueFactory<>("collegeName"));
        
        // 操作列
        actionCol.setCellValueFactory(cellData -> 
            new SimpleIntegerProperty(cellData.getValue().getStudentId()).asObject());
        
        Callback<TableColumn<Student, Integer>, TableCell<Student, Integer>> cellFactory = 
            new Callback<TableColumn<Student, Integer>, TableCell<Student, Integer>>() {
            @Override
            public TableCell<Student, Integer> call(final TableColumn<Student, Integer> param) {
                final TableCell<Student, Integer> cell = new TableCell<Student, Integer>() {
                    private final Button editBtn = new Button("编辑");
                    private final Button deleteBtn = new Button("删除");
                    private final HBox btnBox = new HBox(5, editBtn, deleteBtn);
                    
                    {
                        editBtn.getStyleClass().add("btn-link");
                        deleteBtn.getStyleClass().add("btn-link-danger");
                        
                        editBtn.setOnAction(event -> {
                            Student student = getTableView().getItems().get(getIndex());
                            handleEdit(student);
                        });
                        
                        deleteBtn.setOnAction(event -> {
                            Student student = getTableView().getItems().get(getIndex());
                            handleDelete(student);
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
        
        studentTable.setItems(studentList);
    }
    
    /**
     * 初始化搜索下拉框
     */
    private void initSearchCombos() {
        searchGenderCombo.setItems(FXCollections.observableArrayList("全部", "男", "女"));
        searchGenderCombo.setValue("全部");
        
        searchCollegeCombo.setItems(collegeNameList);
        searchClassCombo.setItems(classNameList);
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
     * 学院选择变化时加载班级
     */
    @FXML
    private void handleCollegeChange() {
        String collegeName = searchCollegeCombo.getValue();
        classNameList.clear();
        classNameList.add("全部");
        
        if (collegeName != null && !collegeName.equals("全部")) {
            try {
                College college = collegeService.findByName(collegeName);
                if (college != null) {
                    List<ClassInfo> classes = classInfoService.findByCollegeId(college.getCollegeId());
                    for (ClassInfo cls : classes) {
                        classNameList.add(cls.getClassName());
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        searchClassCombo.setValue("全部");
    }
    
    /**
     * 加载学生数据
     */
    private void loadStudentData() {
        try {
            String stuNo = searchStuNoField.getText().trim();
            String name = searchNameField.getText().trim();
            String collegeName = searchCollegeCombo.getValue();
            String className = searchClassCombo.getValue();
            String genderStr = searchGenderCombo.getValue();
            
            Integer collegeId = null;
            Integer classId = null;
            Integer gender = null;
            
            if (collegeName != null && !collegeName.equals("全部")) {
                College college = collegeService.findByName(collegeName);
                if (college != null) {
                    collegeId = college.getCollegeId();
                }
            }
            
            if (className != null && !className.equals("全部")) {
                ClassInfo cls = classInfoService.findByName(className);
                if (cls != null) {
                    classId = cls.getClassId();
                }
            }
            
            if (genderStr != null && !genderStr.equals("全部")) {
                gender = genderStr.equals("男") ? 1 : 0;
            }
            
            // 查询总数
            totalCount = studentService.countByCondition(stuNo, name, collegeId, classId, gender);
            totalPages = (totalCount + pageSize - 1) / pageSize;
            
            if (currentPage > totalPages && totalPages > 0) {
                currentPage = totalPages;
            }
            if (currentPage < 1) {
                currentPage = 1;
            }
            
            // 查询数据
            List<Student> students = studentService.findByPage(currentPage, pageSize, stuNo, name, 
                                                               collegeId, classId, gender);
            studentList.clear();
            studentList.addAll(students);
            
            // 更新分页信息
            updatePaginationInfo();
            
        } catch (Exception e) {
            e.printStackTrace();
            AlertUtil.showError("查询失败", "加载学生数据失败：" + e.getMessage());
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
        loadStudentData();
    }
    
    /**
     * 重置
     */
    @FXML
    private void handleReset() {
        searchStuNoField.clear();
        searchNameField.clear();
        searchCollegeCombo.setValue("全部");
        searchClassCombo.setValue("全部");
        searchGenderCombo.setValue("全部");
        classNameList.clear();
        classNameList.add("全部");
        currentPage = 1;
        loadStudentData();
    }
    
    /**
     * 首页
     */
    @FXML
    private void handleFirstPage() {
        currentPage = 1;
        loadStudentData();
    }
    
    /**
     * 上一页
     */
    @FXML
    private void handlePrevPage() {
        if (currentPage > 1) {
            currentPage--;
            loadStudentData();
        }
    }
    
    /**
     * 下一页
     */
    @FXML
    private void handleNextPage() {
        if (currentPage < totalPages) {
            currentPage++;
            loadStudentData();
        }
    }
    
    /**
     * 末页
     */
    @FXML
    private void handleLastPage() {
        currentPage = totalPages > 0 ? totalPages : 1;
        loadStudentData();
    }
    
    /**
     * 新增学生
     */
    @FXML
    private void handleAdd() {
        showStudentDialog(null);
    }
    
    /**
     * 编辑学生
     */
    private void handleEdit(Student student) {
        showStudentDialog(student);
    }
    
    /**
     * 删除学生
     */
    private void handleDelete(Student student) {
        boolean confirmed = AlertUtil.showConfirm("删除确认", 
            "确定要删除学生【" + student.getName() + "】吗？\n此操作不可恢复！");
        
        if (confirmed) {
            try {
                boolean success = studentService.delete(student.getStudentId());
                if (success) {
                    AlertUtil.showSuccess("删除成功", "学生信息已删除");
                    loadStudentData();
                } else {
                    AlertUtil.showError("删除失败", "删除学生信息失败");
                }
            } catch (Exception e) {
                e.printStackTrace();
                AlertUtil.showError("删除失败", "删除学生信息失败：" + e.getMessage());
            }
        }
    }
    
    /**
     * 显示学生编辑对话框
     */
    private void showStudentDialog(Student student) {
        // 创建自定义对话框
        Dialog<Student> dialog = new Dialog<>();
        dialog.setTitle(student == null ? "新增学生" : "编辑学生");
        dialog.setHeaderText(null);
        
        // 创建表单
        TextField stuNoField = new TextField();
        stuNoField.setPromptText("请输入8位学号");
        TextField nameField = new TextField();
        nameField.setPromptText("请输入姓名");
        ComboBox<String> genderCombo = new ComboBox<>();
        genderCombo.setItems(FXCollections.observableArrayList("男", "女"));
        TextField ageField = new TextField();
        ageField.setPromptText("请输入年龄");
        TextField idCardField = new TextField();
        idCardField.setPromptText("请输入18位身份证号");
        TextField addressField = new TextField();
        addressField.setPromptText("请输入家庭住址");
        ComboBox<String> collegeCombo = new ComboBox<>();
        ComboBox<String> classCombo = new ComboBox<>();
        
        // 加载学院和班级数据
        try {
            List<College> colleges = collegeService.findAll();
            for (College college : colleges) {
                collegeCombo.getItems().add(college.getCollegeName());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        collegeCombo.valueProperty().addListener((obs, oldVal, newVal) -> {
            classCombo.getItems().clear();
            if (newVal != null) {
                try {
                    College college = collegeService.findByName(newVal);
                    if (college != null) {
                        List<ClassInfo> classes = classInfoService.findByCollegeId(college.getCollegeId());
                        for (ClassInfo cls : classes) {
                            classCombo.getItems().add(cls.getClassName());
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
        
        // 如果是编辑，填充数据
        if (student != null) {
            stuNoField.setText(student.getStuNo());
            stuNoField.setDisable(true); // 学号不可修改
            nameField.setText(student.getName());
            genderCombo.setValue(student.getGender() != null && student.getGender() == 1 ? "男" : "女");
            ageField.setText(student.getAge() != null ? String.valueOf(student.getAge()) : "");
            idCardField.setText(student.getIdCard());
            addressField.setText(student.getAddress());
            collegeCombo.setValue(student.getCollegeName());
            classCombo.setValue(student.getClassName());
        }
        
        // 布局
        javafx.scene.layout.GridPane grid = new javafx.scene.layout.GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new javafx.geometry.Insets(20, 150, 10, 10));
        
        grid.add(new Label("学号："), 0, 0);
        grid.add(stuNoField, 1, 0);
        grid.add(new Label("姓名："), 0, 1);
        grid.add(nameField, 1, 1);
        grid.add(new Label("性别："), 0, 2);
        grid.add(genderCombo, 1, 2);
        grid.add(new Label("年龄："), 0, 3);
        grid.add(ageField, 1, 3);
        grid.add(new Label("身份证号："), 0, 4);
        grid.add(idCardField, 1, 4);
        grid.add(new Label("家庭住址："), 0, 5);
        grid.add(addressField, 1, 5);
        grid.add(new Label("所属学院："), 0, 6);
        grid.add(collegeCombo, 1, 6);
        grid.add(new Label("所属班级："), 0, 7);
        grid.add(classCombo, 1, 7);
        
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        
        // 结果转换器
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == ButtonType.OK) {
                // 表单校验
                String stuNo = stuNoField.getText().trim();
                String name = nameField.getText().trim();
                String genderStr = genderCombo.getValue();
                String ageStr = ageField.getText().trim();
                String idCard = idCardField.getText().trim();
                String address = addressField.getText().trim();
                String collegeName = collegeCombo.getValue();
                String className = classCombo.getValue();
                
                if (stuNo.isEmpty()) {
                    AlertUtil.showError("输入错误", "请输入学号");
                    return null;
                }
                if (stuNo.length() != 8) {
                    AlertUtil.showError("输入错误", "学号必须是8位");
                    return null;
                }
                if (name.isEmpty()) {
                    AlertUtil.showError("输入错误", "请输入姓名");
                    return null;
                }
                if (genderStr == null) {
                    AlertUtil.showError("输入错误", "请选择性别");
                    return null;
                }
                if (idCard.isEmpty()) {
                    AlertUtil.showError("输入错误", "请输入身份证号");
                    return null;
                }
                if (idCard.length() != 18) {
                    AlertUtil.showError("输入错误", "身份证号必须是18位");
                    return null;
                }
                if (collegeName == null) {
                    AlertUtil.showError("输入错误", "请选择学院");
                    return null;
                }
                if (className == null) {
                    AlertUtil.showError("输入错误", "请选择班级");
                    return null;
                }
                
                Student s = new Student();
                if (student != null) {
                    s.setStudentId(student.getStudentId());
                }
                s.setStuNo(stuNo);
                s.setName(name);
                s.setGender(genderStr.equals("男") ? 1 : 0);
                s.setIdCard(idCard);
                s.setAddress(address);
                
                try {
                    if (!ageStr.isEmpty()) {
                        s.setAge(Integer.parseInt(ageStr));
                    }
                    
                    College college = collegeService.findByName(collegeName);
                    if (college != null) {
                        s.setCollegeId(college.getCollegeId());
                    }
                    
                    ClassInfo cls = classInfoService.findByName(className);
                    if (cls != null) {
                        s.setClassId(cls.getClassId());
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                
                return s;
            }
            return null;
        });
        
        // 显示对话框
        java.util.Optional<Student> result = dialog.showAndWait();
        result.ifPresent(studentData -> {
            try {
                boolean success;
                if (student == null) {
                    success = studentService.add(studentData);
                } else {
                    success = studentService.update(studentData);
                }
                
                if (success) {
                    AlertUtil.showSuccess("操作成功", 
                        student == null ? "学生添加成功" : "学生信息更新成功");
                    loadStudentData();
                } else {
                    AlertUtil.showError("操作失败", 
                        student == null ? "添加学生失败" : "更新学生信息失败");
                }
            } catch (Exception e) {
                e.printStackTrace();
                AlertUtil.showError("操作失败", "操作失败：" + e.getMessage());
            }
        });
    }
    
    /**
     * 导入Excel
     */
    @FXML
    private void handleImportExcel() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("选择Excel文件");
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Excel文件", "*.xlsx", "*.xls")
        );
        
        Stage stage = (Stage) studentTable.getScene().getWindow();
        File file = fileChooser.showOpenDialog(stage);
        
        if (file != null) {
            try {
                List<Student> students = ExcelUtil.readExcel(file);
                
                if (students.isEmpty()) {
                    AlertUtil.showInfo("导入结果", "Excel文件中没有数据");
                    return;
                }
                
                // 预览数据
                Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                alert.setTitle("导入确认");
                alert.setHeaderText("即将导入 " + students.size() + " 条学生数据");
                alert.setContentText("是否确认导入？\n注意：学号和身份证号重复的数据将被跳过");
                
                java.util.Optional<ButtonType> result = alert.showAndWait();
                if (result.isPresent() && result.get() == ButtonType.OK) {
                    int successCount = studentService.batchImport(students);
                    AlertUtil.showSuccess("导入完成", 
                        "成功导入 " + successCount + " 条数据\n" +
                        "跳过 " + (students.size() - successCount) + " 条重复数据");
                    loadStudentData();
                }
                
            } catch (Exception e) {
                e.printStackTrace();
                AlertUtil.showError("导入失败", "导入Excel失败：" + e.getMessage());
            }
        }
    }
    
    /**
     * 导出Excel
     */
    @FXML
    private void handleExportExcel() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("保存Excel文件");
        fileChooser.setInitialFileName("学生数据.xlsx");
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Excel文件", "*.xlsx")
        );
        
        Stage stage = (Stage) studentTable.getScene().getWindow();
        File file = fileChooser.showSaveDialog(stage);
        
        if (file != null) {
            try {
                // 获取当前筛选条件下的所有数据
                String stuNo = searchStuNoField.getText().trim();
                String name = searchNameField.getText().trim();
                String collegeName = searchCollegeCombo.getValue();
                String className = searchClassCombo.getValue();
                String genderStr = searchGenderCombo.getValue();
                
                Integer collegeId = null;
                Integer classId = null;
                Integer gender = null;
                
                if (collegeName != null && !collegeName.equals("全部")) {
                    College college = collegeService.findByName(collegeName);
                    if (college != null) {
                        collegeId = college.getCollegeId();
                    }
                }
                
                if (className != null && !className.equals("全部")) {
                    ClassInfo cls = classInfoService.findByName(className);
                    if (cls != null) {
                        classId = cls.getClassId();
                    }
                }
                
                if (genderStr != null && !genderStr.equals("全部")) {
                    gender = genderStr.equals("男") ? 1 : 0;
                }
                
                List<Student> students = studentService.findForExport(stuNo, name, collegeId, classId, gender);
                
                if (students.isEmpty()) {
                    AlertUtil.showInfo("导出结果", "没有可导出的数据");
                    return;
                }
                
                ExcelUtil.writeExcel(students, file);
                studentService.logExport(students.size());
                
                AlertUtil.showSuccess("导出成功", "成功导出 " + students.size() + " 条学生数据");
                
            } catch (Exception e) {
                e.printStackTrace();
                AlertUtil.showError("导出失败", "导出Excel失败：" + e.getMessage());
            }
        }
    }
}
