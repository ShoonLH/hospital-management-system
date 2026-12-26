package com.hospital.web.servlet;

import com.hospital.model.User;
import com.hospital.web.BaseServlet;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.thymeleaf.context.Context;

import java.io.IOException;

@WebServlet("/dashboard")
public class DashboardServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        requireLogin(request, response);
        User user = currentUser(request);
        if (user != null) {
            if (user.getRole() == User.Role.PATIENT) {
                response.sendRedirect(request.getContextPath() + "/patient/portal");
                return;
            } else if (user.getRole() == User.Role.DOCTOR) {
                response.sendRedirect(request.getContextPath() + "/doctor/portal");
                return;
            }
        }

        try {
            Context context = baseContext(request, "Dashboard", "dashboard");
            context.setVariable("patientCount", service().getAllPatients().size());
            context.setVariable("doctorCount", service().getAllDoctors().size());
            context.setVariable("appointmentCount", service().getAllAppointments().size());
            context.setVariable("pendingBills", service().getAllBills().stream()
                    .filter(b -> b.getStatus() == com.hospital.model.Bill.Status.PENDING).count());
            context.setVariable("recentAppointments", service().getAllAppointments().stream().limit(5).toList());
            render(response, "dashboard", context);
        } catch (Exception e) {
            Context context = baseContext(request, "Dashboard", "dashboard");
            context.setVariable("error", e.getMessage());
            render(response, "dashboard", context);
        }
    }
}
