-- Create departments table first (without foreign key to employees)
CREATE TABLE IF NOT EXISTS departments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    creation_date TIMESTAMP,
    head_id BIGINT
);

-- Create employees table
CREATE TABLE IF NOT EXISTS employees (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    date_of_birth DATE,
    salary DOUBLE,
    department_id BIGINT,
    address VARCHAR(255),
    role VARCHAR(255),
    joining_date DATE,
    yearly_bonus_percentage DOUBLE,
    reporting_manager_id BIGINT,
    FOREIGN KEY (department_id) REFERENCES departments(id),
    FOREIGN KEY (reporting_manager_id) REFERENCES employees(id)
);

-- Add foreign key constraint for department head after both tables exist
ALTER TABLE departments ADD CONSTRAINT fk_department_head 
    FOREIGN KEY (head_id) REFERENCES employees(id);