package servlet;

import java.io.IOException;

import dao.ComplaintDAO;
import dao.NotificationDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Complaint;
import model.Notification;
import utils.ValidationUtil;
@WebServlet("/createComplaint")
public class CreateComplaintServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private ComplaintDAO complaintDAO;
    private NotificationDAO notificationDAO;

    @Override
    public void init() throws ServletException {
        super.init();
        complaintDAO = new ComplaintDAO();
        notificationDAO = new NotificationDAO();
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        int userId = (Integer) session.getAttribute("userId");
        String category = request.getParameter("category");
        String title = request.getParameter("title");
        String description = request.getParameter("description");
        String priority = request.getParameter("priority");

        String error = validateComplaint(category, title, description, priority);
        
        if (error != null) {
            request.setAttribute("error", error);
            request.getRequestDispatcher("user/complaint-form.jsp").forward(request, response);
            return;
        }

        Complaint complaint = new Complaint(userId, category, title, description, priority);
        
        int complaintId = complaintDAO.createComplaint(complaint);
        
        if (complaintId > 0) {
            Notification notification = new Notification(userId, complaintId, "COMPLAINT_SUBMITTED", 
                    "Your complaint has been submitted successfully. Complaint ID: CMP-" + complaintId);
            notificationDAO.createNotification(notification);
            
            request.setAttribute("success", "Complaint submitted successfully!");
            request.getRequestDispatcher("user/dashboard.jsp").forward(request, response);
        } else {
            request.setAttribute("error", "Failed to submit complaint!");
            request.getRequestDispatcher("user/complaint-form.jsp").forward(request, response);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect("login.jsp");
        } else {
            request.getRequestDispatcher("user/complaint-form.jsp").forward(request, response);
        }
    }

    private String validateComplaint(String category, String title, String description, String priority) {
        if (ValidationUtil.isNullOrEmpty(category)) {
            return "Please select a complaint category!";
        }
        
        if (!ValidationUtil.isValidTitle(title)) {
            return "Complaint title must be between 5-200 characters!";
        }
        
        if (!ValidationUtil.isValidDescription(description)) {
            return "Complaint description must be at least 10 characters!";
        }
        
        if (ValidationUtil.isNullOrEmpty(priority) || 
                (!priority.equals("LOW") && !priority.equals("MEDIUM") && !priority.equals("HIGH"))) {
            return "Please select a valid priority level!";
        }
        
        return null;
    }
}
