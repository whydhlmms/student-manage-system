-- ============================================
-- 学籍管理系统 - 数据库建表脚本
-- 数据库：student_manage
-- 字符集：utf8mb4
-- ============================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS student_manage DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE student_manage;

-- ============================================
-- 1. 管理员账号表
-- ============================================
DROP TABLE IF EXISTS admin;
CREATE TABLE admin (
    admin_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '管理员ID',
    username VARCHAR(32) NOT NULL UNIQUE COMMENT '账号',
    password VARCHAR(64) NOT NULL COMMENT '密码（MD5加密）',
    real_name VARCHAR(20) NOT NULL COMMENT '真实姓名',
    avatar_path VARCHAR(255) DEFAULT NULL COMMENT '头像路径',
    phone VARCHAR(11) DEFAULT NULL COMMENT '联系电话',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='管理员账号表';

-- ============================================
-- 2. 学院表
-- ============================================
DROP TABLE IF EXISTS college;
CREATE TABLE college (
    college_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '学院ID',
    college_name VARCHAR(50) NOT NULL UNIQUE COMMENT '学院名称',
    director VARCHAR(20) NOT NULL COMMENT '负责人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学院表';

-- ============================================
-- 3. 班级表
-- ============================================
DROP TABLE IF EXISTS class_info;
CREATE TABLE class_info (
    class_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '班级ID',
    college_id INT NOT NULL COMMENT '所属学院ID',
    class_name VARCHAR(30) NOT NULL UNIQUE COMMENT '班级名称',
    grade VARCHAR(20) NOT NULL COMMENT '年级',
    major VARCHAR(50) NOT NULL COMMENT '专业名称',
    head_teacher VARCHAR(20) NOT NULL COMMENT '班主任',
    max_num INT DEFAULT 30 COMMENT '最大人数',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_class_college_id (college_id),
    FOREIGN KEY (college_id) REFERENCES college(college_id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='班级表';

-- ============================================
-- 4. 学生表
-- ============================================
DROP TABLE IF EXISTS student;
CREATE TABLE student (
    student_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '学生ID',
    stu_no VARCHAR(20) NOT NULL UNIQUE COMMENT '学号（8位）',
    name VARCHAR(20) NOT NULL COMMENT '姓名',
    id_card VARCHAR(18) NOT NULL UNIQUE COMMENT '身份证号',
    address VARCHAR(255) DEFAULT NULL COMMENT '家庭住址',
    gender TINYINT DEFAULT NULL COMMENT '性别（0女1男）',
    age INT DEFAULT NULL COMMENT '年龄',
    class_id INT NOT NULL COMMENT '班级ID',
    college_id INT NOT NULL COMMENT '学院ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_student_stu_no (stu_no),
    INDEX idx_student_class_id (class_id),
    INDEX idx_student_college_id (college_id),
    FOREIGN KEY (class_id) REFERENCES class_info(class_id) ON DELETE RESTRICT,
    FOREIGN KEY (college_id) REFERENCES college(college_id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生表';

-- ============================================
-- 5. 操作日志表
-- ============================================
DROP TABLE IF EXISTS operation_log;
CREATE TABLE operation_log (
    log_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '日志ID',
    admin_id INT DEFAULT NULL COMMENT '操作人ID',
    operate_type VARCHAR(30) NOT NULL COMMENT '操作类型',
    operate_detail TEXT COMMENT '操作详情',
    target_data VARCHAR(100) DEFAULT NULL COMMENT '操作对象',
    operate_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    INDEX idx_log_operate_time (operate_time),
    FOREIGN KEY (admin_id) REFERENCES admin(admin_id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';
