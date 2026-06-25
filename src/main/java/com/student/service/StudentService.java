package com.student.service;

import com.student.dao.OperationLogDao;
import com.student.dao.StudentDao;
import com.student.model.OperationLog;
import com.student.model.Student;
import com.student.util.SessionManager;

import java.util.List;

/**
 * 学生业务逻辑类
 */
public class StudentService {
    
    private final StudentDao studentDao = new StudentDao();
    private final OperationLogDao logDao = new OperationLogDao();
    
    /**
     * 分页查询学生列表
     */
    public List<Student> findByPage(int page, int pageSize, String stuNo, String name,
                                     Integer collegeId, Integer classId, Integer gender) {
        return studentDao.findByPage(page, pageSize, stuNo, name, collegeId, classId, gender);
    }
    
    /**
     * 查询学生总数
     */
    public int countByCondition(String stuNo, String name,
                                 Integer collegeId, Integer classId, Integer gender) {
        return studentDao.countByCondition(stuNo, name, collegeId, classId, gender);
    }
    
    /**
     * 根据学号查询
     */
    public Student findByStuNo(String stuNo) {
        return studentDao.findByStuNo(stuNo);
    }
    
    /**
     * 根据ID查询
     */
    public Student findById(Integer studentId) {
        return studentDao.findById(studentId);
    }
    
    /**
     * 根据班级ID查询学生列表
     */
    public List<Student> findByClassId(Integer classId) {
        return studentDao.findByClassId(classId);
    }
    
    /**
     * 新增学生
     */
    public boolean add(Student student) {
        // 检查学号是否已存在
        if (studentDao.existsByStuNo(student.getStuNo())) {
            return false;
        }
        
        // 检查身份证号是否已存在
        if (studentDao.existsByIdCard(student.getIdCard())) {
            return false;
        }
        
        boolean result = studentDao.insert(student);
        
        if (result) {
            // 记录操作日志
            OperationLog log = new OperationLog();
            log.setAdminId(SessionManager.getCurrentAdminId());
            log.setOperateType("新增学生");
            log.setOperateDetail("新增学生：" + student.getName() + "（" + student.getStuNo() + "）");
            log.setTargetData(student.getStuNo());
            logDao.insert(log);
        }
        
        return result;
    }
    
    /**
     * 更新学生信息
     */
    public boolean update(Student student) {
        // 检查身份证号是否与其他学生重复
        Student existStudent = studentDao.findByIdCard(student.getIdCard());
        if (existStudent != null && !existStudent.getStudentId().equals(student.getStudentId())) {
            return false;
        }
        
        boolean result = studentDao.update(student);
        
        if (result) {
            // 记录操作日志
            OperationLog log = new OperationLog();
            log.setAdminId(SessionManager.getCurrentAdminId());
            log.setOperateType("编辑学生");
            log.setOperateDetail("编辑学生：" + student.getName() + "（" + student.getStuNo() + "）");
            log.setTargetData(student.getStuNo());
            logDao.insert(log);
        }
        
        return result;
    }
    
    /**
     * 删除学生
     */
    public boolean delete(Integer studentId) {
        Student student = studentDao.findById(studentId);
        if (student == null) {
            return false;
        }
        
        boolean result = studentDao.delete(studentId);
        
        if (result) {
            // 记录操作日志
            OperationLog log = new OperationLog();
            log.setAdminId(SessionManager.getCurrentAdminId());
            log.setOperateType("删除学生");
            log.setOperateDetail("删除学生：" + student.getName() + "（" + student.getStuNo() + "）");
            log.setTargetData(student.getStuNo());
            logDao.insert(log);
        }
        
        return result;
    }
    
    /**
     * 检查学号是否存在
     */
    public boolean existsByStuNo(String stuNo) {
        return studentDao.existsByStuNo(stuNo);
    }
    
    /**
     * 检查身份证号是否存在
     */
    public boolean existsByIdCard(String idCard) {
        return studentDao.existsByIdCard(idCard);
    }
    
    /**
     * 获取学生总数
     */
    public int countAll() {
        return studentDao.countAll();
    }
    
    /**
     * 获取今日新增学生数
     */
    public int countTodayNew() {
        return studentDao.countTodayNew();
    }
    
    /**
     * 批量导入学生
     */
    public int batchImport(List<Student> studentList) {
        int successCount = studentDao.batchInsert(studentList);
        
        if (successCount > 0) {
            // 记录操作日志
            OperationLog log = new OperationLog();
            log.setAdminId(SessionManager.getCurrentAdminId());
            log.setOperateType("导入学生");
            log.setOperateDetail("批量导入学生，成功导入" + successCount + "人");
            log.setTargetData("共" + studentList.size() + "条数据");
            logDao.insert(log);
        }
        
        return successCount;
    }
    
    /**
     * 导出学生数据
     */
    public List<Student> findForExport(String stuNo, String name,
                                        Integer collegeId, Integer classId, Integer gender) {
        // 查询所有符合条件的数据（不分页）
        return studentDao.findByPage(1, Integer.MAX_VALUE, stuNo, name, collegeId, classId, gender);
    }
    
    /**
     * 记录导出日志
     */
    public void logExport(int count) {
        OperationLog log = new OperationLog();
        log.setAdminId(SessionManager.getCurrentAdminId());
        log.setOperateType("导出学生");
        log.setOperateDetail("导出学生数据，共" + count + "人");
        log.setTargetData("导出" + count + "条数据");
        logDao.insert(log);
    }
}
