package com.example.ems.dto;

import java.math.BigDecimal;

public class MonthlyPayrollAnalyticsDto {

    private int month;
    private String monthName;
    private BigDecimal totalPayroll;

    public MonthlyPayrollAnalyticsDto() {
    }

    public MonthlyPayrollAnalyticsDto(
            int month,
            String monthName,
            BigDecimal totalPayroll) {

        this.month = month;
        this.monthName = monthName;
        this.totalPayroll = totalPayroll;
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

    public BigDecimal getTotalPayroll() {
        return totalPayroll;
    }

    public void setTotalPayroll(BigDecimal totalPayroll) {
        this.totalPayroll = totalPayroll;
    }
}