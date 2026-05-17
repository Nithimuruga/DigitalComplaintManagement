package servlet;

import java.io.IOException;

import dao.ComplaintDAO;
import dao.FeedbackDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Complaint;
import model.Feedback;
import utils.ValidationUtil;
@WebServlet("/submitFeedback")
public class SubmitFeedbackServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private FeedbackDAO feedbackDAO;

    @Override
    public void init() throws ServletException {
        super.init();
        feedbackDAO = new FeedbackDAO();
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        int complaintId = Integer.parseInt(request.getParameter("complaintId"));
        int userId = (Integer) session.getAttribute("userId");
        int rating = Integer.parseInt(request.getParameter("rating"));
        String comments = request.getParameter("comments");

        ComplaintDAO complaintDAO = new ComplaintDAO();
        Complaint complaint = complaintDAO.getComplaintById(complaintId);
        if (complaint == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Complaint not found!");
            return;
        }

        String status = complaint.getStatus();
        if (!"RESOLVED".equals(status) && !"CLOSED".equals(status)) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Feedback can only be submitted for resolved complaints!");
            return;
        }

        if (!ValidationUtil.isValidRating(rating)) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid rating!");
            return;
        }

        Feedback feedback = new Feedback(complaintId, userId, rating, comments);
        
        if (feedbackDAO.submitFeedback(feedback)) {
            response.sendRedirect("user/dashboard.jsp?success=Feedback submitted successfully");
        } else {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
}
