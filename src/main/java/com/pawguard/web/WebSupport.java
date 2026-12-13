package com.pawguard.web;

import com.pawguard.repository.DatabaseManager;
import com.pawguard.repository.UserRepository;
import com.pawguard.service.AuthenticationService;
import java.security.SecureRandom;
import java.util.Base64;
import jakarta.servlet.http.HttpServletRequest;

final class WebSupport {
    private static final SecureRandom RANDOM = new SecureRandom();
    private WebSupport() {}
    static AuthenticationService authentication() {
        DatabaseManager database = new DatabaseManager();
        return new AuthenticationService(new UserRepository(database));
    }
    static String csrfToken(HttpServletRequest request) {
        var session = request.getSession(true);
        String token = (String) session.getAttribute("csrfToken");
        if (token == null) { byte[] bytes = new byte[32]; RANDOM.nextBytes(bytes); token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes); session.setAttribute("csrfToken", token); }
        return token;
    }
    static String context(HttpServletRequest request) { return request.getContextPath(); }
}
