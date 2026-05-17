package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import model.Department;
import utils.DBConnection;
public class DepartmentDAO {

    public List<Department> getAllDepartments() {
        String query = "SELECT * FROM departments WHERE is_active = TRUE ORDER BY department_name";
        List<Department> departments = new ArrayList<>();
        
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            
            ResultSet rs = stmt.executeQuery(query);
            while (rs.next()) {
                departments.add(mapResultSetToDepartment(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving departments: " + e.getMessage());
        }
        return departments;
    }

    public Department getDepartmentById(int departmentId) {
        String query = "SELECT * FROM departments WHERE department_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {
            
            pst.setInt(1, departmentId);
            ResultSet rs = pst.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToDepartment(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving department: " + e.getMessage());
        }
        return null;
    }

    public boolean createDepartment(Department department) {
        String query = "INSERT INTO departments (department_name, description, contact_email, contact_phone) " +
                "VALUES (?, ?, ?, ?)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {
            
            pst.setString(1, department.getDepartmentName());
            pst.setString(2, department.getDescription());
            pst.setString(3, department.getContactEmail());
            pst.setString(4, department.getContactPhone());
            
            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error creating department: " + e.getMessage());
            return false;
        }
    }

    private Department mapResultSetToDepartment(ResultSet rs) throws SQLException {
        Department department = new Department();
        department.setDepartmentId(rs.getInt("department_id"));
        department.setDepartmentName(rs.getString("department_name"));
        department.setDescription(rs.getString("description"));
        department.setContactEmail(rs.getString("contact_email"));
        department.setContactPhone(rs.getString("contact_phone"));
        department.setActive(rs.getBoolean("is_active"));
        
        Timestamp createdDate = rs.getTimestamp("created_date");
        if (createdDate != null) {
            department.setCreatedDate(createdDate.toLocalDateTime());
        }
        
        return department;
    }
}
