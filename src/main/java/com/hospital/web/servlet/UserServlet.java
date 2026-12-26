package com.hospital.web.servlet;

import com.hospital.model.User;
import com.hospital.web.BaseServlet;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.thymeleaf.context.Context;

import java.io.IOException;

@WebServlet("/users")
public class UserServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        User user = currentUser(request);
        if (user == null || user.getRole() != User.Role.ADMIN) {
            if (user != null && user.getRole() == User.Role.PATIENT) {
                response.sendRedirect(request.getContextPath() + "/patient/portal");
            } else if (user != null && user.getRole() == User.Role.DOCTOR) {
                response.sendRedirect(request.getContextPath() + "/doctor/portal");
            } else {
                response.sendRedirect(request.getContextPath() + "/dashboard");
            }
            return;
        }

        Context context = baseContext(request, "User Management", "users");
        try {
            context.setVariable("users", service().getAllUsers());
            context.setVariable("roles", User.Role.values());
        } catch (Exception e) {
            context.setVariable("error", e.getMessage());
            context.setVariable("users", java.util.Collections.emptyList());
            context.setVariable("roles", User.Role.values());
        }
        render(response, "users", context);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        requireLogin(request, response);
        if (response.isCommitted()) return;

        String action = param(request, "action");
        try {
            if ("create".equals(action)) {
                String username = param(request, "username");
                String password = param(request, "password");
                String fullName = param(request, "fullName");
                User.Role role = User.Role.valueOf(param(request, "role").toUpperCase());
                String email = param(request, "email");
                String phone = param(request, "phone");

                int id = service().registerUser(username, password, fullName, role, email, phone);
                flash(request.getSession(), "User '" + username + "' registered with ID " + id + ".");
            }
        } catch (Exception e) {
            flashError(request.getSession(), e.getMessage());
        }
        response.sendRedirect(request.getContextPath() + "/users");
    }
}
