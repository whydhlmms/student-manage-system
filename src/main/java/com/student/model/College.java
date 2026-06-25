package com.student.model;

import java.time.LocalDateTime;

/**
 * 学院实体类
 */
public class College {
    private Integer collegeId;
    private String collegeName;
    private String director;
    private LocalDateTime createTime;
    
    // 额外字段：统计用
    private Integer classCount;
    private Integer studentCount;

    public College() {
    }

    public College(String collegeName, String director) {
        this.collegeName = collegeName;
        this.director = director;
    }

    public Integer getCollegeId() {
        return collegeId;
    }

    public void setCollegeId(Integer collegeId) {
        this.collegeId = collegeId;
    }

    public String getCollegeName() {
        return collegeName;
    }

    public void setCollegeName(String collegeName) {
        this.collegeName = collegeName;
    }

    public String getDirector() {
        return director;
    }

    public void setDirector(String director) {
        this.director = director;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public Integer getClassCount() {
        return classCount;
    }

    public void setClassCount(Integer classCount) {
        this.classCount = classCount;
    }

    public Integer getStudentCount() {
        return studentCount;
    }

    public void setStudentCount(Integer studentCount) {
        this.studentCount = studentCount;
    }

    @Override
    public String toString() {
        return collegeName;
    }
}
