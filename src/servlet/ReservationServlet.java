package servlet;

import util.DBConnection;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.*;
import java.sql.*;
import java.time.*;
import java.time.temporal.ChronoUnit;

public class ReservationServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getParameter("action");

        switch(action) {
            case "add":
                addReservation(request, response);
                break;
            case "edit":
                editReservation(request, response);
                break;
            case "delete":
                deleteReservation(request, response);
                break;
            case "bill":
                calculateBill(request, response);
                break;
        }
    }

    // Add a new reservation
    private void addReservation(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String resNo = request.getParameter("reservation_no");
        String guest = request.getParameter("guest_name");
        String address = request.getParameter("address");
        String contact = request.getParameter("contact_number");
        String roomType = request.getParameter("room_type");
        String checkIn = request.getParameter("check_in");
        String checkOut = request.getParameter("check_out");

        try (Connection con = DBConnection.getConnection()) {
            String sql = "INSERT INTO reservations(reservation_no, guest_name, address, contact_number, room_type, check_in, check_out) VALUES(?,?,?,?,?,?,?)";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setString(1, resNo);
            pst.setString(2, guest);
            pst.setString(3, address);
            pst.setString(4, contact);
            pst.setString(5, roomType);
            pst.setDate(6, Date.valueOf(checkIn));
            pst.setDate(7, Date.valueOf(checkOut));
            pst.executeUpdate();
            response.sendRedirect("staff_dashboard.jsp?success=added");
        } catch (SQLException e) {
            e.printStackTrace();
            response.sendRedirect("staff_dashboard.jsp?error=addfail");
        }
    }

    // Edit an existing reservation
    private void editReservation(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String resNo = request.getParameter("reservation_no");
        String guest = request.getParameter("guest_name");
        String address = request.getParameter("address");
        String contact = request.getParameter("contact_number");
        String roomType = request.getParameter("room_type");
        String checkIn = request.getParameter("check_in");
        String checkOut = request.getParameter("check_out");

        try (Connection con = DBConnection.getConnection()) {
            String sql = "UPDATE reservations SET guest_name=?, address=?, contact_number=?, room_type=?, check_in=?, check_out=? WHERE reservation_no=?";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setString(1, guest);
            pst.setString(2, address);
            pst.setString(3, contact);
            pst.setString(4, roomType);
            pst.setDate(5, Date.valueOf(checkIn));
            pst.setDate(6, Date.valueOf(checkOut));
            pst.setString(7, resNo);
            pst.executeUpdate();
            response.sendRedirect("staff_dashboard.jsp?success=updated");
        } catch (SQLException e) {
            e.printStackTrace();
            response.sendRedirect("staff_dashboard.jsp?error=updatefail");
        }
    }

    // Delete a reservation
    private void deleteReservation(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String resNo = request.getParameter("reservation_no");
        try (Connection con = DBConnection.getConnection()) {
            String sql = "DELETE FROM reservations WHERE reservation_no=?";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setString(1, resNo);
            pst.executeUpdate();
            response.sendRedirect("staff_dashboard.jsp?success=deleted");
        } catch (SQLException e) {
            e.printStackTrace();
            response.sendRedirect("staff_dashboard.jsp?error=deletefail");
        }
    }

    // Calculate bill based on room type and number of nights
    private void calculateBill(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String resNo = request.getParameter("reservation_no");

        try (Connection con = DBConnection.getConnection()) {
            String sql = "SELECT room_type, check_in, check_out FROM reservations WHERE reservation_no=?";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setString(1, resNo);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                String roomType = rs.getString("room_type");
                LocalDate checkIn = rs.getDate("check_in").toLocalDate();
                LocalDate checkOut = rs.getDate("check_out").toLocalDate();

                long nights = ChronoUnit.DAYS.between(checkIn, checkOut);

                String rateSql = "SELECT rate_per_night FROM room_rates WHERE room_type=?";
                PreparedStatement ratePst = con.prepareStatement(rateSql);
                ratePst.setString(1, roomType);
                ResultSet rateRs = ratePst.executeQuery();

                double total = 0;
                if (rateRs.next()) {
                    total = rateRs.getDouble("rate_per_night") * nights;
                }

                response.getWriter().println("Total Bill for Reservation " + resNo + ": $" + total);
            } else {
                response.getWriter().println("Reservation not found.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            response.getWriter().println("Error calculating bill.");
        }
    }
}