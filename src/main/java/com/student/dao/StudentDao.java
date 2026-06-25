package com.student.dao;

import com.student.model.Student;
import com.student.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 学生数据访问类
 */
public class StudentDao {
    
    /**
     * 分页查询学生列表
     */
    public List<Student> findByPage(int page, int pageSize, String stuNo, String name, 
                                     Integer collegeId, Integer classId, Integer gender) {
        StringBuilder sql = new StringBuilder(
            "SELECT s.*, c.class_name, col.college_name, ci.major, ci.grade " +
            "FROM student s " +
            "LEFT JOIN class_info c ON s.class_id = c.class_id " +
            "LEFT JOIN college col ON s.college_id = col.college_id " +
            "LEFT JOIN class_info ci ON s.class_id = ci.class_id " +
            "WHERE 1=1 "
        );
        
        List<Object> params = new ArrayList<>();
        
        if (stuNo != null && !stuNo.isEmpty()) {
            sql.append("AND s.stu_no = ? ");
            params.add(stuNo);
        }
        if (name != null && !name.isEmpty()) {
            sql.append("AND s.name LIKE ? ");
            params.add("%" + name + "%");
        }
        if (collegeId != null && collegeId > 0) {
            sql.append("AND s.college_id = ? ");
            params.add(collegeId);
        }
        if (classId != null && classId > 0) {
            sql.append("AND s.class_id = ? ");
            params.add(classId);
        }
        if (gender != null) {
            sql.append("AND s.gender = ? ");
            params.add(gender);
        }
        
        sql.append("ORDER BY s.stu_no LIMIT ?, ?");
        params.add((page - 1) * pageSize);
        params.add(pageSize);
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Student> list = new ArrayList<>();
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql.toString());
            for (int i = 0; i < params.size(); i++) {
                pstmt.setObject(i + 1, params.get(i));
            }
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                list.add(extractStudent(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeAll(conn, pstmt, rs);
        }
        return list;
    }
    
    /**
     * 查询学生总数（用于分页）
     */
    public int countByCondition(String stuNo, String name, 
                                 Integer collegeId, Integer classId, Integer gender) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM student s WHERE 1=1 ");
        
        List<Object> params = new ArrayList<>();
        
        if (stuNo != null && !stuNo.isEmpty()) {
            sql.append("AND s.stu_no = ? ");
            params.add(stuNo);
        }
        if (name != null && !name.isEmpty()) {
            sql.append("AND s.name LIKE ? ");
            params.add("%" + name + "%");
        }
        if (collegeId != null && collegeId > 0) {
            sql.append("AND s.college_id = ? ");
            params.add(collegeId);
        }
        if (classId != null && classId > 0) {
            sql.append("AND s.class_id = ? ");
            params.add(classId);
        }
        if (gender != null) {
            sql.append("AND s.gender = ? ");
            params.add(gender);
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
     * 根据学号查询学生
     */
    public Student findByStuNo(String stuNo) {
        String sql = "SELECT s.*, c.class_name, col.college_name, ci.major, ci.grade " +
                     "FROM student s " +
                     "LEFT JOIN class_info c ON s.class_id = c.class_id " +
                     "LEFT JOIN college col ON s.college_id = col.college_id " +
                     "LEFT JOIN class_info ci ON s.class_id = ci.class_id " +
                     "WHERE s.stu_no = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, stuNo);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return extractStudent(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeAll(conn, pstmt, rs);
        }
        return null;
    }
    
    /**
     * 根据ID查询学生
     */
    public Student findById(Integer studentId) {
        String sql = "SELECT s.*, c.class_name, col.college_name, ci.major, ci.grade " +
                     "FROM student s " +
                     "LEFT JOIN class_info c ON s.class_id = c.class_id " +
                     "LEFT JOIN college col ON s.college_id = col.college_id " +
                     "LEFT JOIN class_info ci ON s.class_id = ci.class_id " +
                     "WHERE s.student_id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, studentId);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return extractStudent(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeAll(conn, pstmt, rs);
        }
        return null;
    }
    
    /**
     * 根据班级ID查询学生列表
     */
    public List<Student> findByClassId(Integer classId) {
        String sql = "SELECT s.*, c.class_name, col.college_name, ci.major, ci.grade " +
                     "FROM student s " +
                     "LEFT JOIN class_info c ON s.class_id = c.class_id " +
                     "LEFT JOIN college col ON s.college_id = col.college_id " +
                     "LEFT JOIN class_info ci ON s.class_id = ci.class_id " +
                     "WHERE s.class_id = ? ORDER BY s.stu_no";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Student> list = new ArrayList<>();
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, classId);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                list.add(extractStudent(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeAll(conn, pstmt, rs);
        }
        return list;
    }
    
    /**
     * 新增学生
     */
    public boolean insert(Student student) {
        String sql = "INSERT INTO student (stu_no, name, id_card, address, gender, age, class_id, college_id) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, student.getStuNo());
            pstmt.setString(2, student.getName());
            pstmt.setString(3, student.getIdCard());
            pstmt.setString(4, student.getAddress());
            pstmt.setObject(5, student.getGender());
            pstmt.setObject(6, student.getAge());
            pstmt.setObject(7, student.getClassId());
            pstmt.setObject(8, student.getCollegeId());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.closeAll(conn, pstmt, null);
        }
    }
    
    /**
     * 更新学生信息
     */
    public boolean update(Student student) {
        String sql = "UPDATE student SET name = ?, id_card = ?, address = ?, gender = ?, age = ?, " +
                     "class_id = ?, college_id = ? WHERE student_id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, student.getName());
            pstmt.setString(2, student.getIdCard());
            pstmt.setString(3, student.getAddress());
            pstmt.setObject(4, student.getGender());
            pstmt.setObject(5, student.getAge());
            pstmt.setObject(6, student.getClassId());
            pstmt.setObject(7, student.getCollegeId());
            pstmt.setInt(8, student.getStudentId());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.closeAll(conn, pstmt, null);
        }
    }
    
    /**
     * 删除学生
     */
    public boolean delete(Integer studentId) {
        String sql = "DELETE FROM student WHERE student_id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, studentId);
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.closeAll(conn, pstmt, null);
        }
    }
    
    /**
     * 检查学号是否存在
     */
    public boolean existsByStuNo(String stuNo) {
        String sql = "SELECT COUNT(*) FROM student WHERE stu_no = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, stuNo);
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
     * 检查身份证号是否存在
     */
    public boolean existsByIdCard(String idCard) {
        String sql = "SELECT COUNT(*) FROM student WHERE id_card = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, idCard);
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
     * 根据身份证号查询学生
     */
    public Student findByIdCard(String idCard) {
        String sql = "SELECT s.*, c.class_name, col.college_name, ci.major, ci.grade " +
                     "FROM student s " +
                     "LEFT JOIN class_info c ON s.class_id = c.class_id " +
                     "LEFT JOIN college col ON s.college_id = col.college_id " +
                     "LEFT JOIN class_info ci ON s.class_id = ci.class_id " +
                     "WHERE s.id_card = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, idCard);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return extractStudent(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeAll(conn, pstmt, rs);
        }
        return null;
    }
    
    /**
     * 获取学生总数
     */
    public int countAll() {
        String sql = "SELECT COUNT(*) FROM student";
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
     * 获取今日新增学生数
     */
    public int countTodayNew() {
        String sql = "SELECT COUNT(*) FROM student WHERE DATE(create_time) = CURDATE()";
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
     * 批量插入学生
     */
    public int batchInsert(List<Student> studentList) {
        String sql = "INSERT INTO student (stu_no, name, id_card, address, gender, age, class_id, college_id) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement pstmt = null;
        int successCount = 0;
        
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);
            pstmt = conn.prepareStatement(sql);
            
            for (Student student : studentList) {
                pstmt.setString(1, student.getStuNo());
                pstmt.setString(2, student.getName());
                pstmt.setString(3, student.getIdCard());
                pstmt.setString(4, student.getAddress());
                pstmt.setObject(5, student.getGender());
                pstmt.setObject(6, student.getAge());
                pstmt.setObject(7, student.getClassId());
                pstmt.setObject(8, student.getCollegeId());
                pstmt.addBatch();
                successCount++;
            }
            
            pstmt.executeBatch();
            conn.commit();
        } catch (SQLException e) {
            e.printStackTrace();
            try {
                if (conn != null) conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            successCount = 0;
        } finally {
            try {
                if (conn != null) conn.setAutoCommit(true);
            } catch (SQLException e) {
                e.printStackTrace();
            }
            DBUtil.closeAll(conn, pstmt, null);
        }
        return successCount;
    }
    
    /**
     * 从ResultSet提取Student对象
     */
    private Student extractStudent(ResultSet rs) throws SQLException {
        Student student = new Student();
        student.setStudentId(rs.getInt("student_id"));
        student.setStuNo(rs.getString("stu_no"));
        student.setName(rs.getString("name"));
        student.setIdCard(rs.getString("id_card"));
        student.setAddress(rs.getString("address"));
        student.setGender((Integer) rs.getObject("gender"));
        student.setAge((Integer) rs.getObject("age"));
        student.setClassId((Integer) rs.getObject("class_id"));
        student.setCollegeId((Integer) rs.getObject("college_id"));
        try {
            student.setCreateTime(rs.getTimestamp("create_time").toLocalDateTime());
        } catch (SQLException e) {
            // 忽略
        }
        try {
            student.setClassName(rs.getString("class_name"));
        } catch (SQLException e) {
            // 忽略
        }
        try {
            student.setCollegeName(rs.getString("college_name"));
        } catch (SQLException e) {
            // 忽略
        }
        try {
            student.setMajor(rs.getString("major"));
        } catch (SQLException e) {
            // 忽略
        }
        try {
            student.setGrade(rs.getString("grade"));
        } catch (SQLException e) {
            // 忽略
        }
        return student;
    }
}
