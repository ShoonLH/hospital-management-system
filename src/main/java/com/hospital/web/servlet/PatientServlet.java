package com.hospital.web.servlet;

import com.hospital.model.Patient;
import com.hospital.model.User;
import com.hospital.web.BaseServlet;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.thymeleaf.context.Context;

import java.io.IOException;
import java.time.LocalDate;

@WebServlet("/patients")
public class PatientServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        requireLogin(request, response);
        if (response.isCommitted()) return;

        User user = currentUser(request);
        if (user != null && user.getRole() == User.Role.PATIENT) {
            response.sendRedirect(request.getContextPath() + "/patient/portal");
            return;
        } else if (user != null && user.getRole() == User.Role.DOCTOR) {
            response.sendRedirect(request.getContextPath() + "/doctor/portal");
            return;
        }

        Context context = baseContext(request, "Patients", "patients");
        try {
            String query = param(request, "q");
            context.setVariable("query", query);
            context.setVariable("patients", query.isEmpty()
                    ? service().getAllPatients()
                    : service().searchPatients(query));
        } catch (Exception e) {
            context.setVariable("error", e.getMessage());
            context.setVariable("patients", java.util.Collections.emptyList());
            if (!context.containsVariable("query")) {
                context.setVariable("query", "");
            }
        }
        render(response, "patients", context);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        requireLogin(request, response);
        if (response.isCommitted()) return;

        String action = param(request, "action");
        try {
            if ("delete".equals(action)) {
                int id = Integer.parseInt(param(request, "patientId"));
                service().deletePatient(id);
                flash(request.getSession(), "Patient record removed.");
            } else {
                flashError(request.getSession(), "Unknown action.");
            }
        } catch (Exception e) {
            flashError(request.getSession(), e.getMessage());
        }
        response.sendRedirect(request.getContextPath() + "/patients");
    }
}
