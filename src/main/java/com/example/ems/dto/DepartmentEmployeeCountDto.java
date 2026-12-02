package com.example.ems.dto;

public class DepartmentEmployeeCountDto {

    private Long departmentId;
    private String departmentName;
    private long employeeCount;

    public DepartmentEmployeeCountDto() {
    }

    public DepartmentEmployeeCountDto(
            Long departmentId,
            String departmentName,
            long employeeCount) {

        this.departmentId = departmentId;
        this.departmentName = departmentName;
        this.employeeCount = employeeCount;
    }

    public Long getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(Long departmentId) {
        this.departmentId = departmentId;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    public long getEmployeeCount() {
        return employeeCount;
    }

    public void setEmployeeCount(long employeeCount) {
        this.employeeCount = employeeCount;
    }
}