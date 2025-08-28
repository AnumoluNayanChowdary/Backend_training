package io.reflectoring.Employee.controller;

import io.reflectoring.Employee.dto.EmployeeDTO;
import io.reflectoring.Employee.service.EmployeeService;
import io.reflectoring.Employee.models.Employee;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.List;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    @Autowired
    @Qualifier("employeeService")
    private EmployeeService employeeService;

    @PostMapping("/all")
    public ResponseEntity<List<Employee>> getAllEmployees() {
        return employeeService.getAllEmployees();
    }

    @PostMapping("/get")
    public ResponseEntity<?> getEmployeeById(@RequestParam int id) {
        return employeeService.getEmployeeById(id);
    }

    @PostMapping("/add")
    public ResponseEntity<String> addEmployee(@RequestBody EmployeeDTO dto) {
        return employeeService.addEmployee(dto);
    }

    @PostMapping("/update")
    public ResponseEntity<String> updateEmployee(@RequestParam int id, @RequestBody EmployeeDTO dto) {
        return employeeService.updateEmployee(id, dto);
    }

    @PostMapping("/delete")
    public ResponseEntity<String> deleteEmployee(@RequestParam int id) {
        return employeeService.deleteEmployee(id);
    }

    @GetMapping("/client")
    public ResponseEntity<List<Employee>> getEmployeesByClientId(
            @RequestParam int clientId,
            @RequestParam(defaultValue = "0") int offset,
            @RequestParam(defaultValue = "10") int limit) {
        return employeeService.getEmployeesByClientId(clientId, limit, offset);
    }
    @PostMapping("/upload-excel")
    public ResponseEntity<?> uploadExcel(@RequestParam("file") MultipartFile file) {
        try (InputStream inputStream = file.getInputStream()) {
            return employeeService.uploadEmployeesFromExcel(inputStream);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Upload failed: " + e.getMessage());
        }
    }


}
