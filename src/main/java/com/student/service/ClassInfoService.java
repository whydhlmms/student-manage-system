package com.student.service;

import com.student.dao.ClassInfoDao;
import com.student.dao.OperationLogDao;
import com.student.model.ClassInfo;
import com.student.model.OperationLog;
import com.student.util.SessionManager;

import java.util.List;

/**
 * 班级业务逻辑类
 */
public class ClassInfoService {
    
    private final ClassInfoDao classInfoDao = new ClassInfoDao();
    private final OperationLogDao logDao = new OperationLogDao();
    
    /**
     * 查询所有班级
     */
    public List<ClassInfo> findAll() {
        return classInfoDao.findAll();
    }
    
    /**
     * 根据学院ID查询班级
     */
    public List<ClassInfo> findByCollegeId(Integer collegeId) {
        return classInfoDao.findByCollegeId(collegeId);
    }
    
    /**
     * 根据ID查询
     */
    public ClassInfo findById(Integer classId) {
        return classInfoDao.findById(classId);
    }
    
    /**
     * 根据名称查询
     */
    public ClassInfo findByName(String className) {
        return classInfoDao.findByName(className);
    }
    
    /**
     * 模糊查询（用于Excel导入匹配）
     */
    public ClassInfo findByNameLike(String className) {
        return classInfoDao.findByNameLike(className);
    }
    
    /**
     * 新增班级
     */
    public boolean add(ClassInfo classInfo) {
        // 检查名称是否已存在
        if (classInfoDao.existsByName(classInfo.getClassName())) {
            return false;
        }
        
        boolean result = classInfoDao.insert(classInfo);
        
        if (result) {
            // 记录操作日志
            OperationLog log = new OperationLog();
            log.setAdminId(SessionManager.getCurrentAdminId());
            log.setOperateType("新增班级");
            log.setOperateDetail("新增班级：" + classInfo.getClassName());
            log.setTargetData(classInfo.getClassName());
            logDao.insert(log);
        }
        
        return result;
    }
    
    /**
     * 更新班级
     */
    public boolean update(ClassInfo classInfo) {
        boolean result = classInfoDao.update(classInfo);
        
        if (result) {
            // 记录操作日志
            OperationLog log = new OperationLog();
            log.setAdminId(SessionManager.getCurrentAdminId());
            log.setOperateType("编辑班级");
            log.setOperateDetail("编辑班级：" + classInfo.getClassName());
            log.setTargetData(classInfo.getClassName());
            logDao.insert(log);
        }
        
        return result;
    }
    
    /**
     * 删除班级
     */
    public boolean delete(Integer classId) {
        ClassInfo classInfo = classInfoDao.findById(classId);
        if (classInfo == null) {
            return false;
        }
        
        // 检查是否有学生
        if (classInfoDao.hasStudents(classId)) {
            return false;
        }
        
        boolean result = classInfoDao.delete(classId);
        
        if (result) {
            // 记录操作日志
            OperationLog log = new OperationLog();
            log.setAdminId(SessionManager.getCurrentAdminId());
            log.setOperateType("删除班级");
            log.setOperateDetail("删除班级：" + classInfo.getClassName());
            log.setTargetData(classInfo.getClassName());
            logDao.insert(log);
        }
        
        return result;
    }
    
    /**
     * 检查班级名称是否存在
     */
    public boolean existsByName(String className) {
        return classInfoDao.existsByName(className);
    }
    
    /**
     * 检查班级下是否有学生
     */
    public boolean hasStudents(Integer classId) {
        return classInfoDao.hasStudents(classId);
    }
    
    /**
     * 获取班级总数
     */
    public int countAll() {
        return classInfoDao.countAll();
    }
}
