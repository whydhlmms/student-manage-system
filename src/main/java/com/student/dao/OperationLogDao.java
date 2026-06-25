package com.student.dao;

import com.student.model.OperationLog;
import com.student.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 操作日志数据访问类
 */
public class OperationLogDao {
    
    /**
     * 分页查询操作日志
     */
    public List<OperationLog> findByPage(int page, int pageSize, Integer adminId, 
                                          String operateType, LocalDateTime startTime, LocalDateTime endTime) {
        StringBuilder sql = new StringBuilder(
            "SELECT ol.*, a.username as admin_name " +
            "FROM operation_log ol LEFT JOIN admin a ON ol.admin_id = a.admin_id " +
            "WHERE 1=1 "
        );
        
        List<Object> params = new ArrayList<>();
        
        if (adminId != null && adminId > 0) {
            sql.append("AND ol.admin_id = ? ");
            params.add(adminId);
        }
        if (operateType != null && !operateType.isEmpty()) {
            sql.append("AND ol.operate_type = ? ");
            params.add(operateType);
        }
        if (startTime != null) {
            sql.append("AND ol.operate_time >= ? ");
            params.add(startTime);
        }
        if (endTime != null) {
            sql.append("AND ol.operate_time <= ? ");
            params.add(endTime);
        }
        
        sql.append("ORDER BY ol.operate_time DESC LIMIT ?, ?");
        params.add((page - 1) * pageSize);
        params.add(pageSize);
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<OperationLog> list = new ArrayList<>();
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql.toString());
            for (int i = 0; i < params.size(); i++) {
                pstmt.setObject(i + 1, params.get(i));
            }
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                list.add(extractOperationLog(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeAll(conn, pstmt, rs);
        }
        return list;
    }
    
    /**
     * 查询日志总数
     */
    public int countByCondition(Integer adminId, String operateType, 
                                 LocalDateTime startTime, LocalDateTime endTime) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM operation_log ol WHERE 1=1 ");
        
        List<Object> params = new ArrayList<>();
        
        if (adminId != null && adminId > 0) {
            sql.append("AND ol.admin_id = ? ");
            params.add(adminId);
        }
        if (operateType != null && !operateType.isEmpty()) {
            sql.append("AND ol.operate_type = ? ");
            params.add(operateType);
        }
        if (startTime != null) {
            sql.append("AND ol.operate_time >= ? ");
            params.add(startTime);
        }
        if (endTime != null) {
            sql.append("AND ol.operate_time <= ? ");
            params.add(endTime);
        }
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql.toString());
            for (int i = 0; i < params.size(); i++) {
                pstmt.setObject(i + 1, params.get(i));
            }
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeAll(conn, pstmt, rs);
        }
        return 0;
    }
    
    /**
     * 查询最近的N条日志
     */
    public List<OperationLog> findRecent(int limit) {
        String sql = "SELECT ol.*, a.username as admin_name " +
                     "FROM operation_log ol LEFT JOIN admin a ON ol.admin_id = a.admin_id " +
                     "ORDER BY ol.operate_time DESC LIMIT ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<OperationLog> list = new ArrayList<>();
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, limit);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                list.add(extractOperationLog(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeAll(conn, pstmt, rs);
        }
        return list;
    }
    
    /**
     * 新增操作日志
     */
    public boolean insert(OperationLog log) {
        String sql = "INSERT INTO operation_log (admin_id, operate_type, operate_detail, target_data) " +
                     "VALUES (?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setObject(1, log.getAdminId());
            pstmt.setString(2, log.getOperateType());
            pstmt.setString(3, log.getOperateDetail());
            pstmt.setString(4, log.getTargetData());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.closeAll(conn, pstmt, null);
        }
    }
    
    /**
     * 从ResultSet提取OperationLog对象
     */
    private OperationLog extractOperationLog(ResultSet rs) throws SQLException {
        OperationLog log = new OperationLog();
        log.setLogId(rs.getInt("log_id"));
        log.setAdminId((Integer) rs.getObject("admin_id"));
        log.setOperateType(rs.getString("operate_type"));
        log.setOperateDetail(rs.getString("operate_detail"));
        log.setTargetData(rs.getString("target_data"));
        try {
            log.setOperateTime(rs.getTimestamp("operate_time").toLocalDateTime());
        } catch (SQLException e) {
            // 忽略
        }
        try {
            log.setAdminName(rs.getString("admin_name"));
        } catch (SQLException e) {
            // 忽略
        }
        return log;
    }
}
