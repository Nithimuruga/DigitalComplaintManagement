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
@WebServlet("/updateComplaintStatus")
public class UpdateComplaintStatusServlet extends HttpServlet {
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
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        int complaintId = Integer.parseInt(request.getParameter("complaintId"));
        String newStatus = request.getParameter("status");
        int userId = (Integer) session.getAttribute("userId");

        if (complaintDAO.updateComplaintStatus(complaintId, newStatus, userId)) {
            Complaint complaint = complaintDAO.getComplaintById(complaintId);
            if (complaint != null) {
                Notification notification = new Notification(complaint.getUserId(), complaintId, 
                        "STATUS_UPDATE", "Your complaint status has been updated to: " + newStatus);
                notificationDAO.createNotification(notification);
            }
            
            response.sendRedirect(request.getHeader("Referer") != null ? request.getHeader("Referer") : "dashboard.jsp");
        } else {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
}
