<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<% 
    if (request.getSession(false) != null && request.getSession().getAttribute("userId") != null) {
        response.sendRedirect(request.getSession().getAttribute("role").equals("ADMIN") ? "admin/dashboard.jsp" : "user/dashboard.jsp");
    } else {
        response.sendRedirect("login.jsp");
    }
%>
