package com.pawguard.web;

import com.pawguard.enums.Role;
import com.pawguard.model.person.AuthenticatedUser;
import com.pawguard.util.SessionManager;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/** Server-side authorization for role namespaces; UI visibility is not access control. */
@WebFilter(urlPatterns = {"/admin/*", "/vet/*", "/volunteer/*", "/profile/*", "/adoptions/*"})
public final class RoleAuthorizationFilter implements Filter {
    @Override public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;
        AuthenticatedUser user = SessionManager.getCurrentUser(request);
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login?next=" + request.getRequestURI().substring(request.getContextPath().length()));
            return;
        }
        String path = request.getServletPath() + (request.getPathInfo() == null ? "" : request.getPathInfo());
        Role required = path.startsWith("/admin/") ? Role.ADMIN : path.startsWith("/vet/") ? Role.VET
                : path.startsWith("/volunteer/") ? Role.VOLUNTEER : path.startsWith("/profile/") || path.startsWith("/adoptions/") ? Role.ADOPTER : null;
        if (required == null || user.getRole() != required) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Peran akun tidak memiliki akses ke halaman ini.");
            return;
        }
        chain.doFilter(request, response);
    }
}
