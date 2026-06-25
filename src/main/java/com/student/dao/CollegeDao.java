package com.student.dao;

import com.student.model.College;
import com.student.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 学院数据访问类
 */
public class CollegeDao {
    
    /**
     * 查询所有学院
     */
    public List<College> findAll() {
        String sql = "SELECT c.*, " +
                     "(SELECT COUNT(*) FROM class_info ci WHERE ci.college_id = c.college_id) as class_count, " +
                     "(SELECT COUNT(*) FROM student s WHERE s.college_id = c.college_id) as student_count " +
                     "FROM college c ORDER BY c.college_id";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<College> list = new ArrayList<>();
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                list.add(extractCollege(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeAll(conn, pstmt, rs);
        }
        return list;
    }
    
    /**
     * 根据ID查询学院
     */
    public College findById(Integer collegeId) {
        String sql = "SELECT * FROM college WHERE college_id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, collegeId);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return extractCollege(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeAll(conn, pstmt, rs);
        }
        return null;
    }
    
    /**
     * 根据名称查询学院
     */
    public College findByName(String collegeName) {
        String sql = "SELECT * FROM college WHERE college_name = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, collegeName);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return extractCollege(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeAll(conn, pstmt, rs);
        }
        return null;
    }
    
    /**
     * 模糊查询学院（用于Excel导入匹配）
     */
    public College findByNameLike(String collegeName) {
        String sql = "SELECT * FROM college WHERE college_name LIKE ? LIMIT 1";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, "%" + collegeName + "%");
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return extractCollege(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeAll(conn, pstmt, rs);
        }
        return null;
    }
    
    /**
     * 新增学院
     */
    public boolean insert(College college) {
        String sql = "INSERT INTO college (college_name, director) VALUES (?, ?)";
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, college.getCollegeName());
            pstmt.setString(2, college.getDirector());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.closeAll(conn, pstmt, null);
        }
    }
    
    /**
     * 更新学院
     */
    public boolean update(College college) {
        String sql = "UPDATE college SET college_name = ?, director = ? WHERE college_id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, college.getCollegeName());
            pstmt.setString(2, college.getDirector());
            pstmt.setInt(3, college.getCollegeId());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.closeAll(conn, pstmt, null);
        }
    }
    
    /**
     * 删除学院
     */
    public boolean delete(Integer collegeId) {
        String sql = "DELETE FROM college WHERE college_id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, collegeId);
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.closeAll(conn, pstmt, null);
        }
    }
    
    /**
     * 检查学院名称是否存在
     */
    public boolean existsByName(String collegeName) {
        String sql = "SELECT COUNT(*) FROM college WHERE college_name = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, collegeName);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeAll(conn, pstmt, rs);
        }
        return false;
    }
    
    /**
     * 检查学院下是否有班级
     */
    public boolean hasClasses(Integer collegeId) {
        String sql = "SELECT COUNT(*) FROM class_info WHERE college_id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, collegeId);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeAll(conn, pstmt, rs);
        }
        return false;
    }
    
    /**
     * 获取学院总数
     */
    public int countAll() {
        String sql = "SELECT COUNT(*) FROM college";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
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
     * 从ResultSet提取College对象
     */
    private College extractCollege(ResultSet rs) throws SQLException {
        College college = new College();
        college.setCollegeId(rs.getInt("college_id"));
        college.setCollegeName(rs.getString("college_name"));
        college.setDirector(rs.getString("director"));
        try {
            college.setCreateTime(rs.getTimestamp("create_time").toLocalDateTime());
        } catch (SQLException e) {
            // 忽略
        }
        try {
            college.setClassCount(rs.getInt("class_count"));
        } catch (SQLException e) {
            // 忽略
        }
        try {
            college.setStudentCount(rs.getInt("student_count"));
        } catch (SQLException e) {
            // 忽略
        }
        return college;
    }
}
