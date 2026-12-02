package com.example.ems.dto;

public class MonthlyAttendanceSummary {

    private Long employeeId;
    private int year;
    private int month;
    private long present;
    private long late;
    private long absent;

    public MonthlyAttendanceSummary() {
    }

    public MonthlyAttendanceSummary(
            Long employeeId,
            int year,
            int month,
            long present,
            long late,
            long absent) {

        this.employeeId = employeeId;
        this.year = year;
        this.month = month;
        this.present = present;
        this.late = late;
        this.absent = absent;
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

    public long getLate() {
        return late;
    }

    public void setLate(long late) {
        this.late = late;
    }

    public long getAbsent() {
        return absent;
    }

    public void setAbsent(long absent) {
        this.absent = absent;
    }
}