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
@WebServlet("/assignComplaint")
public class AssignComplaintServlet extends HttpServlet {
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
        if (session == null || session.getAttribute("role") == null || 
                !session.getAttribute("role").equals("ADMIN")) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access Denied!");
            return;
        }

        String complaintIdStr = request.getParameter("complaintId");
        String departmentIdStr = request.getParameter("departmentId");
        String staffIdStr = request.getParameter("staffId");

        if (ValidationUtil.isNullOrEmpty(complaintIdStr) || 
                ValidationUtil.isNullOrEmpty(departmentIdStr) || 
                ValidationUtil.isNullOrEmpty(staffIdStr)) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing required parameters!");
            return;
        }

        try {
            int complaintId = Integer.parseInt(complaintIdStr);
            int departmentId = Integer.parseInt(departmentIdStr);
            int staffId = Integer.parseInt(staffIdStr);

            if (complaintDAO.assignComplaint(complaintId, departmentId, staffId)) {
                Complaint complaint = complaintDAO.getComplaintById(complaintId);
                if (complaint != null) {
                    Notification notification = new Notification(complaint.getUserId(), complaintId, 
                            "COMPLAINT_ASSIGNED", "Your complaint has been assigned to a department.");
                    notificationDAO.createNotification(notification);
                }
                
                response.sendRedirect("admin/complaints.jsp?success=Complaint assigned successfully");
            } else {
                response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Failed to assign complaint!");
            }
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid parameters!");
        }
    }
}
