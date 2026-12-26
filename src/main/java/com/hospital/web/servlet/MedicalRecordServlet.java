package com.hospital.web.servlet;

import com.hospital.model.MedicalRecord;
import com.hospital.model.User;
import com.hospital.web.BaseServlet;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.thymeleaf.context.Context;

import java.io.IOException;
import java.time.LocalDate;

@WebServlet("/records")
public class MedicalRecordServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        requireLogin(request, response);
        User user = currentUser(request);
        if (user != null && user.getRole() == User.Role.PATIENT) {
            response.sendRedirect(request.getContextPath() + "/patient/portal?tab=records");
            return;
        } else if (user != null && user.getRole() == User.Role.DOCTOR) {
            response.sendRedirect(request.getContextPath() + "/doctor/portal");
            return;
        }

        Context context = baseContext(request, "Medical Records", "records");
        try {
            context.setVariable("records", service().getAllMedicalRecords());
            context.setVariable("patients", service().getAllPatients());
            context.setVariable("doctors", service().getAllDoctors());
        } catch (Exception e) {
            context.setVariable("error", e.getMessage());
            context.setVariable("records", java.util.Collections.emptyList());
            context.setVariable("patients", java.util.Collections.emptyList());
            context.setVariable("doctors", java.util.Collections.emptyList());
        }
        render(response, "records", context);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        requireLogin(request, response);
        if (response.isCommitted()) return;

        try {
            MedicalRecord record = new MedicalRecord();
            record.setPatientId(Integer.parseInt(param(request, "patientId")));
            record.setDoctorId(Integer.parseInt(param(request, "doctorId")));
            String apptId = param(request, "appointmentId");
            if (!apptId.isEmpty()) {
                record.setAppointmentId(Integer.parseInt(apptId));
            }
            record.setVisitDate(LocalDate.parse(param(request, "visitDate")));
            record.setSymptoms(param(request, "symptoms"));
            record.setDiagnosis(param(request, "diagnosis"));
            record.setPrescription(param(request, "prescription"));
            record.setLabResults(param(request, "labResults"));

            int id = service().addMedicalRecord(record);
            flash(request.getSession(), "Medical record created with ID " + id + ".");
        } catch (Exception e) {
            flashError(request.getSession(), e.getMessage());
        }
        response.sendRedirect(request.getContextPath() + "/records");
    }
}
