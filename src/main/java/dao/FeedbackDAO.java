package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import model.Feedback;
import utils.DBConnection;
public class FeedbackDAO {

    public boolean submitFeedback(Feedback feedback) {
        String query = "INSERT INTO feedback (complaint_id, user_id, rating, comments) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {
            
            pst.setInt(1, feedback.getComplaintId());
            pst.setInt(2, feedback.getUserId());
            pst.setInt(3, feedback.getRating());
            pst.setString(4, feedback.getComments());
            
            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error submitting feedback: " + e.getMessage());
            return false;
        }
    }

    public Feedback getFeedbackByComplaintId(int complaintId) {
        String query = "SELECT f.*, c.complaint_number, u.username FROM feedback f " +
                "LEFT JOIN complaints c ON f.complaint_id = c.complaint_id " +
                "LEFT JOIN users u ON f.user_id = u.user_id " +
                "WHERE f.complaint_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {
            
            pst.setInt(1, complaintId);
            ResultSet rs = pst.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToFeedback(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving feedback: " + e.getMessage());
        }
        return null;
    }

    public List<Feedback> getAllFeedback() {
        String query = "SELECT f.*, c.complaint_number, u.username FROM feedback f " +
                "LEFT JOIN complaints c ON f.complaint_id = c.complaint_id " +
                "LEFT JOIN users u ON f.user_id = u.user_id " +
                "ORDER BY f.submitted_date DESC";
        
        List<Feedback> feedbackList = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            
            ResultSet rs = stmt.executeQuery(query);
            while (rs.next()) {
                feedbackList.add(mapResultSetToFeedback(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving feedback: " + e.getMessage());
        }
        return feedbackList;
    }

    public double getAverageRating() {
        String query = "SELECT AVG(rating) as avg_rating FROM feedback";
        
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            
            ResultSet rs = stmt.executeQuery(query);
            if (rs.next()) {
                return rs.getDouble("avg_rating");
            }
        } catch (SQLException e) {
            System.err.println("Error getting average rating: " + e.getMessage());
        }
        return 0.0;
    }

    private Feedback mapResultSetToFeedback(ResultSet rs) throws SQLException {
        Feedback feedback = new Feedback();
        feedback.setFeedbackId(rs.getInt("feedback_id"));
        feedback.setComplaintId(rs.getInt("complaint_id"));
        feedback.setUserId(rs.getInt("user_id"));
        feedback.setRating(rs.getInt("rating"));
        feedback.setComments(rs.getString("comments"));
        feedback.setComplaintNumber(rs.getString("complaint_number"));
        feedback.setUserName(rs.getString("username"));
        
        Timestamp submittedDate = rs.getTimestamp("submitted_date");
        if (submittedDate != null) {
            feedback.setSubmittedDate(submittedDate.toLocalDateTime());
        }
        
        return feedback;
    }
}
