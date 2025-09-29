package com.miaratech.erp.productivity;

import java.time.LocalDate;

public class WorkLog {
    private Integer id;
    private Integer taskId;
    private Integer employeeId;
    private Double hours;
    private LocalDate workDate;
    private String taskTitle;
    private String employeeName;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getTaskId() { return taskId; }
    public void setTaskId(Integer taskId) { this.taskId = taskId; }
    public Integer getEmployeeId() { return employeeId; }
    public void setEmployeeId(Integer employeeId) { this.employeeId = employeeId; }
    public Double getHours() { return hours; }
    public void setHours(Double hours) { this.hours = hours; }
    public LocalDate getWorkDate() { return workDate; }
    public void setWorkDate(LocalDate workDate) { this.workDate = workDate; }
    public String getTaskTitle() { return taskTitle; }
    public void setTaskTitle(String taskTitle) { this.taskTitle = taskTitle; }
    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }
}
