package io.reflectoring.Employee.service;

import io.reflectoring.Employee.dto.EmployeeDTO;
import io.reflectoring.Employee.models.Employee;
import org.springframework.http.ResponseEntity;

import java.io.InputStream;
import java.util.List;

public interface EmployeeService {

    ResponseEntity<List<Employee>> getAllEmployees();

    ResponseEntity<?> getEmployeeById(int id);

    ResponseEntity<String> addEmployee(EmployeeDTO employee);

    ResponseEntity<String> updateEmployee(int id, EmployeeDTO employee);

    ResponseEntity<String> deleteEmployee(int id);

    ResponseEntity<List<Employee>> getEmployeesByClientId(int clientId, int limit, int offset);

    ResponseEntity<?> uploadEmployeesFromExcel(InputStream excelInput);

}
