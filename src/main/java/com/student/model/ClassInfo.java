package com.student.model;

/**
 * 班级实体类
 */
public class ClassInfo {
    private Integer classId;
    private Integer collegeId;
    private String className;
    private String grade;
    private String major;
    private String headTeacher;
    private Integer maxNum;
    
    // 额外字段：统计用
    private String collegeName;
    private Integer studentCount;
    private Integer maleCount;
    private Integer femaleCount;

    public ClassInfo() {
    }

    public ClassInfo(String className, String grade, String major, String headTeacher) {
        this.className = className;
        this.grade = grade;
        this.major = major;
        this.headTeacher = headTeacher;
        this.maxNum = 30;
    }

    public Integer getClassId() {
        return classId;
    }

    public void setClassId(Integer classId) {
        this.classId = classId;
    }

    public Integer getCollegeId() {
        return collegeId;
    }

    public void setCollegeId(Integer collegeId) {
        this.collegeId = collegeId;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    public String getMajor() {
        return major;
    }

    public void setMajor(String major) {
        this.major = major;
    }

    public String getHeadTeacher() {
        return headTeacher;
    }

    public void setHeadTeacher(String headTeacher) {
        this.headTeacher = headTeacher;
    }

    public Integer getMaxNum() {
        return maxNum;
    }

    public void setMaxNum(Integer maxNum) {
        this.maxNum = maxNum;
    }

    public String getCollegeName() {
        return collegeName;
    }

    public void setCollegeName(String collegeName) {
        this.collegeName = collegeName;
    }

    public Integer getStudentCount() {
        return studentCount;
    }

    public void setStudentCount(Integer studentCount) {
        this.studentCount = studentCount;
    }

    public Integer getMaleCount() {
        return maleCount;
    }

    public void setMaleCount(Integer maleCount) {
        this.maleCount = maleCount;
    }

    public Integer getFemaleCount() {
        return femaleCount;
    }

    public void setFemaleCount(Integer femaleCount) {
        this.femaleCount = femaleCount;
    }
    
    public String getGenderRatio() {
        if (studentCount == null || studentCount == 0) {
            return "暂无数据";
        }
        int male = maleCount == null ? 0 : maleCount;
        int female = femaleCount == null ? 0 : femaleCount;
        return "男:" + male + " 女:" + female;
    }

    @Override
    public String toString() {
        return className;
    }
}
