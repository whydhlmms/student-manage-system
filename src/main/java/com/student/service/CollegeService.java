package com.student.service;

import com.student.dao.CollegeDao;
import com.student.dao.OperationLogDao;
import com.student.model.College;
import com.student.model.OperationLog;
import com.student.util.SessionManager;

import java.util.List;

/**
 * 学院业务逻辑类
 */
public class CollegeService {
    
    private final CollegeDao collegeDao = new CollegeDao();
    private final OperationLogDao logDao = new OperationLogDao();
    
    /**
     * 查询所有学院
     */
    public List<College> findAll() {
        return collegeDao.findAll();
    }
    
    /**
     * 根据ID查询
     */
    public College findById(Integer collegeId) {
        return collegeDao.findById(collegeId);
    }
    
    /**
     * 根据名称查询
     */
    public College findByName(String collegeName) {
        return collegeDao.findByName(collegeName);
    }
    
    /**
     * 模糊查询（用于Excel导入匹配）
     */
    public College findByNameLike(String collegeName) {
        return collegeDao.findByNameLike(collegeName);
    }
    
    /**
     * 新增学院
     */
    public boolean add(College college) {
        // 检查名称是否已存在
        if (collegeDao.existsByName(college.getCollegeName())) {
            return false;
        }
        
        boolean result = collegeDao.insert(college);
        
        if (result) {
            // 记录操作日志
            OperationLog log = new OperationLog();
            log.setAdminId(SessionManager.getCurrentAdminId());
            log.setOperateType("新增学院");
            log.setOperateDetail("新增学院：" + college.getCollegeName());
            log.setTargetData(college.getCollegeName());
            logDao.insert(log);
        }
        
        return result;
    }
    
    /**
     * 更新学院
     */
    public boolean update(College college) {
        boolean result = collegeDao.update(college);
        
        if (result) {
            // 记录操作日志
            OperationLog log = new OperationLog();
            log.setAdminId(SessionManager.getCurrentAdminId());
            log.setOperateType("编辑学院");
            log.setOperateDetail("编辑学院：" + college.getCollegeName());
            log.setTargetData(college.getCollegeName());
            logDao.insert(log);
        }
        
        return result;
    }
    
    /**
     * 删除学院
     */
    public boolean delete(Integer collegeId) {
        College college = collegeDao.findById(collegeId);
        if (college == null) {
            return false;
        }
        
        // 检查是否有班级
        if (collegeDao.hasClasses(collegeId)) {
            return false;
        }
        
        boolean result = collegeDao.delete(collegeId);
        
        if (result) {
            // 记录操作日志
            OperationLog log = new OperationLog();
            log.setAdminId(SessionManager.getCurrentAdminId());
            log.setOperateType("删除学院");
            log.setOperateDetail("删除学院：" + college.getCollegeName());
            log.setTargetData(college.getCollegeName());
            logDao.insert(log);
        }
        
        return result;
    }
    
    /**
     * 检查学院名称是否存在
     */
    public boolean existsByName(String collegeName) {
        return collegeDao.existsByName(collegeName);
    }
    
    /**
     * 检查学院下是否有班级
     */
    public boolean hasClasses(Integer collegeId) {
        return collegeDao.hasClasses(collegeId);
    }
    
    /**
     * 获取学院总数
     */
    public int countAll() {
        return collegeDao.countAll();
    }
}
