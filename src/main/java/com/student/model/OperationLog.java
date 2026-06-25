package com.student.model;

import java.time.LocalDateTime;

/**
 * 操作日志实体类
 */
public class OperationLog {
    private Integer logId;
    private Integer adminId;
    private String operateType;
    private String operateDetail;
    private String targetData;
    private LocalDateTime operateTime;
    
    // 额外字段
    private String adminName;

    public OperationLog() {
    }

    public OperationLog(Integer adminId, String operateType, String operateDetail, String targetData) {
        this.adminId = adminId;
        this.operateType = operateType;
        this.operateDetail = operateDetail;
        this.targetData = targetData;
    }

    public Integer getLogId() {
        return logId;
    }

    public void setLogId(Integer logId) {
        this.logId = logId;
    }

    public Integer getAdminId() {
        return adminId;
    }

    public void setAdminId(Integer adminId) {
        this.adminId = adminId;
    }

    public String getOperateType() {
        return operateType;
    }

    public void setOperateType(String operateType) {
        this.operateType = operateType;
    }

    public String getOperateDetail() {
        return operateDetail;
    }

    public void setOperateDetail(String operateDetail) {
        this.operateDetail = operateDetail;
    }

    public String getTargetData() {
        return targetData;
    }

    public void setTargetData(String targetData) {
        this.targetData = targetData;
    }

    public LocalDateTime getOperateTime() {
        return operateTime;
    }

    public void setOperateTime(LocalDateTime operateTime) {
        this.operateTime = operateTime;
    }

    public String getAdminName() {
        return adminName;
    }

    public void setAdminName(String adminName) {
        this.adminName = adminName;
    }

    @Override
    public String toString() {
        return "OperationLog{" +
                "operateType='" + operateType + '\'' +
                ", targetData='" + targetData + '\'' +
                ", operateTime=" + operateTime +
                '}';
    }
}
