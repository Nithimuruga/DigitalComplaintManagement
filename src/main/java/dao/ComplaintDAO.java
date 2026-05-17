package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import model.Complaint;
import utils.CommonUtil;
import utils.DBConnection;
public class ComplaintDAO {
    public int createComplaint(Complaint complaint) {
        String complaintNumber = CommonUtil.generateComplaintId();
        String query = "INSERT INTO complaints (complaint_number, user_id, category, title, description, priority, status) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            
            pst.setString(1, complaintNumber);
            pst.setInt(2, complaint.getUserId());
            pst.setString(3, complaint.getCategory());
            pst.setString(4, complaint.getTitle());
            pst.setString(5, complaint.getDescription());
            pst.setString(6, complaint.getPriority());
            pst.setString(7, "SUBMITTED");
            
            int affectedRows = pst.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pst.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        return generatedKeys.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error creating complaint: " + e.getMessage());
        }
        return -1;
    }

    public Complaint getComplaintById(int complaintId) {
        String query = "SELECT c.*, u.username, d.department_name, s.username as staff_name " +
                "FROM complaints c " +
                "LEFT JOIN users u ON c.user_id = u.user_id " +
                "LEFT JOIN departments d ON c.assigned_to_department = d.department_id " +
                "LEFT JOIN users s ON c.assigned_to_staff = s.user_id " +
                "WHERE c.complaint_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {
            
            pst.setInt(1, complaintId);
            ResultSet rs = pst.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToComplaint(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving complaint: " + e.getMessage());
        }
        return null;
    }

    public List<Complaint> getComplaintsByUserId(int userId) {
        String query = "SELECT c.*, u.username, d.department_name, s.username as staff_name " +
                "FROM complaints c " +
                "LEFT JOIN users u ON c.user_id = u.user_id " +
                "LEFT JOIN departments d ON c.assigned_to_department = d.department_id " +
                "LEFT JOIN users s ON c.assigned_to_staff = s.user_id " +
                "WHERE c.user_id = ? AND c.is_fake = FALSE " +
                "ORDER BY c.submitted_date DESC";
        
        List<Complaint> complaints = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {
            
            pst.setInt(1, userId);
            ResultSet rs = pst.executeQuery();
            
            while (rs.next()) {
                complaints.add(mapResultSetToComplaint(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving complaints: " + e.getMessage());
        }
        return complaints;
    }

    public List<Complaint> getAllComplaints() {
        String query = "SELECT c.*, u.username, d.department_name, s.username as staff_name " +
                "FROM complaints c " +
                "LEFT JOIN users u ON c.user_id = u.user_id " +
                "LEFT JOIN departments d ON c.assigned_to_department = d.department_id " +
                "LEFT JOIN users s ON c.assigned_to_staff = s.user_id " +
                "WHERE c.is_fake = FALSE " +
                "ORDER BY c.submitted_date DESC";
        
        List<Complaint> complaints = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            
            ResultSet rs = stmt.executeQuery(query);
            while (rs.next()) {
                complaints.add(mapResultSetToComplaint(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving all complaints: " + e.getMessage());
        }
        return complaints;
    }

    public List<Complaint> getComplaintsByStatus(String status) {
        String query = "SELECT c.*, u.username, d.department_name, s.username as staff_name " +
                "FROM complaints c " +
                "LEFT JOIN users u ON c.user_id = u.user_id " +
                "LEFT JOIN departments d ON c.assigned_to_department = d.department_id " +
                "LEFT JOIN users s ON c.assigned_to_staff = s.user_id " +
                "WHERE c.status = ? AND c.is_fake = FALSE " +
                "ORDER BY c.submitted_date DESC";
        
        List<Complaint> complaints = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {
            
            pst.setString(1, status);
            ResultSet rs = pst.executeQuery();
            
            while (rs.next()) {
                complaints.add(mapResultSetToComplaint(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving complaints by status: " + e.getMessage());
        }
        return complaints;
    }

    public List<Complaint> getComplaintsByCategory(String category) {
        String query = "SELECT c.*, u.username, d.department_name, s.username as staff_name " +
                "FROM complaints c " +
                "LEFT JOIN users u ON c.user_id = u.user_id " +
                "LEFT JOIN departments d ON c.assigned_to_department = d.department_id " +
                "LEFT JOIN users s ON c.assigned_to_staff = s.user_id " +
                "WHERE c.category = ? AND c.is_fake = FALSE " +
                "ORDER BY c.submitted_date DESC";
        
        List<Complaint> complaints = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {
            
            pst.setString(1, category);
            ResultSet rs = pst.executeQuery();
            
            while (rs.next()) {
                complaints.add(mapResultSetToComplaint(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving complaints by category: " + e.getMessage());
        }
        return complaints;
    }

    public boolean updateComplaintStatus(int complaintId, String newStatus, int changedBy) {
        String query = "UPDATE complaints SET status = ?, last_updated = NOW() WHERE complaint_id = ?";
        String historyQuery = "INSERT INTO complaint_status_history (complaint_id, new_status, changed_by) VALUES (?, ?, ?)";
        
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            
            try (PreparedStatement pst1 = conn.prepareStatement(query)) {
                pst1.setString(1, newStatus);
                pst1.setInt(2, complaintId);
                pst1.executeUpdate();
                
                try (PreparedStatement pst2 = conn.prepareStatement(historyQuery)) {
                    pst2.setInt(1, complaintId);
                    pst2.setString(2, newStatus);
                    pst2.setInt(3, changedBy);
                    pst2.executeUpdate();
                }
                
                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            System.err.println("Error updating complaint status: " + e.getMessage());
            return false;
        }
    }

    public boolean assignComplaint(int complaintId, int departmentId, int staffId) {
        String query = "UPDATE complaints SET assigned_to_department = ?, assigned_to_staff = ?, " +
                "status = 'ASSIGNED', last_updated = NOW() WHERE complaint_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {
            
            pst.setInt(1, departmentId);
            pst.setInt(2, staffId);
            pst.setInt(3, complaintId);
            
            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error assigning complaint: " + e.getMessage());
            return false;
        }
    }

    public boolean markAsFake(int complaintId) {
        String query = "UPDATE complaints SET is_fake = TRUE, status = 'REJECTED' WHERE complaint_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {
            
            pst.setInt(1, complaintId);
            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error marking complaint as fake: " + e.getMessage());
            return false;
        }
    }

    public List<Complaint> getComplaintsByDepartment(int departmentId) {
        String query = "SELECT c.*, u.username, d.department_name, s.username as staff_name " +
                "FROM complaints c " +
                "LEFT JOIN users u ON c.user_id = u.user_id " +
                "LEFT JOIN departments d ON c.assigned_to_department = d.department_id " +
                "LEFT JOIN users s ON c.assigned_to_staff = s.user_id " +
                "WHERE c.assigned_to_department = ? AND c.is_fake = FALSE " +
                "ORDER BY c.submitted_date DESC";
        
        List<Complaint> complaints = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {
            
            pst.setInt(1, departmentId);
            ResultSet rs = pst.executeQuery();
            
            while (rs.next()) {
                complaints.add(mapResultSetToComplaint(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving complaints by department: " + e.getMessage());
        }
        return complaints;
    }

    public List<Complaint> getComplaintsByStaff(int staffId) {
        String query = "SELECT c.*, u.username, d.department_name, s.username as staff_name " +
                "FROM complaints c " +
                "LEFT JOIN users u ON c.user_id = u.user_id " +
                "LEFT JOIN departments d ON c.assigned_to_department = d.department_id " +
                "LEFT JOIN users s ON c.assigned_to_staff = s.user_id " +
                "WHERE c.assigned_to_staff = ? AND c.is_fake = FALSE " +
                "ORDER BY c.submitted_date DESC";
        
        List<Complaint> complaints = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {
            
            pst.setInt(1, staffId);
            ResultSet rs = pst.executeQuery();
            
            while (rs.next()) {
                complaints.add(mapResultSetToComplaint(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving complaints by staff: " + e.getMessage());
        }
        return complaints;
    }

    public Map<String, Integer> getComplaintStatistics() {
        Map<String, Integer> stats = new HashMap<>();
        String query = "SELECT " +
                "COUNT(*) as total, " +
                "SUM(CASE WHEN status = 'RESOLVED' THEN 1 ELSE 0 END) as resolved, " +
                "SUM(CASE WHEN status = 'PENDING' THEN 1 ELSE 0 END) as pending, " +
                "SUM(CASE WHEN priority = 'HIGH' THEN 1 ELSE 0 END) as high_priority " +
                "FROM complaints WHERE is_fake = FALSE";
        
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            
            ResultSet rs = stmt.executeQuery(query);
            if (rs.next()) {
                stats.put("total", rs.getInt("total"));
                stats.put("resolved", rs.getInt("resolved"));
                stats.put("pending", rs.getInt("pending"));
                stats.put("high_priority", rs.getInt("high_priority"));
            }
        } catch (SQLException e) {
            System.err.println("Error getting statistics: " + e.getMessage());
        }
        return stats;
    }

    private Complaint mapResultSetToComplaint(ResultSet rs) throws SQLException {
        Complaint complaint = new Complaint();
        complaint.setComplaintId(rs.getInt("complaint_id"));
        complaint.setComplaintNumber(rs.getString("complaint_number"));
        complaint.setUserId(rs.getInt("user_id"));
        complaint.setCategory(rs.getString("category"));
        complaint.setTitle(rs.getString("title"));
        complaint.setDescription(rs.getString("description"));
        complaint.setPriority(rs.getString("priority"));
        complaint.setStatus(rs.getString("status"));
        complaint.setAssignedToDepartment(rs.getInt("assigned_to_department"));
        complaint.setAssignedToStaff(rs.getInt("assigned_to_staff"));
        complaint.setAttachmentPath(rs.getString("attachment_path"));
        complaint.setFake(rs.getBoolean("is_fake"));
        complaint.setUserName(rs.getString("username"));
        complaint.setDepartmentName(rs.getString("department_name"));
        complaint.setStaffName(rs.getString("staff_name"));
        
        Timestamp submittedDate = rs.getTimestamp("submitted_date");
        if (submittedDate != null) {
            complaint.setSubmittedDate(submittedDate.toLocalDateTime());
        }
        
        Timestamp lastUpdated = rs.getTimestamp("last_updated");
        if (lastUpdated != null) {
            complaint.setLastUpdated(lastUpdated.toLocalDateTime());
        }
        
        Timestamp resolvedDate = rs.getTimestamp("resolved_date");
        if (resolvedDate != null) {
            complaint.setResolvedDate(resolvedDate.toLocalDateTime());
        }
        
        return complaint;
    }
}
