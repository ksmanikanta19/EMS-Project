package com.example.ems.dto;

public class MonthlyAttendanceAnalyticsDto {

    private int month;
    private String monthName;

    private long present;
    private long absent;
    private long late;
    private long halfDay;

    public MonthlyAttendanceAnalyticsDto() {
    }

    public MonthlyAttendanceAnalyticsDto(
            int month,
            String monthName,
            long present,
            long absent,
            long late,
            long halfDay) {

        this.month = month;
        this.monthName = monthName;
        this.present = present;
        this.absent = absent;
        this.late = late;
        this.halfDay = halfDay;
    }

    public int getMonth() {
        return month;
    }

    public void setMonth(int month) {
        this.month = month;
    }

    public String getMonthName() {
        return monthName;
    }

    public void setMonthName(String monthName) {
        this.monthName = monthName;
    }

    public long getPresent() {
        return present;
    }

    public void setPresent(long present) {
        this.present = present;
    }

    public long getAbsent() {
        return absent;
    }

    public void setAbsent(long absent) {
        this.absent = absent;
    }

    public long getLate() {
        return late;
    }

    public void setLate(long late) {
        this.late = late;
    }

    public long getHalfDay() {
        return halfDay;
    }

    public void setHalfDay(long halfDay) {
        this.halfDay = halfDay;
    }
}