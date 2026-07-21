package com.company.dao;

import com.company.config.Database;
import com.company.model.Department;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DepartmentDAO {
    public List<Department> getAllDepartments() {
    List<Department> departments = new ArrayList<>();
    String sql = "SELECT * FROM departments";
    
    try (Connection conn = Database.getConnection();  // Auto-close
         PreparedStatement stmt = conn.prepareStatement(sql);
         ResultSet rs = stmt.executeQuery()) {
        
        while (rs.next()) {
            Department dept = new Department();
            dept.setId(rs.getInt("id"));
            dept.setName(rs.getString("name"));
            dept.setLocation(rs.getString("location"));
            dept.setBudget(rs.getDouble("budget"));
            departments.add(dept);
        }
    } catch (SQLException e) {
        System.err.println("Error fetching departments: " + e.getMessage());
        e.printStackTrace();
    }
    
    return departments;
}
    
    public boolean addDepartment(Department department) {
    System.out.println("[DEBUG] Starting addDepartment with: " + department.getName());
    
    String sql = "INSERT INTO departments (name, location, budget) VALUES (?, ?, ?)";
    
    try (Connection conn = Database.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        
        System.out.println("[DEBUG] Connection obtained");
        
        // Log parameter values
        System.out.println("[DEBUG] Params - Name: " + department.getName() + 
                         ", Location: " + department.getLocation() + 
                         ", Budget: " + department.getBudget());
        
        stmt.setString(1, department.getName());
        stmt.setString(2, department.getLocation());
        stmt.setDouble(3, department.getBudget());
        
        System.out.println("[DEBUG] Executing update...");
        int rowsInserted = stmt.executeUpdate();
        System.out.println("[DEBUG] Rows affected: " + rowsInserted);
        
        return rowsInserted > 0;
    } catch (SQLException e) {
        System.err.println("[ERROR] SQL State: " + e.getSQLState());
        System.err.println("[ERROR] Error Code: " + e.getErrorCode());
        System.err.println("[ERROR] Full error:");
        e.printStackTrace();
        return false;
    }
}
    
    
    
    public boolean updateDepartment(Department department) {
        String sql = "UPDATE departments SET name = ?, location = ?, budget = ? WHERE id = ?";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, department.getName());
            stmt.setString(2, department.getLocation());
            stmt.setDouble(3, department.getBudget());
            stmt.setInt(4, department.getId());
            
            int rowsUpdated = stmt.executeUpdate();
            return rowsUpdated > 0;
        } catch (SQLException e) {
            System.err.println("Error updating department: " + e.getMessage());
            return false;
        }
    }
    
    public List<Department> searchDepartments(String keyword) {
    List<Department> departments = new ArrayList<>();
    String sql = "SELECT * FROM departments WHERE name LIKE ? OR location LIKE ?";
    
    try (Connection conn = Database.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        
        String searchPattern = "%" + keyword + "%";
        stmt.setString(1, searchPattern);
        stmt.setString(2, searchPattern);
        
        try (ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Department dept = new Department();
                dept.setId(rs.getInt("id"));
                dept.setName(rs.getString("name"));
                dept.setLocation(rs.getString("location"));
                dept.setBudget(rs.getDouble("budget"));
                departments.add(dept);
            }
        }
    } catch (SQLException e) {
        System.err.println("Error searching departments: " + e.getMessage());
    }
    
    return departments;
}
    
    public boolean deleteDepartment(int id) {
        String sql = "DELETE FROM departments WHERE id = ?";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            int rowsDeleted = stmt.executeUpdate();
            return rowsDeleted > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting department: " + e.getMessage());
            return false;
        }
    }
    
    public Department getDepartmentById(int id) {
        String sql = "SELECT * FROM departments WHERE id = ?";
        Department department = null;
        
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    department = new Department();
                    department.setId(rs.getInt("id"));
                    department.setName(rs.getString("name"));
                    department.setLocation(rs.getString("location"));
                    department.setBudget(rs.getDouble("budget"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching department: " + e.getMessage());
        }
        
        return department;
    }
}