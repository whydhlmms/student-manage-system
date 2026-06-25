package com.student.util;

import com.student.model.Student;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Excel导入导出工具类
 */
public class ExcelUtil {
    
    // Excel表头
    private static final String[] HEADERS = {
        "学号", "姓名", "性别", "年龄", "身份证号", 
        "学院", "班级", "专业", "年级", "家庭住址"
    };
    
    /**
     * 读取Excel文件，解析为学生列表
     * @param file Excel文件
     * @return 学生列表
     */
    public static List<Student> readExcel(File file) throws IOException {
        List<Student> studentList = new ArrayList<>();
        
        try (FileInputStream fis = new FileInputStream(file);
             Workbook workbook = new XSSFWorkbook(fis)) {
            
            Sheet sheet = workbook.getSheetAt(0);
            if (sheet == null) {
                return studentList;
            }
            
            // 从第二行开始读取（第一行是表头）
            int firstRowNum = sheet.getFirstRowNum() + 1;
            int lastRowNum = sheet.getLastRowNum();
            
            for (int i = firstRowNum; i <= lastRowNum; i++) {
                Row row = sheet.getRow(i);
                if (row == null) {
                    continue;
                }
                
                Student student = new Student();
                
                // 学号
                student.setStuNo(getCellStringValue(row.getCell(0)));
                // 姓名
                student.setName(getCellStringValue(row.getCell(1)));
                // 性别
                String genderStr = getCellStringValue(row.getCell(2));
                if ("男".equals(genderStr)) {
                    student.setGender(1);
                } else if ("女".equals(genderStr)) {
                    student.setGender(0);
                }
                // 年龄
                String ageStr = getCellStringValue(row.getCell(3));
                if (ageStr != null && !ageStr.isEmpty()) {
                    try {
                        student.setAge(Integer.parseInt(ageStr));
                    } catch (NumberFormatException e) {
                        // 忽略
                    }
                }
                // 身份证号
                student.setIdCard(getCellStringValue(row.getCell(4)));
                // 学院名称（用于匹配）
                student.setCollegeName(getCellStringValue(row.getCell(5)));
                // 班级名称（用于匹配）
                student.setClassName(getCellStringValue(row.getCell(6)));
                // 专业
                student.setMajor(getCellStringValue(row.getCell(7)));
                // 年级
                student.setGrade(getCellStringValue(row.getCell(8)));
                // 家庭住址
                student.setAddress(getCellStringValue(row.getCell(9)));
                
                studentList.add(student);
            }
        }
        
        return studentList;
    }
    
    /**
     * 将学生列表导出到Excel文件
     * @param studentList 学生列表
     * @param file 目标文件
     */
    public static void writeExcel(List<Student> studentList, File file) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("学生信息");
            
            // 设置列宽
            sheet.setColumnWidth(0, 4000); // 学号
            sheet.setColumnWidth(1, 3000); // 姓名
            sheet.setColumnWidth(2, 2000); // 性别
            sheet.setColumnWidth(3, 2000); // 年龄
            sheet.setColumnWidth(4, 6000); // 身份证号
            sheet.setColumnWidth(5, 5000); // 学院
            sheet.setColumnWidth(6, 4000); // 班级
            sheet.setColumnWidth(7, 5000); // 专业
            sheet.setColumnWidth(8, 3000); // 年级
            sheet.setColumnWidth(9, 8000); // 住址
            
            // 创建表头样式
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setFontHeightInPoints((short) 12);
            headerStyle.setFont(headerFont);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setBorderBottom(BorderStyle.THIN);
            headerStyle.setBorderTop(BorderStyle.THIN);
            headerStyle.setBorderLeft(BorderStyle.THIN);
            headerStyle.setBorderRight(BorderStyle.THIN);
            
            // 创建表头行
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < HEADERS.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(HEADERS[i]);
                cell.setCellStyle(headerStyle);
            }
            
            // 创建数据样式
            CellStyle dataStyle = workbook.createCellStyle();
            dataStyle.setAlignment(HorizontalAlignment.CENTER);
            dataStyle.setBorderBottom(BorderStyle.THIN);
            dataStyle.setBorderTop(BorderStyle.THIN);
            dataStyle.setBorderLeft(BorderStyle.THIN);
            dataStyle.setBorderRight(BorderStyle.THIN);
            
            // 填充数据
            int rowNum = 1;
            for (Student student : studentList) {
                Row row = sheet.createRow(rowNum++);
                
                createCell(row, 0, student.getStuNo(), dataStyle);
                createCell(row, 1, student.getName(), dataStyle);
                createCell(row, 2, student.getGenderStr(), dataStyle);
                createCell(row, 3, student.getAge() != null ? student.getAge().toString() : "", dataStyle);
                createCell(row, 4, student.getIdCard(), dataStyle);
                createCell(row, 5, student.getCollegeName(), dataStyle);
                createCell(row, 6, student.getClassName(), dataStyle);
                createCell(row, 7, student.getMajor(), dataStyle);
                createCell(row, 8, student.getGrade(), dataStyle);
                createCell(row, 9, student.getAddress(), dataStyle);
            }
            
            // 写入文件
            try (FileOutputStream fos = new FileOutputStream(file)) {
                workbook.write(fos);
            }
        }
    }
    
    /**
     * 获取单元格的字符串值
     */
    private static String getCellStringValue(Cell cell) {
        if (cell == null) {
            return "";
        }
        cell.setCellType(CellType.STRING);
        return cell.getStringCellValue().trim();
    }
    
    /**
     * 创建单元格
     */
    private static void createCell(Row row, int column, String value, CellStyle style) {
        Cell cell = row.createCell(column);
        cell.setCellValue(value != null ? value : "");
        cell.setCellStyle(style);
    }
    
    /**
     * 生成导入模板
     */
    public static void generateTemplate(File file) throws IOException {
        writeExcel(new ArrayList<>(), file);
    }
}
