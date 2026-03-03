<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="javax.servlet.http.HttpSession" %>
<%
    HttpSession session = request.getSession(false);
    if (session == null || !"staff".equals(session.getAttribute("role")) && !"admin".equals(session.getAttribute("role"))) {
        response.sendRedirect("login.jsp");
        return;
    }
%>
<!DOCTYPE html>
<html>
<head>
    <title>Staff Dashboard</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
<h2>Staff Dashboard</h2>
<p>Welcome, <%= session.getAttribute("user") %></p>

<h3>Manage Reservations</h3>

<a href="add_reservation.jsp">Add Reservation</a>
<a href="view_reservation.jsp">View/Edit/Delete Reservation</a>
<a href="help.jsp">Help</a>
<a href="login.jsp">Logout</a>
</body>
</html>