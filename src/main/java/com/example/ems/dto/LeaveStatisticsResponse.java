package com.example.ems.dto;

public class LeaveStatisticsResponse {

    private Long employeeId;

    private long totalLeaves;

    private long pendingLeaves;

    private long approvedLeaves;

    private long rejectedLeaves;

    public LeaveStatisticsResponse() {
    }

    public LeaveStatisticsResponse(
            Long employeeId,
            long totalLeaves,
            long pendingLeaves,
            long approvedLeaves,
            long rejectedLeaves) {

        this.employeeId = employeeId;
        this.totalLeaves = totalLeaves;
        this.pendingLeaves = pendingLeaves;
        this.approvedLeaves = approvedLeaves;
        this.rejectedLeaves = rejectedLeaves;
    }

    public Long getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
    }

    public long getTotalLeaves() {
        return totalLeaves;
    }

    public void setTotalLeaves(long totalLeaves) {
        this.totalLeaves = totalLeaves;
    }

    public long getPendingLeaves() {
        return pendingLeaves;
    }

    public void setPendingLeaves(long pendingLeaves) {
        this.pendingLeaves = pendingLeaves;
    }

    public long getApprovedLeaves() {
        return approvedLeaves;
    }

    public void setApprovedLeaves(long approvedLeaves) {
        this.approvedLeaves = approvedLeaves;
    }

    public long getRejectedLeaves() {
        return rejectedLeaves;
    }

    public void setRejectedLeaves(long rejectedLeaves) {
        this.rejectedLeaves = rejectedLeaves;
    }
}