package io.reflectoring.Employee.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.reflectoring.Employee.cache.EmployeeCache;
import io.reflectoring.Employee.dao.EmployeeDAO;
import io.reflectoring.Employee.dto.EmployeeDTO;
import io.reflectoring.Employee.kafka.EmployeeKafkaProducer;
import io.reflectoring.Employee.models.Employee;
import io.reflectoring.Employee.util.EmployeeMapper;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.util.*;

@Service("employeeService")
public class EmployeeServiceImpl implements EmployeeService {

    @Autowired
    @Qualifier("employeeDAO")
    private EmployeeDAO employeeDAO;

    @Autowired
    private EmployeeKafkaProducer kafkaProducer;

    @Autowired
    private EmployeeCache employeeCache;

    // Map holds header (lowercase) -> DTO field name
    private Map<String, String> headerMapping;

    public EmployeeServiceImpl() {
        try (InputStream input = new ClassPathResource("excel-headers.json").getInputStream()) {
            ObjectMapper mapper = new ObjectMapper();
            // Load as Map<String,String>
            headerMapping = mapper.readValue(input, Map.class);
            // Normalize keys to lowercase
            Map<String, String> normalizedMap = new HashMap<>();
            for (Map.Entry<String, String> entry : headerMapping.entrySet()) {
                normalizedMap.put(entry.getKey().toLowerCase(), entry.getValue());
            }
            headerMapping = normalizedMap;
        } catch (Exception e) {
            throw new RuntimeException("Failed to load Excel header mapping JSON", e);
        }
    }

    @Override
    @Transactional
    public ResponseEntity<List<Employee>> getAllEmployees() {
        List<Employee> list = employeeDAO.getAllEmployees();
        if (list == null || list.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(list);
    }

    @Override
    @Transactional
    public ResponseEntity<?> getEmployeeById(int id) {
        if (id <= 0) return ResponseEntity.badRequest().body("Invalid ID.");

        // 1. Try from Redis cache
        Employee cachedEmployee = employeeCache.findEmployeeById(id);
        if (cachedEmployee != null) {
            return ResponseEntity.ok(cachedEmployee);
        }

        // 2. Fallback to DB
        Employee employee = employeeDAO.getEmployee(id);
        if (employee == null) return ResponseEntity.status(404).body("Employee not found.");

        return ResponseEntity.ok(employee);
    }

    @Override
    @Transactional
    public ResponseEntity<String> addEmployee(EmployeeDTO dto) {
        String error = dto.validateForCreate();
        if (error != null) return ResponseEntity.badRequest().body(error);

        Employee employee = EmployeeMapper.toEntity(dto);
        employee.setEnable(true);
        employeeDAO.saveOrUpdate(employee);

        kafkaProducer.sendMessage(employee);

        return ResponseEntity.ok("Employee added successfully.");
    }

    @Override
    @Transactional
    public ResponseEntity<String> updateEmployee(int id, EmployeeDTO dto) {
        if (id <= 0) return ResponseEntity.badRequest().body("Invalid ID.");

        Employee existing = employeeDAO.getEmployee(id);
        if (existing == null) return ResponseEntity.status(404).body("Employee not found.");

        String error = dto.validateForUpdate();
        if (error != null) return ResponseEntity.badRequest().body(error);

        Employee updated = EmployeeMapper.toEntity(dto);
        updated.setId(id);
        updated.setCreatedOn(existing.getCreatedOn());

        employeeDAO.saveOrUpdate(updated);

        // Update Redis immediately
        employeeCache.updateEmployeeCache(updated);

        kafkaProducer.sendMessage(updated);

        return ResponseEntity.ok("Employee updated successfully.");
    }

    @Override
    @Transactional
    public ResponseEntity<String> deleteEmployee(int id) {
        if (id <= 0) return ResponseEntity.badRequest().body("Invalid ID.");

        Employee existing = employeeDAO.getEmployee(id);
        if (existing == null) return ResponseEntity.status(404).body("Employee not found.");

        employeeDAO.delete(id);

        // Evict Redis immediately
        employeeCache.evictEmployeeCache(id);

        kafkaProducer.sendMessage(existing);

        return ResponseEntity.ok("Employee deleted successfully.");
    }

    @Override
    @Transactional
    public ResponseEntity<List<Employee>> getEmployeesByClientId(int clientId, int limit, int offset) {
        if (clientId <= 0) return ResponseEntity.badRequest().build();

        List<Employee> employees = employeeDAO.getEmployeesByClientId(clientId, limit, offset);
        if (employees == null || employees.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(employees);
    }

    @Override
    @Transactional
    public ResponseEntity<?> uploadEmployeesFromExcel(InputStream excelInput) {
        List<String> results = new ArrayList<>();

        try (Workbook workbook = new XSSFWorkbook(excelInput)) {
            Sheet sheet = workbook.getSheetAt(0);
            FormulaEvaluator formulaEvaluator = workbook.getCreationHelper().createFormulaEvaluator();

            // Read header row
            Row headerRow = sheet.getRow(0);
            if (headerRow == null) {
                return ResponseEntity.badRequest().body("Excel file is missing header row.");
            }

            // Map column index -> DTO field name
            Map<Integer, String> colIndexToDtoField = new HashMap<>();

            for (Cell cell : headerRow) {
                String headerName = getCellValueAsString(cell, formulaEvaluator);
                if (headerName == null) continue;

                String key = headerName.trim().toLowerCase();

                if (headerMapping.containsKey(key)) {
                    colIndexToDtoField.put(cell.getColumnIndex(), headerMapping.get(key));
                }
            }

            if (colIndexToDtoField.isEmpty()) {
                return ResponseEntity.badRequest().body("No valid headers found in Excel file.");
            }

            // Process data rows
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                EmployeeDTO dto = new EmployeeDTO();

                for (Map.Entry<Integer, String> entry : colIndexToDtoField.entrySet()) {
                    int colIndex = entry.getKey();
                    String dtoField = entry.getValue();

                    Cell cell = row.getCell(colIndex);

                    // Set dto fields dynamically
                    switch (dtoField) {
                        case "empName":
                            dto.setEmpName(getCellValueAsString(cell, formulaEvaluator));
                            break;
                        case "department":
                            dto.setDepartment(getCellValueAsString(cell, formulaEvaluator));
                            break;
                        case "salary":
                            dto.setSalary(getCellValueAsDouble(cell, formulaEvaluator));
                            break;
                        case "creatorId":
                            dto.setCreatorId(getCellValueAsInteger(cell, formulaEvaluator));
                            break;
                        case "clientId":
                            dto.setClientId(getCellValueAsInteger(cell, formulaEvaluator));
                            break;
                        case "enable":
                            dto.setEnable(getCellValueAsBoolean(cell, formulaEvaluator));
                            break;
                        default:
                            // ignore unknown fields
                    }
                }

                String empNameSafe = dto.getEmpName() != null ? dto.getEmpName() : "Unknown";

                String error = dto.validateForCreate();
                if (error != null) {
                    results.add("[ERROR][" + empNameSafe + "]: " + error);
                    continue;
                }

                Employee employee = EmployeeMapper.toEntity(dto);
                employee.setEnable(dto.getEnable() != null ? dto.getEnable() : true);
                employeeDAO.saveOrUpdate(employee);

                kafkaProducer.sendMessage(employee);
                results.add("[SUCCESS][" + empNameSafe + "]");
            }

            return ResponseEntity.ok(results);

        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to parse or save Excel: " + e.getMessage());
        }
    }

    // Helper methods for cell value extraction:
    private String getCellValueAsString(Cell cell, FormulaEvaluator evaluator) {
        if (cell == null) return null;

        CellValue cellValue = evaluator.evaluate(cell);
        if (cellValue == null) return null;

        switch (cellValue.getCellType()) {
            case STRING:
                return cellValue.getStringValue();
            case NUMERIC:
                double d = cellValue.getNumberValue();
                if (d == (long) d) return String.valueOf((long) d);
                else return String.valueOf(d);
            case BOOLEAN:
                return String.valueOf(cellValue.getBooleanValue());
            default:
                return null;
        }
    }

    private Double getCellValueAsDouble(Cell cell, FormulaEvaluator evaluator) {
        String val = getCellValueAsString(cell, evaluator);
        if (val == null) return null;
        try {
            return Double.parseDouble(val);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Integer getCellValueAsInteger(Cell cell, FormulaEvaluator evaluator) {
        Double val = getCellValueAsDouble(cell, evaluator);
        return val != null ? val.intValue() : null;
    }

    private Boolean getCellValueAsBoolean(Cell cell, FormulaEvaluator evaluator) {
        if (cell == null) return null;

        CellValue cellValue = evaluator.evaluate(cell);
        if (cellValue == null) return null;

        switch (cellValue.getCellType()) {
            case BOOLEAN:
                return cellValue.getBooleanValue();
            case STRING:
                String s = cellValue.getStringValue().toLowerCase();
                return s.equals("true") || s.equals("yes") || s.equals("1");
            case NUMERIC:
                return cellValue.getNumberValue() != 0;
            default:
                return null;
        }
    }
}
