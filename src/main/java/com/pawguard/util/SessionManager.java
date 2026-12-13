package com.pawguard.util;

import com.pawguard.model.person.Person;
import com.pawguard.model.person.AuthenticatedUser;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/** Session-scoped identity helpers; never store one global user for all browser sessions. */
public final class SessionManager {
    public static final String USER_KEY = "authenticatedUser";
    private SessionManager() { }
    public static void login(HttpServletRequest request, Person user) { request.getSession(true).setAttribute(USER_KEY, new AuthenticatedUser(user)); }
    public static AuthenticatedUser getCurrentUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        Object user = session == null ? null : session.getAttribute(USER_KEY);
        return user instanceof AuthenticatedUser principal ? principal : null;
    }
    public static boolean isLoggedIn(HttpServletRequest request) { return getCurrentUser(request) != null; }
    public static void logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) session.invalidate();
    }
}
