<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.*" %>
<%@ page import="dao.*" %>
<%@ page import="model.*" %>
<%
    // Check session
    if (session.getAttribute("userId") == null) {
        response.sendRedirect("../login.jsp");
        return;
    }
    
    int userId = (Integer) session.getAttribute("userId");
    String role = (String) session.getAttribute("role");
    
    // Only users can access this page
    if (!"USER".equals(role)) {
        response.sendRedirect("../login.jsp");
        return;
    }
    
    ComplaintDAO complaintDAO = new ComplaintDAO();
    List<Complaint> complaints = complaintDAO.getComplaintsByUserId(userId);
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>My Dashboard - Complaint System</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.10.0/font/bootstrap-icons.css">
    <link href="https://cdnjs.cloudflare.com/ajax/libs/Chart.js/3.9.1/chart.min.css" rel="stylesheet">
    <style>
        :root {
            --primary: #667eea;
            --secondary: #764ba2;
            --success: #28a745;
            --danger: #dc3545;
            --warning: #ffc107;
            --info: #17a2b8;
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
        .topbar {
            background: white;
            padding: 20px 30px;
            margin-bottom: 30px;
            border-radius: 12px;
            box-shadow: 0 2px 8px rgba(0,0,0,0.1);
            display: flex;
            justify-content: space-between;
            align-items: center;
        }
        .stat-card {
            background: white;
            padding: 25px;
            border-radius: 12px;
            box-shadow: 0 2px 8px rgba(0,0,0,0.1);
            margin-bottom: 20px;
            border-left: 4px solid var(--primary);
            transition: transform 0.3s ease;
        }
        .stat-card:hover {
            transform: translateY(-5px);
        }
        .stat-card .stat-value {
            font-size: 32px;
            font-weight: 700;
            color: var(--primary);
        }
        .stat-card .stat-label {
            color: #666;
            font-size: 14px;
            margin-top: 5px;
        }
        .complaint-card {
            background: white;
            padding: 20px;
            border-radius: 12px;
            box-shadow: 0 2px 8px rgba(0,0,0,0.1);
            margin-bottom: 15px;
            transition: all 0.3s ease;
        }
        .complaint-card:hover {
            box-shadow: 0 4px 16px rgba(0,0,0,0.15);
        }
        .badge {
            padding: 6px 12px;
            border-radius: 20px;
            font-size: 12px;
            font-weight: 600;
        }
        .btn-primary {
            background: linear-gradient(135deg, var(--primary) 0%, var(--secondary) 100%);
            border: none;
            border-radius: 8px;
            padding: 10px 20px;
        }
        .btn-primary:hover {
            color: white;
            transform: translateY(-2px);
            box-shadow: 0 10px 25px rgba(102, 126, 234, 0.4);
        }
        .empty-state {
            text-align: center;
            padding: 60px 20px;
            color: #999;
        }
        .empty-state i {
            font-size: 64px;
            margin-bottom: 20px;
            opacity: 0.5;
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
            <a href="dashboard.jsp" class="nav-link active">
                <i class="bi bi-house"></i> Dashboard
            </a>
            <a href="complaint-form.jsp" class="nav-link">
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
        <div class="topbar">
            <h2><i class="bi bi-speedometer2"></i> Dashboard</h2>
            <span class="text-muted">Welcome, <%= session.getAttribute("username") %></span>
        </div>

        <!-- Statistics Cards -->
        <div class="row">
            <div class="col-md-3">
                <div class="stat-card">
                    <div class="stat-value"><%= complaints.size() %></div>
                    <div class="stat-label">Total Complaints</div>
                </div>
            </div>
            <div class="col-md-3">
                <div class="stat-card" style="border-left-color: #ffc107;">
                    <div class="stat-value" style="color: #ffc107;">
                        <%= complaints.stream().filter(c -> "PENDING".equals(c.getStatus())).count() %>
                    </div>
                    <div class="stat-label">Pending</div>
                </div>
            </div>
            <div class="col-md-3">
                <div class="stat-card" style="border-left-color: #17a2b8;">
                    <div class="stat-value" style="color: #17a2b8;">
                        <%= complaints.stream().filter(c -> "IN_PROGRESS".equals(c.getStatus())).count() %>
                    </div>
                    <div class="stat-label">In Progress</div>
                </div>
            </div>
            <div class="col-md-3">
                <div class="stat-card" style="border-left-color: #28a745;">
                    <div class="stat-value" style="color: #28a745;">
                        <%= complaints.stream().filter(c -> "RESOLVED".equals(c.getStatus())).count() %>
                    </div>
                    <div class="stat-label">Resolved</div>
                </div>
            </div>
        </div>

        <!-- Recent Complaints -->
        <div class="mt-5">
            <div class="topbar" style="margin-bottom: 20px;">
                <h4><i class="bi bi-list-ul"></i> Recent Complaints</h4>
                <a href="complaint-form.jsp" class="btn btn-primary">
                    <i class="bi bi-plus"></i> File New Complaint
                </a>
            </div>

            <% if (complaints.isEmpty()) { %>
                <div class="empty-state">
                    <i class="bi bi-inbox"></i>
                    <h5>No Complaints Yet</h5>
                    <p>You haven't filed any complaints yet. Click the button above to create one!</p>
                </div>
            <% } else { %>
                <% for (Complaint complaint : complaints) { %>
                    <div class="complaint-card">
                        <div class="row align-items-center">
                            <div class="col-md-8">
                                <h5><%= complaint.getComplaintNumber() %> - <%= complaint.getTitle() %></h5>
                                <p class="text-muted mb-2"><%= complaint.getDescription().substring(0, Math.min(100, complaint.getDescription().length())) %>...</p>
                                <div style="font-size: 12px;">
                                    <strong>Category:</strong> <%= complaint.getCategory() %> |
                                    <strong>Priority:</strong> <span class="badge bg-<%= "HIGH".equals(complaint.getPriority()) ? "danger" : "MEDIUM".equals(complaint.getPriority()) ? "warning" : "success" %>"><%= complaint.getPriority() %></span>
                                </div>
                            </div>
                            <div class="col-md-4 text-end">
                                <div class="mb-2">
                                    <span class="badge bg-<%= "SUBMITTED".equals(complaint.getStatus()) ? "secondary" : "PENDING".equals(complaint.getStatus()) ? "warning" : "IN_PROGRESS".equals(complaint.getStatus()) ? "info" : "RESOLVED".equals(complaint.getStatus()) ? "success" : "CLOSED".equals(complaint.getStatus()) ? "dark" : "danger" %>">
                                        <%= complaint.getStatus().replace("_", " ") %>
                                    </span>
                                </div>
                                <a href="complaint-details.jsp?id=<%= complaint.getComplaintId() %>" class="btn btn-sm btn-outline-primary">View Details</a>
                            </div>
                        </div>
                    </div>
                <% } %>
            <% } %>
        </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
