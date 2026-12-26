package com.hospital.web;

import com.hospital.model.User;
import com.hospital.rmi.HospitalService;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.thymeleaf.context.Context;

import java.io.IOException;

public abstract class BaseServlet extends HttpServlet {

    protected HospitalService service() {
        return RmiClient.getService();
    }

    protected User currentUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        return (User) session.getAttribute("user");
    }

    protected void requireLogin(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (currentUser(request) == null) {
            response.sendRedirect(request.getContextPath() + "/login");
        }
    }

    protected Context baseContext(HttpServletRequest request, String pageTitle, String activeNav) {
        Context context = new Context();
        context.setVariable("pageTitle", pageTitle);
        context.setVariable("activeNav", activeNav);
        context.setVariable("user", currentUser(request));
        context.setVariable("contextPath", request.getContextPath());

        HttpSession session = request.getSession(false);
        if (session != null) {
            Object message = session.getAttribute("flashMessage");
            Object error = session.getAttribute("flashError");
            if (message != null) {
                context.setVariable("flashMessage", message);
                session.removeAttribute("flashMessage");
            }
            if (error != null) {
                context.setVariable("flashError", error);
                session.removeAttribute("flashError");
            }
        }
        return context;
    }

    protected void flash(HttpSession session, String message) {
        session.setAttribute("flashMessage", message);
    }

    protected void flashError(HttpSession session, String message) {
        session.setAttribute("flashError", message);
    }

    protected void render(HttpServletResponse response, String template, Context context) throws IOException {
        response.setContentType("text/html;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(TemplateRenderer.render(template, context));
    }

    protected String param(HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        return value != null ? value.trim() : "";
    }
}
