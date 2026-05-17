<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%
    // Check session
    if (session.getAttribute("userId") == null) {
        response.sendRedirect("../login.jsp");
        return;
    }
    
    String role = (String) session.getAttribute("role");
    if (!"USER".equals(role)) {
        response.sendRedirect("../login.jsp");
        return;
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>File New Complaint - Complaint System</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.10.0/font/bootstrap-icons.css">
    <style>
        :root {
            --primary: #667eea;
            --secondary: #764ba2;
        }
        body {
            background: #f7fafc;
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
        }
        .sidebar {
            background: linear-gradient(135deg, var(--primary) 0%, var(--secondary) 100%);
            min-height: 100vh;
            position: fixed;
            left: 0;
            top: 0;
            width: 250px;
            padding: 20px;
            color: white;
            overflow-y: auto;
        }
        .sidebar .logo {
            font-size: 24px;
            font-weight: 700;
            margin-bottom: 30px;
            padding-bottom: 20px;
            border-bottom: 1px solid rgba(255,255,255,0.3);
        }
        .sidebar .nav-link {
            color: rgba(255,255,255,0.8);
            padding: 12px 15px;
            margin-bottom: 5px;
            border-radius: 8px;
            transition: all 0.3s ease;
            text-decoration: none;
            display: flex;
            align-items: center;
            gap: 10px;
        }
        .sidebar .nav-link:hover, .sidebar .nav-link.active {
            background: rgba(255,255,255,0.2);
            color: white;
        }
        .main-content {
            margin-left: 250px;
            padding: 30px;
        }
        .form-container {
            background: white;
            padding: 40px;
            border-radius: 12px;
            box-shadow: 0 2px 8px rgba(0,0,0,0.1);
            max-width: 800px;
        }
        .form-container h2 {
            color: var(--primary);
            margin-bottom: 30px;
            font-weight: 700;
        }
        .form-label {
            color: #333;
            font-weight: 600;
            margin-bottom: 8px;
        }
        .form-control, .form-select {
            border: 2px solid #e0e0e0;
            border-radius: 8px;
            padding: 10px 15px;
            transition: all 0.3s ease;
        }
        .form-control:focus, .form-select:focus {
            border-color: var(--primary);
            box-shadow: 0 0 0 0.2rem rgba(102, 126, 234, 0.25);
        }
        .btn-submit {
            background: linear-gradient(135deg, var(--primary) 0%, var(--secondary) 100%);
            border: none;
            padding: 12px 40px;
            font-weight: 600;
            border-radius: 8px;
            width: 100%;
            margin-top: 20px;
            transition: all 0.3s ease;
        }
        .btn-submit:hover {
            transform: translateY(-2px);
            box-shadow: 0 10px 25px rgba(102, 126, 234, 0.4);
            color: white;
        }
        .alert {
            border-radius: 10px;
            border: none;
        }
    </style>
</head>
<body>
    <!-- Sidebar -->
    <div class="sidebar">
        <div class="logo">
            <i class="bi bi-shield-check"></i> Complaint Portal
        </div>
        <nav>
            <a href="dashboard.jsp" class="nav-link">
                <i class="bi bi-house"></i> Dashboard
            </a>
            <a href="complaint-form.jsp" class="nav-link active">
                <i class="bi bi-plus-circle"></i> New Complaint
            </a>
            <a href="my-complaints.jsp" class="nav-link">
                <i class="bi bi-list-check"></i> My Complaints
            </a>
            <a href="profile.jsp" class="nav-link">
                <i class="bi bi-person"></i> Profile
            </a>
            <a href="../logout" class="nav-link">
                <i class="bi bi-box-arrow-right"></i> Logout
            </a>
        </nav>
    </div>

    <!-- Main Content -->
    <div class="main-content">
        <div class="form-container">
            <h2><i class="bi bi-pencil-square"></i> File New Complaint</h2>

            <% if (request.getAttribute("error") != null) { %>
                <div class="alert alert-danger alert-dismissible fade show" role="alert">
                    <i class="bi bi-exclamation-circle"></i> <%= request.getAttribute("error") %>
                    <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
                </div>
            <% } %>

            <% if (request.getAttribute("success") != null) { %>
                <div class="alert alert-success alert-dismissible fade show" role="alert">
                    <i class="bi bi-check-circle"></i> <%= request.getAttribute("success") %>
                    <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
                </div>
            <% } %>

            <form action="../createComplaint" method="POST" enctype="multipart/form-data">
                <div class="mb-3">
                    <label for="category" class="form-label">Complaint Category *</label>
                    <select class="form-select" id="category" name="category" required>
                        <option value="">Select a category</option>
                        <option value="Technical Issues">Technical Issues</option>
                        <option value="Hostel Issues">Hostel Issues</option>
                        <option value="Water Problems">Water Problems</option>
                        <option value="Electricity Problems">Electricity Problems</option>
                        <option value="Transport Issues">Transport Issues</option>
                        <option value="Internet/WiFi Issues">Internet/WiFi Issues</option>
                        <option value="Staff Complaints">Staff Complaints</option>
                        <option value="Maintenance Issues">Maintenance Issues</option>
                        <option value="Other">Other</option>
                    </select>
                </div>

                <div class="mb-3">
                    <label for="title" class="form-label">Complaint Title *</label>
                    <input type="text" class="form-control" id="title" name="title" 
                           placeholder="Brief title of your complaint" required maxlength="200">
                    <small class="text-muted">5-200 characters</small>
                </div>

                <div class="mb-3">
                    <label for="description" class="form-label">Detailed Description *</label>
                    <textarea class="form-control" id="description" name="description" 
                              rows="6" placeholder="Please provide detailed information about your complaint" 
                              required minlength="10"></textarea>
                    <small class="text-muted">Minimum 10 characters</small>
                </div>

                <div class="mb-3">
                    <label for="priority" class="form-label">Priority Level *</label>
                    <select class="form-select" id="priority" name="priority" required>
                        <option value="">Select priority</option>
                        <option value="LOW">Low - Can be addressed later</option>
                        <option value="MEDIUM">Medium - Should be addressed soon</option>
                        <option value="HIGH">High - Urgent attention needed</option>
                    </select>
                </div>

                <div class="mb-3">
                    <label for="attachment" class="form-label">Attachment (Optional)</label>
                    <input type="file" class="form-control" id="attachment" name="attachment" 
                           accept=".pdf,.doc,.docx,.jpg,.jpeg,.png,.gif,.txt">
                    <small class="text-muted">Max 5MB. Allowed: PDF, DOC, DOCX, JPG, PNG, GIF, TXT</small>
                </div>

                <button type="submit" class="btn btn-primary btn-submit">
                    <i class="bi bi-send"></i> Submit Complaint
                </button>
            </form>
        </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
