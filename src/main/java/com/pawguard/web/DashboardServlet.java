package com.pawguard.web;

import com.pawguard.enums.Role;
import com.pawguard.model.person.AuthenticatedUser;
import com.pawguard.util.SessionManager;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/dashboard")
public final class DashboardServlet extends HttpServlet {
    @Override protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        AuthenticatedUser user = SessionManager.getCurrentUser(request);
        if (user == null) { response.sendRedirect(request.getContextPath() + "/login"); return; }
        String route = switch (user.getRole()) {
            case ADMIN -> "/admin/dashboard";
            case VET -> "/vet/dashboard";
            case VOLUNTEER -> "/volunteer/tasks";
            case ADOPTER -> "/animals";
        };
        response.sendRedirect(request.getContextPath() + route);
    }
}
