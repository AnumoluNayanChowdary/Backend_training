package io.reflectoring.Employee.dao;

import io.reflectoring.Employee.models.Employee;
import java.util.List;

public interface EmployeeDAO {
    List<Employee> getAllEmployees();
    Employee getEmployee(int id);
    void saveOrUpdate(Employee employee);
    void delete(int id);
    List<Employee> getEmployeesByClientId(int clientId, int limit, int offset);

}

