package io.reflectoring.Employee.util;

import io.reflectoring.Employee.dto.EmployeeDTO;
import io.reflectoring.Employee.models.Employee;

public class EmployeeMapper {

    public static Employee toEntity(EmployeeDTO dto) {
        Employee emp = new Employee();
        emp.setEmpName(dto.getEmpName());
        emp.setDepartment(dto.getDepartment());
        emp.setSalary(dto.getSalary());
        emp.setCreatorId(dto.getCreatorId());
        emp.setClientId(dto.getClientId());
        emp.setEnable(dto.getEnable() != null && dto.getEnable());
        return emp;
    }

    public static EmployeeDTO toDTO(Employee emp) {
        EmployeeDTO dto = new EmployeeDTO();
        dto.setEmpName(emp.getEmpName());
        dto.setDepartment(emp.getDepartment());
        dto.setSalary(emp.getSalary());
        dto.setCreatorId(emp.getCreatorId());
        dto.setClientId(emp.getClientId());
        dto.setEnable(emp.isEnable());
        return dto;
    }
}
