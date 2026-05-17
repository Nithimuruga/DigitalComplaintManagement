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
    
    String role = (String) session.getAttribute("role");
    if (!"ADMIN".equals(role)) {
        response.sendRedirect("../login.jsp");
        return;
    }
    
    ComplaintDAO complaintDAO = new ComplaintDAO();
    Map<String, Integer> stats = complaintDAO.getComplaintStatistics();
    List<Complaint> complaints = complaintDAO.getAllComplaints();
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Admin Dashboard - Complaint System</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.10.0/font/bootstrap-icons.css">
    <link href="https://cdnjs.cloudflare.com/ajax/libs/Chart.js/3.9.1/chart.min.css" rel="stylesheet">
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
        .stat-value {
            font-size: 32px;
            font-weight: 700;
            color: var(--primary);
        }
        .stat-label {
            color: #666;
            font-size: 14px;
            margin-top: 5px;
        }
        .table-card {
            background: white;
            border-radius: 12px;
            box-shadow: 0 2px 8px rgba(0,0,0,0.1);
            overflow: hidden;
        }
        .table {
            margin-bottom: 0;
        }
        .table thead {
            background: #f8f9fa;
            border-bottom: 2px solid #e0e0e0;
        }
        .badge {
            padding: 6px 12px;
            border-radius: 20px;
        }
    </style>
</head>
<body>
    <!-- Sidebar -->
    <div class="sidebar">
        <div class="logo">
            <i class="bi bi-shield-check"></i> Admin Panel
        </div>
        <nav>
            <a href="dashboard.jsp" class="nav-link active">
                <i class="bi bi-speedometer2"></i> Dashboard
            </a>
            <a href="complaints.jsp" class="nav-link">
                <i class="bi bi-list-check"></i> All Complaints
            </a>
            <a href="reports.jsp" class="nav-link">
                <i class="bi bi-file-earmark-pdf"></i> Reports
            </a>
            <a href="users.jsp" class="nav-link">
                <i class="bi bi-people"></i> Users
            </a>
            <a href="analytics.jsp" class="nav-link">
                <i class="bi bi-graph-up"></i> Analytics
            </a>
            <a href="../logout" class="nav-link">
                <i class="bi bi-box-arrow-right"></i> Logout
            </a>
        </nav>
    </div>

    <!-- Main Content -->
    <div class="main-content">
        <div class="topbar">
            <h2><i class="bi bi-speedometer2"></i> Admin Dashboard</h2>
            <span class="text-muted">Welcome, <%= session.getAttribute("username") %></span>
        </div>

        <!-- Statistics Cards -->
        <div class="row">
            <div class="col-md-3">
                <div class="stat-card">
                    <div class="stat-value"><%= stats.getOrDefault("total", 0) %></div>
                    <div class="stat-label">Total Complaints</div>
                </div>
            </div>
            <div class="col-md-3">
                <div class="stat-card" style="border-left-color: #ffc107;">
                    <div class="stat-value" style="color: #ffc107;"><%= stats.getOrDefault("pending", 0) %></div>
                    <div class="stat-label">Pending</div>
                </div>
            </div>
            <div class="col-md-3">
                <div class="stat-card" style="border-left-color: #28a745;">
                    <div class="stat-value" style="color: #28a745;"><%= stats.getOrDefault("resolved", 0) %></div>
                    <div class="stat-label">Resolved</div>
                </div>
            </div>
            <div class="col-md-3">
                <div class="stat-card" style="border-left-color: #dc3545;">
                    <div class="stat-value" style="color: #dc3545;"><%= stats.getOrDefault("high_priority", 0) %></div>
                    <div class="stat-label">High Priority</div>
                </div>
            </div>
        </div>

        <!-- Recent Complaints -->
        <div class="mt-5">
            <div class="topbar" style="margin-bottom: 20px;">
                <h4><i class="bi bi-list-ul"></i> Recent Complaints</h4>
                <a href="complaints.jsp" class="btn btn-primary btn-sm">View All</a>
            </div>
            
            <div class="table-card">
                <table class="table">
                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>Category</th>
                            <th>Title</th>
                            <th>Priority</th>
                            <th>Status</th>
                            <th>Submitted Date</th>
                            <th>Action</th>
                        </tr>
                    </thead>
                    <tbody>
                        <% 
                        int count = 0;
                        for (Complaint complaint : complaints) {
                            if (count >= 10) break;
                        %>
                            <tr>
                                <td><strong><%= complaint.getComplaintNumber() %></strong></td>
                                <td><%= complaint.getCategory() %></td>
                                <td><%= complaint.getTitle().substring(0, Math.min(30, complaint.getTitle().length())) %>...</td>
                                <td>
                                    <span class="badge bg-<%= "HIGH".equals(complaint.getPriority()) ? "danger" : "MEDIUM".equals(complaint.getPriority()) ? "warning" : "success" %>">
                                        <%= complaint.getPriority() %>
                                    </span>
                                </td>
                                <td>
                                    <span class="badge bg-<%= "SUBMITTED".equals(complaint.getStatus()) ? "secondary" : "PENDING".equals(complaint.getStatus()) ? "warning" : "IN_PROGRESS".equals(complaint.getStatus()) ? "info" : "RESOLVED".equals(complaint.getStatus()) ? "success" : "dark" %>">
                                        <%= complaint.getStatus().replace("_", " ") %>
                                    </span>
                                </td>
                                <td><small><%= complaint.getSubmittedDate() %></small></td>
                                <td>
                                    <a href="complaint-details.jsp?id=<%= complaint.getComplaintId() %>" class="btn btn-sm btn-outline-primary">View</a>
                                </td>
                            </tr>
                        <% 
                            count++;
                        } 
                        %>
                    </tbody>
                </table>
            </div>
        </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
    <script src="https://cdnjs.cloudflare.com/ajax/libs/Chart.js/3.9.1/chart.min.js"></script>
</body>
</html>
