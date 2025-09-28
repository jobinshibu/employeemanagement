package com.example.employeemanagement.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;

@Entity
@Table(name = "employees")
@Data
public class Employee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private LocalDate dateOfBirth;

    private Double salary;

    @ManyToOne
    @JoinColumn(name = "department_id")
    @JsonBackReference("employee-department") // To handle serialization loop
    private Department department;

    // Transient field for JSON input/output
    @Transient
    private Long departmentId;

    private String address;

    private String role;

    private LocalDate joiningDate;

    private Double yearlyBonusPercentage;

    @ManyToOne
    @JoinColumn(name = "reporting_manager_id")
    @JsonBackReference("employee-manager") // To handle serialization loop
    private Employee reportingManager;

    // Transient field for JSON input/output
    @Transient
    private Long reportingManagerId;

    @OneToMany(mappedBy = "reportingManager")
    @JsonManagedReference("employee-manager") // To handle serialization loop
    private List<Employee> subordinates;

    // Method to populate transient fields after loading from database
    @PostLoad
    public void populateTransientFields() {
        if (department != null) {
            this.departmentId = department.getId();
        }
        if (reportingManager != null) {
            this.reportingManagerId = reportingManager.getId();
        }
    }
}