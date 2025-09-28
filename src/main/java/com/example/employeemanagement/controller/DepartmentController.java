package com.example.employeemanagement.controller;

import com.example.employeemanagement.model.Department;
import com.example.employeemanagement.service.DepartmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/departments")
public class DepartmentController {
    @Autowired
    private DepartmentService departmentService;

    @PostMapping
    public Department createDepartment(@RequestBody Department department) {
        return departmentService.createDepartment(department);
    }

    @PutMapping("/{id}")
    public Department updateDepartment(@PathVariable Long id, @RequestBody Department department) {
        return departmentService.updateDepartment(id, department);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDepartment(@PathVariable Long id) {
        departmentService.deleteDepartment(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public Page<Department> getAllDepartments(@RequestParam(defaultValue = "0") int page,
                                              @RequestParam(defaultValue = "20") int size,
                                              @RequestParam(required = false) String expand) {
        Pageable pageable = PageRequest.of(page, size);
        boolean expandEmployees = "employee".equals(expand);
        return departmentService.getAllDepartments(pageable, expandEmployees);
    }

    @GetMapping("/{id}")
    public Department getDepartmentById(@PathVariable Long id, @RequestParam(required = false) String expand) {
        boolean expandEmployees = "employee".equals(expand);
        return departmentService.getDepartmentById(id, expandEmployees)
                .orElseThrow(() -> new RuntimeException("Department not found"));
    }
}