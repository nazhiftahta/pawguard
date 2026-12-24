package com.pawguard.web;

import com.pawguard.model.person.AuthenticatedUser;
import com.pawguard.util.SessionManager;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet(urlPatterns = {"/admin/*", "/vet/*", "/volunteer/*"})
public final class RoleHomeServlet extends HttpServlet {
    @Override protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        AuthenticatedUser user = SessionManager.getCurrentUser(request);
        request.setAttribute("currentUser", user);
        request.setAttribute("canManageUsers", user.getRole() == com.pawguard.enums.Role.ADMIN);
        request.setAttribute("workspaceLink", switch(user.getRole()) {
            case ADMIN -> "/admin/operations";
            case VET -> "/vet/records";
            case VOLUNTEER -> "/volunteer/tasks";
            case ADOPTER -> "/adoptions/applications";
        });
        request.setAttribute("roleTitle", switch (user.getRole()) {
            case ADMIN -> "Dashboard pengelola";
            case VET -> "Dashboard kesehatan";
            case VOLUNTEER -> "Papan tugas relawan";
            case ADOPTER -> "Katalog adopsi";
        });
        request.setAttribute("roleDescription", switch (user.getRole()) {
            case ADMIN -> "Kelola katalog shelter, tinjau pengajuan, dan pantau operasional.";
            case VET -> "Area kerja dokter hewan untuk rekam medis dan jadwal imunisasi.";
            case VOLUNTEER -> "Area relawan untuk melihat dan mengelola tugas perawatan.";
            case ADOPTER -> "Jelajahi hewan dan kelola perjalanan adopsi Anda.";
        });
        request.getRequestDispatcher("/WEB-INF/views/role-home.jsp").forward(request, response);
    }
}
