package com.pawguard.web;

import com.pawguard.enums.Role;
import com.pawguard.model.person.Person;
import com.pawguard.repository.DatabaseManager;
import com.pawguard.repository.UserRepository;
import com.pawguard.service.AuthenticationService;
import com.pawguard.util.SessionManager;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

/** Admin-only provisioning for veterinarian and volunteer accounts. */
@WebServlet("/admin/users")
public final class StaffUserServlet extends HttpServlet {
    private AuthenticationService auth;
    private UserRepository users;
    @Override public void init() {
        DatabaseManager db = new DatabaseManager();
        auth = new AuthenticationService(new UserRepository(db));
        users = new UserRepository(db);
    }
    @Override protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setAttribute("users", users.findAll());
        request.setAttribute("currentUser", SessionManager.getCurrentUser(request));
        Object notice = request.getSession().getAttribute("staffNotice");
        if (notice != null) { request.setAttribute("notice", notice); request.getSession().removeAttribute("staffNotice"); }
        request.getRequestDispatcher("/WEB-INF/views/staff-users.jsp").forward(request, response);
    }
    @Override protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            Role role = Role.valueOf(request.getParameter("role"));
            Person staff = auth.createStaff(role, request.getParameter("fullName"), request.getParameter("email"),
                    request.getParameter("phone"), request.getParameter("username"), request.getParameter("password"),
                    request.getParameter("staffDetail"));
            request.getSession().setAttribute("staffNotice", "Akun " + staff.getRole() + " berhasil dibuat. Berikan username dan password awal kepada pemilik akun dengan aman.");
            response.sendRedirect(request.getContextPath() + "/admin/users");
        } catch (IllegalArgumentException e) {
            request.setAttribute("error", e.getMessage());
            doGet(request, response);
        } catch (RuntimeException e) {
            request.setAttribute("error", "Akun tidak dapat dibuat. Periksa koneksi database atau username yang digunakan.");
            doGet(request, response);
        }
    }
}
