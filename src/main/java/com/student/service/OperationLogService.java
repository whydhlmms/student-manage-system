package com.student.service;

import com.student.dao.OperationLogDao;
import com.student.model.OperationLog;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 操作日志业务逻辑类
 */
public class OperationLogService {
    
    private final OperationLogDao operationLogDao = new OperationLogDao();
    
    /**
     * 分页查询操作日志
     */
    public List<OperationLog> findByPage(int page, int pageSize, Integer adminId,
                                          String operateType, LocalDateTime startTime, LocalDateTime endTime) {
        return operationLogDao.findByPage(page, pageSize, adminId, operateType, startTime, endTime);
    }
    
    /**
     * 查询日志总数
     */
    public int countByCondition(Integer adminId, String operateType,
                                 LocalDateTime startTime, LocalDateTime endTime) {
        return operationLogDao.countByCondition(adminId, operateType, startTime, endTime);
    }
    
    /**
     * 查询最近的N条日志
     */
    public List<OperationLog> findRecent(int limit) {
        return operationLogDao.findRecent(limit);
    }
    
    /**
     * 新增操作日志
     */
    public boolean add(OperationLog log) {
        return operationLogDao.insert(log);
    }
}
