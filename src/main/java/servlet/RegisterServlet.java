package servlet;

import java.io.IOException;

import dao.UserDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.User;
import utils.ValidationUtil;
@WebServlet("/register")
public class RegisterServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private UserDAO userDAO;

    @Override
    public void init() throws ServletException {
        super.init();
        userDAO = new UserDAO();
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String username = request.getParameter("username");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");
        String firstName = request.getParameter("firstName");
        String lastName = request.getParameter("lastName");
        String phoneNumber = request.getParameter("phoneNumber");

        String error = validateRegistration(username, email, password, confirmPassword, firstName, lastName, phoneNumber);
        
        if (error != null) {
            request.setAttribute("error", error);
            request.getRequestDispatcher("register.jsp").forward(request, response);
            return;
        }

        if (userDAO.isUsernameExists(username)) {
            request.setAttribute("error", "Username already exists!");
            request.getRequestDispatcher("register.jsp").forward(request, response);
            return;
        }

        if (userDAO.isEmailExists(email)) {
            request.setAttribute("error", "Email already registered!");
            request.getRequestDispatcher("register.jsp").forward(request, response);
            return;
        }

        User user = new User(username, email, password, firstName, lastName);
        user.setPhoneNumber(phoneNumber);

        if (userDAO.registerUser(user)) {
            request.setAttribute("success", "Registration successful! Please login.");
            request.getRequestDispatcher("login.jsp").forward(request, response);
        } else {
            request.setAttribute("error", "Registration failed! Please try again.");
            request.getRequestDispatcher("register.jsp").forward(request, response);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        request.getRequestDispatcher("register.jsp").forward(request, response);
    }

    private String validateRegistration(String username, String email, String password, 
                                        String confirmPassword, String firstName, 
                                        String lastName, String phoneNumber) {
        
        if (ValidationUtil.isNullOrEmpty(username)) {
            return "Username is required!";
        }
        
        if (!ValidationUtil.isValidUsername(username)) {
            return "Username must be 3-20 characters (alphanumeric and underscore only)!";
        }
        
        if (ValidationUtil.isNullOrEmpty(email)) {
            return "Email is required!";
        }
        
        if (!ValidationUtil.isValidEmail(email)) {
            return "Invalid email format!";
        }
        
        if (ValidationUtil.isNullOrEmpty(password)) {
            return "Password is required!";
        }
        
        if (!ValidationUtil.isValidPassword(password)) {
            return "Password must be at least 6 characters!";
        }
        
        if (!password.equals(confirmPassword)) {
            return "Passwords do not match!";
        }
        
        if (ValidationUtil.isNullOrEmpty(firstName) || ValidationUtil.isNullOrEmpty(lastName)) {
            return "First name and last name are required!";
        }
        
        if (!ValidationUtil.isNullOrEmpty(phoneNumber) && !ValidationUtil.isValidPhone(phoneNumber)) {
            return "Invalid phone number format!";
        }
        
        return null;
    }
}
