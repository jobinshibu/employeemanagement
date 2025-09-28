package com.example.employeemanagement.controller;

import com.example.employeemanagement.model.Employee;
import com.example.employeemanagement.service.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {
    @Autowired
    private EmployeeService employeeService;

    @PostMapping
    public Employee createEmployee(@RequestBody Employee employee) {
        return employeeService.createEmployee(employee);
    }

    @PutMapping("/{id}")
    public Employee updateEmployee(@PathVariable Long id, @RequestBody Employee employee) {
        return employeeService.updateEmployee(id, employee);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEmployee(@PathVariable Long id) {
        employeeService.deleteEmployee(id);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{id}/department/{newDepartmentId}")
    public ResponseEntity<Void> updateEmployeeDepartment(@PathVariable Long id, @PathVariable Long newDepartmentId) {
        employeeService.updateEmployeeDepartment(id, newDepartmentId);
        return ResponseEntity.ok().build();
    }

    @GetMapping
    public Page<?> getAllEmployees(@RequestParam(defaultValue = "0") int page,
                                   @RequestParam(defaultValue = "20") int size,
                                   @RequestParam(required = false) Boolean lookup) {
        Pageable pageable = PageRequest.of(page, size);
        if (Boolean.TRUE.equals(lookup)) {
            return employeeService.getEmployeeNamesAndIds(pageable)
                    .map(obj -> Map.of("id", obj[0], "name", obj[1]));
        }
        return employeeService.getAllEmployees(pageable);
    }

    @GetMapping("/{id}")
    public Employee getEmployeeById(@PathVariable Long id) {
        return employeeService.getEmployeeById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found"));
    }

    // Complex: Reporting Chain
    @GetMapping("/{id}/reporting-chain")
    public List<Employee> getReportingChain(@PathVariable Long id) {
        return employeeService.getReportingChain(id);
    }

    // Complex: Analytics
    @GetMapping("/analytics/average-salary")
    public Double getAverageSalary() {
        return employeeService.getAverageSalary();
    }
}