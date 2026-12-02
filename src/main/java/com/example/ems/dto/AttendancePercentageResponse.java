package com.example.ems.dto;

public class AttendancePercentageResponse {

    private Long employeeId;
    private int year;
    private int month;
    private long present;
    private long total;
    private double attendancePercentage;

    public AttendancePercentageResponse() {
    }

    public AttendancePercentageResponse(
            Long employeeId,
            int year,
            int month,
            long present,
            long total,
            double attendancePercentage) {

        this.employeeId = employeeId;
        this.year = year;
        this.month = month;
        this.present = present;
        this.total = total;
        this.attendancePercentage = attendancePercentage;
    }

    public Long getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public int getMonth() {
        return month;
    }

    public void setMonth(int month) {
        this.month = month;
    }

    public long getPresent() {
        return present;
    }

    public void setPresent(long present) {
        this.present = present;
    }

    public long getTotal() {
        return total;
    }

    public void setTotal(long total) {
        this.total = total;
    }

    public double getAttendancePercentage() {
        return attendancePercentage;
    }

    public void setAttendancePercentage(double attendancePercentage) {
        this.attendancePercentage = attendancePercentage;
    }
}