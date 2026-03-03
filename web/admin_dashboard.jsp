<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="javax.servlet.http.HttpSession" %>
<%
    HttpSession session = request.getSession(false);
    if (session == null || !"admin".equals(session.getAttribute("role"))) {
        response.sendRedirect("login.jsp");
        return;
    }
%>
<!DOCTYPE html>
<html>
<head>
    <title>Admin Dashboard</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
<h2>Admin Dashboard</h2>
<p>Welcome, <%= session.getAttribute("user") %></p>

<h3>Manage Staff Users</h3>

<a href="add_staff.jsp">Add New Staff</a>
<a href="view_staff.jsp">View/Edit/Delete Staff</a>
<a href="help.jsp">Help</a>
<a href="login.jsp">Logout</a>
</body>
</html>