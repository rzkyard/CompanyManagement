package com.company.dao;

import com.company.config.Database;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;

public class ReportDAO {
    private final Connection connection;
    
    public ReportDAO() throws SQLException {
        this.connection = Database.getConnection();
    }
    
    public Map<String, Integer> getEmployeeCountByDepartment() throws SQLException {
        Map<String, Integer> result = new HashMap<>();
        String sql = "SELECT d.dept_name, COUNT(e.emp_id) as employee_count " +
                     "FROM departments d LEFT JOIN employees e ON d.dept_id = e.dept_id " +
                     "GROUP BY d.dept_name";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                result.put(rs.getString("dept_name"), rs.getInt("employee_count"));
            }
        }
        
        return result;
    }
    
    public Map<String, Double> getAverageSalaryByDepartment() throws SQLException {
        Map<String, Double> result = new HashMap<>();
        String sql = "SELECT d.dept_name, AVG(e.salary) as avg_salary " +
                     "FROM departments d LEFT JOIN employees e ON d.dept_id = e.dept_id " +
                     "GROUP BY d.dept_name";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                result.put(rs.getString("dept_name"), rs.getDouble("avg_salary"));
            }
        }
        
        return result;
    }
    
    public int getTotalEmployees() throws SQLException {
        String sql = "SELECT COUNT(*) FROM employees";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        
        return 0;
    }
    
    public double getTotalSalaryExpense() throws SQLException {
        String sql = "SELECT SUM(salary) FROM employees";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                return rs.getDouble(1);
            }
        }
        
        return 0;
    }
    
    public Map<Integer, Integer> getEmployeeCountByHireYear() throws SQLException {
        Map<Integer, Integer> result = new HashMap<>();
        String sql = "SELECT YEAR(hire_date) as hire_year, COUNT(*) as employee_count " +
                     "FROM employees GROUP BY YEAR(hire_date) ORDER BY hire_year";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                result.put(rs.getInt("hire_year"), rs.getInt("employee_count"));
            }
        }
        
        return result;
    }
}