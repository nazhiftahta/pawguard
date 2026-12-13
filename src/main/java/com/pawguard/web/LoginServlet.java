package com.pawguard.web;

import com.pawguard.model.person.AuthenticatedUser;
import com.pawguard.model.person.Person;
import com.pawguard.util.SessionManager;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/login")
public final class LoginServlet extends HttpServlet {
    @Override protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        AuthenticatedUser user = SessionManager.getCurrentUser(request);
        if (user != null) { response.sendRedirect(request.getContextPath() + "/dashboard"); return; }
        request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
    }
    @Override protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String username = request.getParameter("username"), password = request.getParameter("password");
        try {
            Person user = WebSupport.authentication().authenticate(username, password);
            if (user == null) {
                request.setAttribute("error", "Username atau password tidak cocok.");
                request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
                return;
            }
            request.changeSessionId(); // prevent session fixation
            SessionManager.login(request, user);
            response.sendRedirect(request.getContextPath() + "/dashboard");
        } catch (RuntimeException e) {
            request.setAttribute("error", "Layanan autentikasi belum tersedia. Periksa koneksi MySQL.");
            request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
        }
    }
}
