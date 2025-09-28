# Employee Management System API Test Script
Write-Host "Testing Employee Management System APIs..." -ForegroundColor Green

$baseUrl = "http://localhost:8080"

# Test 1: Get all employees with pagination
Write-Host "`n1. Testing GET /api/employees (with pagination)" -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "$baseUrl/api/employees?page=0&size=5" -Method Get
    Write-Host "✓ Success: Retrieved employees with pagination" -ForegroundColor Green
    Write-Host "Total elements: $($response.totalElements), Total pages: $($response.totalPages)" -ForegroundColor Cyan
} catch {
    Write-Host "✗ Failed: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 2: Get employee names and IDs (lookup=true)
Write-Host "`n2. Testing GET /api/employees?lookup=true" -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "$baseUrl/api/employees?lookup=true&page=0&size=5" -Method Get
    Write-Host "✓ Success: Retrieved employee names and IDs" -ForegroundColor Green
    Write-Host "Sample data: $($response.content[0])" -ForegroundColor Cyan
} catch {
    Write-Host "✗ Failed: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 3: Get all departments
Write-Host "`n3. Testing GET /api/departments" -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "$baseUrl/api/departments?page=0&size=5" -Method Get
    Write-Host "✓ Success: Retrieved departments" -ForegroundColor Green
    Write-Host "Total elements: $($response.totalElements)" -ForegroundColor Cyan
} catch {
    Write-Host "✗ Failed: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 4: Get departments with employees (expand=employee)
Write-Host "`n4. Testing GET /api/departments?expand=employee" -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "$baseUrl/api/departments?expand=employee&page=0&size=5" -Method Get
    Write-Host "✓ Success: Retrieved departments with employees" -ForegroundColor Green
    if ($response.content[0].employees) {
        Write-Host "First department has $($response.content[0].employees.Count) employees" -ForegroundColor Cyan
    }
} catch {
    Write-Host "✗ Failed: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 5: Create a new employee
Write-Host "`n5. Testing POST /api/employees (Create Employee)" -ForegroundColor Yellow
try {
    $newEmployee = @{
        name = "Test Employee"
        dateOfBirth = "1990-01-01"
        salary = 75000.0
        address = "123 Test Street"
        role = "Software Engineer"
        joiningDate = "2024-01-01"
        yearlyBonusPercentage = 10.0
    } | ConvertTo-Json
    
    $response = Invoke-RestMethod -Uri "$baseUrl/api/employees" -Method Post -Body $newEmployee -ContentType "application/json"
    Write-Host "✓ Success: Created employee with ID $($response.id)" -ForegroundColor Green
    $testEmployeeId = $response.id
} catch {
    Write-Host "✗ Failed: $($_.Exception.Message)" -ForegroundColor Red
    $testEmployeeId = $null
}

# Test 6: Create a new department
Write-Host "`n6. Testing POST /api/departments (Create Department)" -ForegroundColor Yellow
try {
    $newDepartment = @{
        name = "Test Department"
    } | ConvertTo-Json
    
    $response = Invoke-RestMethod -Uri "$baseUrl/api/departments" -Method Post -Body $newDepartment -ContentType "application/json"
    Write-Host "✓ Success: Created department with ID $($response.id)" -ForegroundColor Green
    $testDepartmentId = $response.id
} catch {
    Write-Host "✗ Failed: $($_.Exception.Message)" -ForegroundColor Red
    $testDepartmentId = $null
}

# Test 7: Update employee department (if both employee and department were created)
if ($testEmployeeId -and $testDepartmentId) {
    Write-Host "`n7. Testing PUT /api/employees/{id}/department/{deptId}" -ForegroundColor Yellow
    try {
        Invoke-RestMethod -Uri "$baseUrl/api/employees/$testEmployeeId/department/$testDepartmentId" -Method Put
        Write-Host "✓ Success: Updated employee department" -ForegroundColor Green
    } catch {
        Write-Host "✗ Failed: $($_.Exception.Message)" -ForegroundColor Red
    }
}

# Test 8: Get employee by ID
if ($testEmployeeId) {
    Write-Host "`n8. Testing GET /api/employees/{id}" -ForegroundColor Yellow
    try {
        $response = Invoke-RestMethod -Uri "$baseUrl/api/employees/$testEmployeeId" -Method Get
        Write-Host "✓ Success: Retrieved employee by ID" -ForegroundColor Green
        Write-Host "Employee name: $($response.name)" -ForegroundColor Cyan
    } catch {
        Write-Host "✗ Failed: $($_.Exception.Message)" -ForegroundColor Red
    }
}

# Test 9: Get department by ID with employees
if ($testDepartmentId) {
    Write-Host "`n9. Testing GET /api/departments/{id}?expand=employee" -ForegroundColor Yellow
    try {
        $response = Invoke-RestMethod -Uri "$baseUrl/api/departments/$testDepartmentId?expand=employee" -Method Get
        Write-Host "✓ Success: Retrieved department by ID with employees" -ForegroundColor Green
        Write-Host "Department name: $($response.name)" -ForegroundColor Cyan
    } catch {
        Write-Host "✗ Failed: $($_.Exception.Message)" -ForegroundColor Red
    }
}

# Test 10: Get reporting chain
if ($testEmployeeId) {
    Write-Host "`n10. Testing GET /api/employees/{id}/reporting-chain" -ForegroundColor Yellow
    try {
        $response = Invoke-RestMethod -Uri "$baseUrl/api/employees/$testEmployeeId/reporting-chain" -Method Get
        Write-Host "✓ Success: Retrieved reporting chain" -ForegroundColor Green
        Write-Host "Reporting chain length: $($response.Count)" -ForegroundColor Cyan
    } catch {
        Write-Host "✗ Failed: $($_.Exception.Message)" -ForegroundColor Red
    }
}

# Test 11: Get average salary analytics
Write-Host "`n11. Testing GET /api/employees/analytics/average-salary" -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "$baseUrl/api/employees/analytics/average-salary" -Method Get
    Write-Host "✓ Success: Retrieved average salary" -ForegroundColor Green
    Write-Host "Average salary: $response" -ForegroundColor Cyan
} catch {
    Write-Host "✗ Failed: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "`nAPI Testing Complete!" -ForegroundColor Green
