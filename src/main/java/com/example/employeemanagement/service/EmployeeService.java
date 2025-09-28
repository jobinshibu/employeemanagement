package com.example.employeemanagement.service;

import com.example.employeemanagement.model.Employee;
import com.example.employeemanagement.model.Department;
import com.example.employeemanagement.repository.EmployeeRepository;
import com.example.employeemanagement.repository.DepartmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class EmployeeService {
    @Autowired
    private EmployeeRepository employeeRepository;
    
    @Autowired
    private DepartmentRepository departmentRepository;

    public Employee createEmployee(Employee employee) {
        // Handle departmentId if provided
        if (employee.getDepartmentId() != null) {
            Department department = departmentRepository.findById(employee.getDepartmentId())
                    .orElseThrow(() -> new RuntimeException("Department not found"));
            employee.setDepartment(department);
        }
        
        // Handle reportingManagerId if provided
        if (employee.getReportingManagerId() != null) {
            Employee reportingManager = employeeRepository.findById(employee.getReportingManagerId())
                    .orElseThrow(() -> new RuntimeException("Reporting manager not found"));
            employee.setReportingManager(reportingManager);
        }
        
        return employeeRepository.save(employee);
    }

    public Employee updateEmployee(Long id, Employee employeeDetails) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found"));
        employee.setName(employeeDetails.getName());
        employee.setDateOfBirth(employeeDetails.getDateOfBirth());
        employee.setSalary(employeeDetails.getSalary());
        employee.setAddress(employeeDetails.getAddress());
        employee.setRole(employeeDetails.getRole());
        employee.setJoiningDate(employeeDetails.getJoiningDate());
        employee.setYearlyBonusPercentage(employeeDetails.getYearlyBonusPercentage());
        
        // Handle departmentId if provided
        if (employeeDetails.getDepartmentId() != null) {
            Department department = departmentRepository.findById(employeeDetails.getDepartmentId())
                    .orElseThrow(() -> new RuntimeException("Department not found"));
            employee.setDepartment(department);
        } else if (employeeDetails.getDepartment() != null) {
            employee.setDepartment(employeeDetails.getDepartment());
        }
        
        // Handle reportingManagerId if provided
        if (employeeDetails.getReportingManagerId() != null) {
            Employee reportingManager = employeeRepository.findById(employeeDetails.getReportingManagerId())
                    .orElseThrow(() -> new RuntimeException("Reporting manager not found"));
            employee.setReportingManager(reportingManager);
        } else if (employeeDetails.getReportingManager() != null) {
            employee.setReportingManager(employeeDetails.getReportingManager());
        }
        
        return employeeRepository.save(employee);
    }

    public void updateEmployeeDepartment(Long employeeId, Long newDepartmentId) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));
        Department newDepartment = departmentRepository.findById(newDepartmentId)
                .orElseThrow(() -> new RuntimeException("Department not found"));
        employee.setDepartment(newDepartment);
        employeeRepository.save(employee);
    }

    public void deleteEmployee(Long id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found"));
        
        // Check if employee is a department head
        List<Department> departments = departmentRepository.findAll();
        for (Department dept : departments) {
            if (dept.getHead() != null && dept.getHead().getId().equals(id)) {
                throw new RuntimeException("Cannot delete employee who is a department head. Please assign a new department head first.");
            }
        }
        
        // Check if employee has subordinates
        List<Employee> subordinates = employeeRepository.findAll().stream()
                .filter(emp -> emp.getReportingManager() != null && emp.getReportingManager().getId().equals(id))
                .toList();
        
        if (!subordinates.isEmpty()) {
            throw new RuntimeException("Cannot delete employee who has subordinates. Please reassign subordinates first.");
        }
        
        employeeRepository.delete(employee);
    }

    public Page<Employee> getAllEmployees(Pageable pageable) {
        return employeeRepository.findAll(pageable);
    }

    public Page<Object[]> getEmployeeNamesAndIds(Pageable pageable) {
        return employeeRepository.findNamesAndIds(pageable);
    }

    public Optional<Employee> getEmployeeById(Long id) {
        return employeeRepository.findById(id);
    }

    // Complex Logic: Reporting Chain
    public List<Employee> getReportingChain(Long employeeId) {
        List<Employee> chain = new java.util.ArrayList<>();
        Optional<Employee> current = employeeRepository.findById(employeeId);
        while (current.isPresent() && current.get().getReportingManager() != null) {
            chain.add(current.get().getReportingManager());
            current = employeeRepository.findById(current.get().getReportingManager().getId());
        }
        return chain;
    }

    // Complex Logic: Analytics - Average Salary
    public Double getAverageSalary() {
        return employeeRepository.findAll().stream()
                .mapToDouble(Employee::getSalary)
                .average()
                .orElse(0.0);
    }
}