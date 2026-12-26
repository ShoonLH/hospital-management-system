package com.hospital.web.servlet;

import com.hospital.model.Appointment;
import com.hospital.model.User;
import com.hospital.web.BaseServlet;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.thymeleaf.context.Context;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;

@WebServlet("/appointments")
public class AppointmentServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        requireLogin(request, response);
        User user = currentUser(request);
        if (user != null && user.getRole() == User.Role.PATIENT) {
            response.sendRedirect(request.getContextPath() + "/patient/portal?tab=appointments");
            return;
        } else if (user != null && user.getRole() == User.Role.DOCTOR) {
            response.sendRedirect(request.getContextPath() + "/doctor/portal");
            return;
        }

        Context context = baseContext(request, "Appointments", "appointments");
        try {
            context.setVariable("appointments", service().getAllAppointments());
            context.setVariable("patients", service().getAllPatients());
            context.setVariable("doctors", service().getAllDoctors());
        } catch (Exception e) {
            context.setVariable("error", e.getMessage());
            context.setVariable("appointments", java.util.Collections.emptyList());
            context.setVariable("patients", java.util.Collections.emptyList());
            context.setVariable("doctors", java.util.Collections.emptyList());
        }
        context.setVariable("statuses", Appointment.Status.values());
        render(response, "appointments", context);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        requireLogin(request, response);
        if (response.isCommitted()) return;

        String action = param(request, "action");
        try {
            if ("create".equals(action)) {
                Appointment appt = new Appointment();
                appt.setPatientId(Integer.parseInt(param(request, "patientId")));
                appt.setDoctorId(Integer.parseInt(param(request, "doctorId")));
                appt.setAppointmentDate(LocalDate.parse(param(request, "appointmentDate")));
                appt.setAppointmentTime(LocalTime.parse(param(request, "appointmentTime")));
                appt.setReason(param(request, "reason"));
                appt.setStatus(Appointment.Status.SCHEDULED);
                int id = service().scheduleAppointment(appt);
                flash(request.getSession(), "Appointment scheduled with ID " + id + ".");
            } else if ("status".equals(action)) {
                int id = Integer.parseInt(param(request, "appointmentId"));
                Appointment.Status status = Appointment.Status.valueOf(param(request, "status").toUpperCase());
                service().updateAppointmentStatus(id, status);
                flash(request.getSession(), "Appointment status updated.");
            }
        } catch (Exception e) {
            flashError(request.getSession(), e.getMessage());
        }
        response.sendRedirect(request.getContextPath() + "/appointments");
    }
}
