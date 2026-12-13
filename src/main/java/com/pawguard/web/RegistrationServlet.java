package com.pawguard.web;

import com.pawguard.model.person.Adopter;
import com.pawguard.util.SessionManager;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/register")
public final class RegistrationServlet extends HttpServlet {
    @Override protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (SessionManager.isLoggedIn(request)) { response.sendRedirect(request.getContextPath() + "/dashboard"); return; }
        request.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(request, response);
    }
    @Override protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            Adopter adopter = WebSupport.authentication().registerAdopter(
                    request.getParameter("fullName"), request.getParameter("email"), request.getParameter("phone"),
                    request.getParameter("username"), request.getParameter("password"));
            request.changeSessionId();
            SessionManager.login(request, adopter);
            response.sendRedirect(request.getContextPath() + "/dashboard");
        } catch (IllegalArgumentException e) {
            request.setAttribute("error", e.getMessage());
            request.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(request, response);
        } catch (RuntimeException e) {
            request.setAttribute("error", "Pendaftaran gagal. Pastikan username belum dipakai dan MySQL tersedia.");
            request.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(request, response);
        }
    }
}
