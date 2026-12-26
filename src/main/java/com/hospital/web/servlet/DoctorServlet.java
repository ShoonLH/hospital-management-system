package com.hospital.web.servlet;

import com.hospital.model.Doctor;
import com.hospital.model.User;
import com.hospital.web.BaseServlet;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.thymeleaf.context.Context;

import java.io.IOException;
import java.math.BigDecimal;

@WebServlet("/doctors")
public class DoctorServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        requireLogin(request, response);
        if (response.isCommitted()) return;

        // Only ADMIN and RECEPTIONIST can manage doctors list
        User user = currentUser(request);
        if (user != null && user.getRole() == User.Role.DOCTOR) {
            response.sendRedirect(request.getContextPath() + "/doctor/portal");
            return;
        } else if (user != null && user.getRole() == User.Role.PATIENT) {
            response.sendRedirect(request.getContextPath() + "/patient/portal?tab=doctors");
            return;
        }

        Context context = baseContext(request, "Doctors", "doctors");
        try {
            context.setVariable("doctors", service().getAllDoctors());
        } catch (Exception e) {
            context.setVariable("error", e.getMessage());
            context.setVariable("doctors", java.util.Collections.emptyList());
        }
        render(response, "doctors", context);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        requireLogin(request, response);
        if (response.isCommitted()) return;

        String action = param(request, "action");
        try {
            if ("create".equals(action)) {
                // Step 1: create the user account with DOCTOR role
                String fullName = param(request, "fullName");
                String username = param(request, "username");
                String password = param(request, "password");
                String email    = param(request, "email");
                String phone    = param(request, "phone");

                // Register the linked account and profile in a single transaction.
                Doctor doctor = new Doctor();
                doctor.setFullName(fullName);
                doctor.setSpecialization(param(request, "specialization"));
                doctor.setLicenseNumber(param(request, "licenseNumber"));
                doctor.setDepartment(param(request, "department"));
                String feeStr = param(request, "consultationFee");
                doctor.setConsultationFee(feeStr.isEmpty() ? BigDecimal.ZERO : new BigDecimal(feeStr));

                int doctorId = service().registerDoctor(username, password, doctor, email, phone);
                flash(request.getSession(), "Doctor '" + fullName + "' added (ID " + doctorId + "). Login: " + username);

            } else if ("delete".equals(action)) {
                int id = Integer.parseInt(param(request, "doctorId"));
                service().deleteDoctor(id);
                flash(request.getSession(), "Doctor removed.");
            }
        } catch (Exception e) {
            flashError(request.getSession(), e.getMessage());
        }
        response.sendRedirect(request.getContextPath() + "/doctors");
    }
}
