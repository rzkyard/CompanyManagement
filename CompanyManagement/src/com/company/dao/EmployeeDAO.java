package com.company.dao;

import com.company.config.Database;
import com.company.model.Department;
import com.company.model.Employee;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.sql.Date;

public class EmployeeDAO {

    public List<Employee> getAllEmployees() {
        List<Employee> employees = new ArrayList<>();
        String sql = "SELECT e.*, d.name as dept_name, d.location, d.budget " +
                     "FROM employees e LEFT JOIN departments d ON e.department_id = d.id";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                Employee emp = new Employee();
                emp.setId(rs.getInt("id"));
                emp.setName(rs.getString("name"));
                emp.setEmail(rs.getString("email"));
                emp.setPhone(rs.getString("phone"));
                emp.setSalary(rs.getDouble("salary"));
                emp.setHireDate(rs.getDate("hire_date"));
                
                if (rs.getInt("department_id") != 0) {
                    Department dept = new Department();
                    dept.setId(rs.getInt("department_id"));
                    dept.setName(rs.getString("dept_name"));
                    dept.setLocation(rs.getString("location"));
                    dept.setBudget(rs.getDouble("budget"));
                    emp.setDepartment(dept);
                }
                employees.add(emp);
            }
        } catch (SQLException e) {
            System.err.println("Error fetching employees: " + e.getMessage());
            e.printStackTrace();
        }
        return employees;
    }

    // New method to check if an employee name already exists (excluding a specific employee ID)
    public boolean isNameExists(String name, int excludeId) {
        String sql = "SELECT COUNT(*) FROM employees WHERE name = ? AND id != ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, name);
            stmt.setInt(2, excludeId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error checking name existence: " + e.getMessage());
        }
        return false;
    }

    // Existing method to check if an email already exists (excluding a specific employee ID)
    public boolean isEmailExists(String email, int excludeId) {
        String sql = "SELECT COUNT(*) FROM employees WHERE email = ? AND id != ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            stmt.setInt(2, excludeId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error checking email existence: " + e.getMessage());
        }
        return false;
    }

    // Existing method to check if a phone number already exists (excluding a specific employee ID)
    public boolean isPhoneExists(String phone, int excludeId) {
        String sql = "SELECT COUNT(*) FROM employees WHERE phone = ? AND id != ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, phone);
            stmt.setInt(2, excludeId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error checking phone existence: " + e.getMessage());
        }
        return false;
    }

    // Existing method to check if the unique combination (name, email, phone) already exists (excluding a specific employee ID)
    public boolean isNameEmailPhoneCombinationExists(String name, String email, String phone, int excludeId) {
        String sql = "SELECT COUNT(*) FROM employees WHERE name = ? AND email = ? AND phone = ? AND id != ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, name);
            stmt.setString(2, email);
            stmt.setString(3, phone);
            stmt.setInt(4, excludeId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error checking name/email/phone combination existence: " + e.getMessage());
        }
        return false;
    }

    public boolean addEmployee(Employee employee) {
        // Cek duplikasi nama
        if (isNameExists(employee.getName(), 0)) { // 0 karena ini mode tambah, tidak ada ID yang dikecualikan
            System.err.println("Error: Employee name already exists.");
            return false;
        }
        // Cek duplikasi email
        if (isEmailExists(employee.getEmail(), 0)) {
            System.err.println("Error: Email already exists.");
            return false;
        }
        // Cek duplikasi phone
        if (isPhoneExists(employee.getPhone(), 0)) {
            System.err.println("Error: Phone number already exists.");
            return false;
        }
        // Cek duplikasi kombinasi (jika unique_name_email_phone diperlukan)
        if (isNameEmailPhoneCombinationExists(employee.getName(), employee.getEmail(), employee.getPhone(), 0)) {
            System.err.println("Error: Employee with the same Name, Email, and Phone already exists.");
            return false;
        }

        String sql = "INSERT INTO employees (name, email, phone, salary, department_id, hire_date) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, employee.getName());
            stmt.setString(2, employee.getEmail());
            stmt.setString(3, employee.getPhone());
            stmt.setDouble(4, employee.getSalary());
            
            if (employee.getDepartment() != null) {
                stmt.setInt(5, employee.getDepartment().getId());
            } else {
                stmt.setNull(5, java.sql.Types.INTEGER);
            }
            
            stmt.setDate(6, employee.getHireDate() != null ? new Date(employee.getHireDate().getTime()) : null);
            
            int rowsInserted = stmt.executeUpdate();
            if (rowsInserted > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        employee.setId(rs.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error adding employee: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateEmployee(Employee employee) {
        // Cek duplikasi nama, kecualikan ID karyawan yang sedang diedit
        if (isNameExists(employee.getName(), employee.getId())) {
            System.err.println("Error: Employee name already exists for another employee.");
            return false;
        }
        // Cek duplikasi email, kecualikan ID karyawan yang sedang diedit
        if (isEmailExists(employee.getEmail(), employee.getId())) {
            System.err.println("Error: Email already exists for another employee.");
            return false;
        }
        // Cek duplikasi phone, kecualikan ID karyawan yang sedang diedit
        if (isPhoneExists(employee.getPhone(), employee.getId())) {
            System.err.println("Error: Phone number already exists for another employee.");
            return false;
        }
        // Cek duplikasi kombinasi (jika unique_name_email_phone diperlukan)
        if (isNameEmailPhoneCombinationExists(employee.getName(), employee.getEmail(), employee.getPhone(), employee.getId())) {
            System.err.println("Error: Employee with the same Name, Email, and Phone already exists for another employee.");
            return false;
        }

        String sql = "UPDATE employees SET name = ?, email = ?, phone = ?, salary = ?, department_id = ?, hire_date = ? WHERE id = ?";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, employee.getName());
            stmt.setString(2, employee.getEmail());
            stmt.setString(3, employee.getPhone());
            stmt.setDouble(4, employee.getSalary());
            
            if (employee.getDepartment() != null) {
                stmt.setInt(5, employee.getDepartment().getId());
            } else {
                stmt.setNull(5, java.sql.Types.INTEGER);
            }
            
            stmt.setDate(6, employee.getHireDate() != null ? new Date(employee.getHireDate().getTime()) : null);
            stmt.setInt(7, employee.getId());
            
            int rowsUpdated = stmt.executeUpdate();
            return rowsUpdated > 0;
        } catch (SQLException e) {
            System.err.println("Error updating employee: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    public boolean deleteEmployee(int id) {
        String sql = "DELETE FROM employees WHERE id = ?";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            int rowsDeleted = stmt.executeUpdate();
            return rowsDeleted > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting employee: " + e.getMessage());
            return false;
        }
    }

    public Employee getEmployeeById(int id) {
        String sql = "SELECT e.*, d.name as dept_name, d.location, d.budget " +
                     "FROM employees e LEFT JOIN departments d ON e.department_id = d.id " +
                     "WHERE e.id = ?";
        Employee employee = null;
        
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    employee = new Employee();
                    employee.setId(rs.getInt("id"));
                    employee.setName(rs.getString("name"));
                    employee.setEmail(rs.getString("email"));
                    employee.setPhone(rs.getString("phone"));
                    employee.setSalary(rs.getDouble("salary"));
                    employee.setHireDate(rs.getDate("hire_date"));
                    
                    if (rs.getInt("department_id") != 0) {
                        Department dept = new Department();
                        dept.setId(rs.getInt("department_id"));
                        dept.setName(rs.getString("dept_name"));
                        dept.setLocation(rs.getString("location"));
                        dept.setBudget(rs.getDouble("budget"));
                        employee.setDepartment(dept);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching employee: " + e.getMessage());
            e.printStackTrace();
        }
        
        return employee;
    }

    public List<Employee> searchEmployees(String keyword, String searchType) {
        List<Employee> employees = new ArrayList<>();
        String sql = "SELECT e.*, d.name as dept_name, d.location, d.budget " +
                     "FROM employees e LEFT JOIN departments d ON e.department_id = d.id WHERE ";
        
        switch (searchType) {
            case "Name":
                sql += "e.name LIKE ?";
                break;
            case "Email":
                sql += "e.email LIKE ?";
                break;
            case "Department":
                sql += "d.name LIKE ?";
                break;
            default:
                return employees;
        }
        
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, "%" + keyword + "%");
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Employee emp = new Employee();
                    emp.setId(rs.getInt("id"));
                    emp.setName(rs.getString("name"));
                    emp.setEmail(rs.getString("email"));
                    emp.setPhone(rs.getString("phone"));
                    emp.setSalary(rs.getDouble("salary"));
                    emp.setHireDate(rs.getDate("hire_date"));
                    
                    if (rs.getInt("department_id") != 0) {
                        Department dept = new Department();
                        dept.setId(rs.getInt("department_id"));
                        dept.setName(rs.getString("dept_name"));
                        dept.setLocation(rs.getString("location"));
                        dept.setBudget(rs.getDouble("budget"));
                        emp.setDepartment(dept);
                    }
                    employees.add(emp);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error searching employees: " + e.getMessage());
            e.printStackTrace();
        }
        return employees;
    }
}