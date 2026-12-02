package com.example.ems.dto;

import com.example.ems.entity.LeaveType;

public class LeaveAnalyticsDto {

    private LeaveType leaveType;
    private long count;

    public LeaveAnalyticsDto() {
    }

    public LeaveAnalyticsDto(
            LeaveType leaveType,
            long count) {

        this.leaveType = leaveType;
        this.count = count;
    }

    public LeaveType getLeaveType() {
        return leaveType;
    }

    public void setLeaveType(LeaveType leaveType) {
        this.leaveType = leaveType;
    }

    public long getCount() {
        return count;
    }

    public void setCount(long count) {
        this.count = count;
    }
}