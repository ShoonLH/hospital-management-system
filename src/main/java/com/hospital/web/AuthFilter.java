package com.hospital.web;

import jakarta.servlet.Filter;
import com.hospital.model.User;
import java.util.Set;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

public class AuthFilter implements Filter {

    @Override
    public void doFilter(
            ServletRequest request,
            ServletResponse response,
            FilterChain chain
    ) throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String path = req.getServletPath();
        String pathInfo = req.getPathInfo();
        String fullPath = path + (pathInfo != null ? pathInfo : "");

        // Allow public pages and static resources
        if (isPublic(path, fullPath)) {
            chain.doFilter(request, response);
            return;
        }

        // Check user session
        HttpSession session = req.getSession(false);

        if (session == null || session.getAttribute("user") == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        User user = (User) session.getAttribute("user");
        User.Role role = user.getRole();
        boolean staff = role == User.Role.ADMIN || role == User.Role.RECEPTIONIST;
        if ("POST".equalsIgnoreCase(req.getMethod())) {
            Set<String> staffPaths = Set.of("/patients", "/doctors", "/appointments", "/records", "/billing", "/rooms", "/users");
            boolean forbidden = staffPaths.contains(path) && !staff
                    || "/users".equals(path) && role != User.Role.ADMIN
                    || "/records".equals(path) && role != User.Role.ADMIN;
            if (forbidden) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN, "This role is not authorized for that action.");
                return;
            }
        }
        chain.doFilter(request, response);
    }

    private boolean isPublic(String servletPath, String fullPath) {
        return "/login".equals(servletPath)
                || "/register".equals(servletPath)
                || "/static".equals(servletPath)
                || fullPath.startsWith("/static/");
    }
}
