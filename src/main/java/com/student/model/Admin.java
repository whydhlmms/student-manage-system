package com.student.model;

import java.time.LocalDateTime;

/**
 * 管理员实体类
 */
public class Admin {
    private Integer adminId;
    private String username;
    private String password;
    private String realName;
    private String avatarPath;
    private String phone;
    private LocalDateTime createTime;

    public Admin() {
    }

    public Admin(String username, String password, String realName) {
        this.username = username;
        this.password = password;
        this.realName = realName;
    }

    public Integer getAdminId() {
        return adminId;
    }

    public void setAdminId(Integer adminId) {
        this.adminId = adminId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRealName() {
        return realName;
    }

    public void setRealName(String realName) {
        this.realName = realName;
    }

    public String getAvatarPath() {
        return avatarPath;
    }

    public void setAvatarPath(String avatarPath) {
        this.avatarPath = avatarPath;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    @Override
    public String toString() {
        return "Admin{" +
                "adminId=" + adminId +
                ", username='" + username + '\'' +
                ", realName='" + realName + '\'' +
                '}';
    }
}
