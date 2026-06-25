package com.student.dao;

import com.student.model.ClassInfo;
import com.student.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 班级数据访问类
 */
public class ClassInfoDao {
    
    /**
     * 查询所有班级
     */
    public List<ClassInfo> findAll() {
        String sql = "SELECT ci.*, c.college_name, " +
                     "(SELECT COUNT(*) FROM student s WHERE s.class_id = ci.class_id) as student_count, " +
                     "(SELECT COUNT(*) FROM student s WHERE s.class_id = ci.class_id AND s.gender = 1) as male_count, " +
                     "(SELECT COUNT(*) FROM student s WHERE s.class_id = ci.class_id AND s.gender = 0) as female_count " +
                     "FROM class_info ci LEFT JOIN college c ON ci.college_id = c.college_id " +
                     "ORDER BY ci.college_id, ci.class_id";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<ClassInfo> list = new ArrayList<>();
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                list.add(extractClassInfo(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeAll(conn, pstmt, rs);
        }
        return list;
    }
    
    /**
     * 根据学院ID查询班级
     */
    public List<ClassInfo> findByCollegeId(Integer collegeId) {
        String sql = "SELECT ci.*, c.college_name, " +
                     "(SELECT COUNT(*) FROM student s WHERE s.class_id = ci.class_id) as student_count " +
                     "FROM class_info ci LEFT JOIN college c ON ci.college_id = c.college_id " +
                     "WHERE ci.college_id = ? ORDER BY ci.class_id";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<ClassInfo> list = new ArrayList<>();
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, collegeId);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                list.add(extractClassInfo(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeAll(conn, pstmt, rs);
        }
        return list;
    }
    
    /**
     * 根据ID查询班级
     */
    public ClassInfo findById(Integer classId) {
        String sql = "SELECT ci.*, c.college_name FROM class_info ci " +
                     "LEFT JOIN college c ON ci.college_id = c.college_id " +
                     "WHERE ci.class_id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, classId);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return extractClassInfo(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeAll(conn, pstmt, rs);
        }
        return null;
    }
    
    /**
     * 根据名称查询班级
     */
    public ClassInfo findByName(String className) {
        String sql = "SELECT ci.*, c.college_name FROM class_info ci " +
                     "LEFT JOIN college c ON ci.college_id = c.college_id " +
                     "WHERE ci.class_name = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, className);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return extractClassInfo(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeAll(conn, pstmt, rs);
        }
        return null;
    }
    
    /**
     * 模糊查询班级（用于Excel导入匹配）
     */
    public ClassInfo findByNameLike(String className) {
        String sql = "SELECT ci.*, c.college_name FROM class_info ci " +
                     "LEFT JOIN college c ON ci.college_id = c.college_id " +
                     "WHERE ci.class_name LIKE ? LIMIT 1";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, "%" + className + "%");
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return extractClassInfo(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeAll(conn, pstmt, rs);
        }
        return null;
    }
    
    /**
     * 新增班级
     */
    public boolean insert(ClassInfo classInfo) {
        String sql = "INSERT INTO class_info (college_id, class_name, grade, major, head_teacher, max_num) VALUES (?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, classInfo.getCollegeId());
            pstmt.setString(2, classInfo.getClassName());
            pstmt.setString(3, classInfo.getGrade());
            pstmt.setString(4, classInfo.getMajor());
            pstmt.setString(5, classInfo.getHeadTeacher());
            pstmt.setInt(6, classInfo.getMaxNum() != null ? classInfo.getMaxNum() : 30);
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.closeAll(conn, pstmt, null);
        }
    }
    
    /**
     * 更新班级
     */
    public boolean update(ClassInfo classInfo) {
        String sql = "UPDATE class_info SET class_name = ?, grade = ?, major = ?, head_teacher = ?, max_num = ? WHERE class_id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, classInfo.getClassName());
            pstmt.setString(2, classInfo.getGrade());
            pstmt.setString(3, classInfo.getMajor());
            pstmt.setString(4, classInfo.getHeadTeacher());
            pstmt.setInt(5, classInfo.getMaxNum());
            pstmt.setInt(6, classInfo.getClassId());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.closeAll(conn, pstmt, null);
        }
    }
    
    /**
     * 删除班级
     */
    public boolean delete(Integer classId) {
        String sql = "DELETE FROM class_info WHERE class_id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, classId);
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.closeAll(conn, pstmt, null);
        }
    }
    
    /**
     * 检查班级名称是否存在
     */
    public boolean existsByName(String className) {
        String sql = "SELECT COUNT(*) FROM class_info WHERE class_name = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, className);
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
     * 检查班级下是否有学生
     */
    public boolean hasStudents(Integer classId) {
        String sql = "SELECT COUNT(*) FROM student WHERE class_id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, classId);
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
     * 获取班级总数
     */
    public int countAll() {
        String sql = "SELECT COUNT(*) FROM class_info";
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
     * 从ResultSet提取ClassInfo对象
     */
    private ClassInfo extractClassInfo(ResultSet rs) throws SQLException {
        ClassInfo classInfo = new ClassInfo();
        classInfo.setClassId(rs.getInt("class_id"));
        classInfo.setCollegeId(rs.getInt("college_id"));
        classInfo.setClassName(rs.getString("class_name"));
        classInfo.setGrade(rs.getString("grade"));
        classInfo.setMajor(rs.getString("major"));
        classInfo.setHeadTeacher(rs.getString("head_teacher"));
        classInfo.setMaxNum(rs.getInt("max_num"));
        try {
            classInfo.setCollegeName(rs.getString("college_name"));
        } catch (SQLException e) {
            // 忽略
        }
        try {
            classInfo.setStudentCount(rs.getInt("student_count"));
        } catch (SQLException e) {
            // 忽略
        }
        try {
            classInfo.setMaleCount(rs.getInt("male_count"));
        } catch (SQLException e) {
            // 忽略
        }
        try {
            classInfo.setFemaleCount(rs.getInt("female_count"));
        } catch (SQLException e) {
            // 忽略
        }
        return classInfo;
    }
}
