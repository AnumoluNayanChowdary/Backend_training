package io.reflectoring.Employee.dto;

public class EmployeeDTO {

    private String empName;
    private String department;
    private Double salary;
    private Integer creatorId;
    private Integer clientId;
    private Boolean enable;

    // Getters and Setters

    public String getEmpName() {
        return empName;
    }

    public void setEmpName(String empName) {
        this.empName = empName;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public Double getSalary() {
        return salary;
    }

    public void setSalary(Double salary) {
        this.salary = salary;
    }

    public Integer getCreatorId() {
        return creatorId;
    }

    public void setCreatorId(Integer creatorId) {
        this.creatorId = creatorId;
    }

    public Integer getClientId() {
        return clientId;
    }

    public void setClientId(Integer clientId) {
        this.clientId = clientId;
    }

    public Boolean getEnable() {
        return enable;
    }

    public void setEnable(Boolean enable) {
        this.enable = enable;
    }

    // Manual validation
    public String validateForCreate() {
        if (empName == null || empName.trim().isEmpty()) return "Employee name is required.";
        if (department == null || department.trim().isEmpty()) return "Department is required.";
        if (salary == null || salary <= 0) return "Salary must be greater than 0.";
        if (creatorId == null || creatorId <= 0) return "Creator ID must be a positive number.";
        if (clientId == null || clientId <= 0) return "Client ID must be a positive number.";
        return null;
    }

    public String validateForUpdate() {
        return validateForCreate(); // same rules
    }
}
