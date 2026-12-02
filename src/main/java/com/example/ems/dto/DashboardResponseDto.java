package com.example.ems.dto;

public class DashboardResponseDto {

    private long totalEmployees;
    private long totalDepartments;

    private long todayPresent;
    private long todayAbsent;
    private long todayLate;
    private long todayHalfDay;

    private long pendingLeaves;
    private long approvedLeaves;
    private long rejectedLeaves;

    private long totalSalaryRecords;
    private long pendingSalaryPayments;
    private long paidSalaryPayments;

    public DashboardResponseDto() {
    }

    public DashboardResponseDto(
            long totalEmployees,
            long totalDepartments,
            long todayPresent,
            long todayAbsent,
            long todayLate,
            long todayHalfDay,
            long pendingLeaves,
            long approvedLeaves,
            long rejectedLeaves,
            long totalSalaryRecords,
            long pendingSalaryPayments,
            long paidSalaryPayments) {

        this.totalEmployees = totalEmployees;
        this.totalDepartments = totalDepartments;
        this.todayPresent = todayPresent;
        this.todayAbsent = todayAbsent;
        this.todayLate = todayLate;
        this.todayHalfDay = todayHalfDay;
        this.pendingLeaves = pendingLeaves;
        this.approvedLeaves = approvedLeaves;
        this.rejectedLeaves = rejectedLeaves;
        this.totalSalaryRecords = totalSalaryRecords;
        this.pendingSalaryPayments = pendingSalaryPayments;
        this.paidSalaryPayments = paidSalaryPayments;
    }

    public long getTotalEmployees() {
        return totalEmployees;
    }

    public void setTotalEmployees(long totalEmployees) {
        this.totalEmployees = totalEmployees;
    }

    public long getTotalDepartments() {
        return totalDepartments;
    }

    public void setTotalDepartments(long totalDepartments) {
        this.totalDepartments = totalDepartments;
    }

    public long getTodayPresent() {
        return todayPresent;
    }

    public void setTodayPresent(long todayPresent) {
        this.todayPresent = todayPresent;
    }

    public long getTodayAbsent() {
        return todayAbsent;
    }

    public void setTodayAbsent(long todayAbsent) {
        this.todayAbsent = todayAbsent;
    }

    public long getTodayLate() {
        return todayLate;
    }

    public void setTodayLate(long todayLate) {
        this.todayLate = todayLate;
    }

    public long getTodayHalfDay() {
        return todayHalfDay;
    }

    public void setTodayHalfDay(long todayHalfDay) {
        this.todayHalfDay = todayHalfDay;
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

    public long getTotalSalaryRecords() {
        return totalSalaryRecords;
    }

    public void setTotalSalaryRecords(long totalSalaryRecords) {
        this.totalSalaryRecords = totalSalaryRecords;
    }

    public long getPendingSalaryPayments() {
        return pendingSalaryPayments;
    }

    public void setPendingSalaryPayments(long pendingSalaryPayments) {
        this.pendingSalaryPayments = pendingSalaryPayments;
    }

    public long getPaidSalaryPayments() {
        return paidSalaryPayments;
    }

    public void setPaidSalaryPayments(long paidSalaryPayments) {
        this.paidSalaryPayments = paidSalaryPayments;
    }
}