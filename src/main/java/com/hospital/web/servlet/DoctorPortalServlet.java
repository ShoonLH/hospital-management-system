package com.hospital.web.servlet;

import com.hospital.model.*;
import com.hospital.web.BaseServlet;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.thymeleaf.context.Context;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/doctor/portal")
public class DoctorPortalServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        requireLogin(request, response);
        if (response.isCommitted()) return;

        User user = currentUser(request);

        // Only DOCTOR role may access this portal
        if (user == null || user.getRole() != User.Role.DOCTOR) {
            response.sendRedirect(request.getContextPath() + "/dashboard");
            return;
        }

        Context context = baseContext(request, "Doctor Portal", "doctor_portal");

        try {
            // Look up this user's doctor profile
            Doctor doctor = service().getDoctorByUserId(user.getUserId());
            context.setVariable("doctor", doctor);

            if (doctor != null) {
                // Fetch this doctor's appointments
                List<Appointment> appointments = service().getAppointmentsByDoctor(doctor.getDoctorId());
                context.setVariable("appointments", appointments);

                // Derive a deduplicated list of patients from appointments
                Map<Integer, Patient> patientMap = new LinkedHashMap<>();
                for (Appointment appt : appointments) {
                    if (!patientMap.containsKey(appt.getPatientId())) {
                        try {
                            Patient p = service().getPatient(appt.getPatientId());
                            if (p != null) {
                                patientMap.put(appt.getPatientId(), p);
                            }
                        } catch (Exception ignored) {
                            // patient may have been deleted
                        }
                    }
                }
                List<Patient> patients = new ArrayList<>(patientMap.values());
                context.setVariable("patients", patients);
                context.setVariable("statuses", Appointment.Status.values());

                // Read tab parameter (default to appointments)
                String tab = param(request, "tab");
                if (tab.isEmpty()) {
                    tab = "appointments";
                }
                context.setVariable("activeTab", tab);

                // Medical history section
                String selectPatientStr = param(request, "selectPatient");
                if (!selectPatientStr.isEmpty()) {
                    int patientId = Integer.parseInt(selectPatientStr);
                    if (!patientMap.containsKey(patientId)) { response.sendError(403); return; }
                    Patient selectedPatient = service().getPatient(patientId);
                    List<MedicalRecord> selectedPatientRecords = service().getMedicalRecordsByPatient(patientId);
                    context.setVariable("selectedPatient", selectedPatient);
                    context.setVariable("selectedPatientRecords", selectedPatientRecords);
                    context.setVariable("selectedPatientId", patientId);
                }

                // New medical record pre-selection
                String selectApptStr = param(request, "selectAppointment");
                if (!selectApptStr.isEmpty()) {
                    int selectApptId = Integer.parseInt(selectApptStr);
                    context.setVariable("selectedAppointmentId", selectApptId);
                    // Also determine the preselected patient
                    Appointment selectAppt = appointments.stream()
                            .filter(a -> a.getAppointmentId() == selectApptId)
                            .findFirst()
                            .orElse(null);
                    if (selectAppt != null) {
                        context.setVariable("selectedPatientId", selectAppt.getPatientId());
                    }
                }
            } else {
                context.setVariable("appointments", Collections.emptyList());
                context.setVariable("patients", Collections.emptyList());
                context.setVariable("activeTab", "appointments");
            }

        } catch (Exception e) {
            context.setVariable("error", e.getMessage());
            context.setVariable("appointments", Collections.emptyList());
            context.setVariable("patients", Collections.emptyList());
            context.setVariable("activeTab", "appointments");
        }

        render(response, "doctor_portal", context);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        requireLogin(request, response);
        if (response.isCommitted()) return;

        User user = currentUser(request);
        if (user == null || user.getRole() != User.Role.DOCTOR) {
            response.sendRedirect(request.getContextPath() + "/dashboard");
            return;
        }

        String action = param(request, "action");
        String redirectTab = "appointments";

        try {
            Doctor doctor = service().getDoctorByUserId(user.getUserId());
            if (doctor == null) {
                throw new IllegalStateException("Your account is not yet linked to a doctor profile.");
            }

            if ("status".equals(action)) {
                int id = Integer.parseInt(param(request, "appointmentId"));
                Appointment.Status status = Appointment.Status.valueOf(param(request, "status").toUpperCase());
                if (service().getAppointmentsByDoctor(doctor.getDoctorId()).stream().noneMatch(a -> a.getAppointmentId() == id)) { response.sendError(403); return; }
                service().updateAppointmentStatus(id, status);
                flash(request.getSession(), "Appointment status updated.");
                redirectTab = "appointments";

            } else if ("addRecord".equals(action)) {
                String patientIdStr = param(request, "patientId");
                String apptIdStr = param(request, "appointmentId");
                String visitDateStr = param(request, "visitDate");
                String symptoms = param(request, "symptoms");
                String diagnosis = param(request, "diagnosis");
                String prescription = param(request, "prescription");
                String labResults = param(request, "labResults");

                if (patientIdStr.isEmpty() || diagnosis.isEmpty()) {
                    throw new IllegalArgumentException("Patient and Diagnosis are required fields.");
                }

                int patientId = Integer.parseInt(patientIdStr);
                if (service().getAppointmentsByDoctor(doctor.getDoctorId()).stream().noneMatch(a -> a.getPatientId() == patientId)) { response.sendError(403); return; }
                MedicalRecord record = new MedicalRecord();
                record.setPatientId(patientId);
                record.setDoctorId(doctor.getDoctorId());

                if (!apptIdStr.isEmpty() && !"-1".equals(apptIdStr) && !"0".equals(apptIdStr)) {
                    int appointmentId = Integer.parseInt(apptIdStr);
                    if (service().getAppointmentsByDoctor(doctor.getDoctorId()).stream().noneMatch(a -> a.getPatientId() == patientId && a.getAppointmentId() == appointmentId)) { response.sendError(403); return; }
                    record.setAppointmentId(appointmentId);
                }

                record.setVisitDate(visitDateStr.isEmpty() ? LocalDate.now() : LocalDate.parse(visitDateStr));
                record.setSymptoms(symptoms);
                record.setDiagnosis(diagnosis);
                record.setPrescription(prescription);
                record.setLabResults(labResults);

                int recordId = service().addMedicalRecord(record);

                // If linked to an appointment, mark appointment as COMPLETED (which automatically generates the bill)
                String successMsg = "Medical record created successfully (ID #" + recordId + ").";
                if (record.getAppointmentId() != null) {
                    service().updateAppointmentStatus(record.getAppointmentId(), Appointment.Status.COMPLETED);
                    successMsg += " Appointment marked as COMPLETED and billing statement generated.";
                    redirectTab = "appointments";
                } else {
                    redirectTab = "history";
                }

                flash(request.getSession(), successMsg);
            }
        } catch (Exception e) {
            flashError(request.getSession(), e.getMessage());
        }
        response.sendRedirect(request.getContextPath() + "/doctor/portal?tab=" + redirectTab);
    }
}
