package com.hospital.web.servlet;

import com.hospital.model.User;
import com.hospital.web.BaseServlet;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.thymeleaf.context.Context;

import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (currentUser(request) != null) {
            response.sendRedirect(request.getContextPath() + "/dashboard");
            return;
        }
        Context context = new Context();
        context.setVariable("contextPath", request.getContextPath());
        render(response, "login", context);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String username = param(request, "username");
        String password = param(request, "password");

        try {
            User user = service().login(username, password);
            HttpSession session = request.getSession(true);
            request.changeSessionId();
            session.setAttribute("user", user);
            // Role-based redirection
            if (user.getRole() == User.Role.DOCTOR) {
                response.sendRedirect(request.getContextPath() + "/doctor/portal");
            } else if (user.getRole() == User.Role.PATIENT) {
                response.sendRedirect(request.getContextPath() + "/patient/portal");
            } else {
                response.sendRedirect(request.getContextPath() + "/dashboard");
            }
        } catch (Exception e) {
            Context context = new Context();
            context.setVariable("contextPath", request.getContextPath());
            context.setVariable("error", "Invalid username or password.");
            context.setVariable("username", username);
            render(response, "login", context);
        }
    }
}
