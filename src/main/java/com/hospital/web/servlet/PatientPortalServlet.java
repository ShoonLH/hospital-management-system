package com.hospital.web.servlet;

import com.hospital.model.*;
import com.hospital.web.BaseServlet;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.thymeleaf.context.Context;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@WebServlet("/patient/portal")
public class PatientPortalServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        requireLogin(request, response);
        if (response.isCommitted()) return;

        User user = currentUser(request);
        if (user == null || user.getRole() != User.Role.PATIENT) {
            response.sendRedirect(request.getContextPath() + "/dashboard");
            return;
        }

        Context context = baseContext(request, "Patient Portal", "patient_portal");

        try {
            Patient patient = service().getPatientByUserId(user.getUserId());
            context.setVariable("patient", patient);

            // Doctors list (with optional query filter)
            List<Doctor> allDoctors = service().getAllDoctors();
            String docQuery = param(request, "doctorSearch").toLowerCase();
            List<Doctor> doctors = allDoctors;
            if (!docQuery.isEmpty()) {
                doctors = allDoctors.stream()
                        .filter(d -> (d.getFullName() != null && d.getFullName().toLowerCase().contains(docQuery))
                                || (d.getSpecialization() != null && d.getSpecialization().toLowerCase().contains(docQuery))
                                || (d.getDepartment() != null && d.getDepartment().toLowerCase().contains(docQuery)))
                        .collect(Collectors.toList());
            }
            context.setVariable("doctors", doctors);
            context.setVariable("allDoctors", allDoctors);
            context.setVariable("doctorSearch", docQuery);

            // Patient appointments
            List<Appointment> appointments = service().getAppointmentsByPatient(patient.getPatientId());
            context.setVariable("appointments", appointments);

            // Upcoming appointments
            LocalDate today = LocalDate.now();
            List<Appointment> upcomingAppointments = appointments.stream()
                    .filter(a -> a.getStatus() == Appointment.Status.SCHEDULED && !a.getAppointmentDate().isBefore(today))
                    .sorted((a1, a2) -> {
                        int dateCmp = a1.getAppointmentDate().compareTo(a2.getAppointmentDate());
                        return dateCmp != 0 ? dateCmp : a1.getAppointmentTime().compareTo(a2.getAppointmentTime());
                    })
                    .collect(Collectors.toList());
            context.setVariable("upcomingAppointments", upcomingAppointments);

            // Medical records & Bills
            List<MedicalRecord> medicalRecords = service().getMedicalRecordsByPatient(patient.getPatientId());
            context.setVariable("medicalRecords", medicalRecords);

            List<Bill> bills = service().getBillsByPatient(patient.getPatientId());
            context.setVariable("bills", bills);

            long pendingBillsCount = bills.stream().filter(b -> b.getStatus() == Bill.Status.PENDING).count();
            context.setVariable("pendingBillsCount", pendingBillsCount);

            // Genders for edit profile form
            context.setVariable("genders", Patient.Gender.values());

            // Selected tab and doctor preselection
            String tab = param(request, "tab");
            context.setVariable("activeTab", tab.isEmpty() ? "overview" : tab);

            String selectDoctor = param(request, "selectDoctor");
            context.setVariable("selectedDoctorId", selectDoctor);

        } catch (Exception e) {
            context.setVariable("error", e.getMessage());
            context.setVariable("patient", null);
            context.setVariable("doctors", Collections.emptyList());
            context.setVariable("allDoctors", Collections.emptyList());
            context.setVariable("appointments", Collections.emptyList());
            context.setVariable("upcomingAppointments", Collections.emptyList());
            context.setVariable("medicalRecords", Collections.emptyList());
            context.setVariable("bills", Collections.emptyList());
            context.setVariable("genders", Patient.Gender.values());
            context.setVariable("activeTab", "overview");
        }

        render(response, "patient_portal", context);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        requireLogin(request, response);
        if (response.isCommitted()) return;

        User user = currentUser(request);
        if (user == null || user.getRole() != User.Role.PATIENT) {
            response.sendRedirect(request.getContextPath() + "/dashboard");
            return;
        }

        String action = param(request, "action");
        String redirectTab = "overview";

        try {
            Patient patient = service().getPatientByUserId(user.getUserId());
            if (patient == null) {
                throw new IllegalStateException("No patient profile found for this user.");
            }

            if ("updateProfile".equals(action)) {
                redirectTab = "overview";
                String firstName = param(request, "firstName");
                String lastName = param(request, "lastName");
                String dobStr = param(request, "dateOfBirth");
                String genderStr = param(request, "gender");
                String bloodGroup = param(request, "bloodGroup");
                String phone = param(request, "phone");
                String email = param(request, "email");
                String address = param(request, "address");
                String emergencyContact = param(request, "emergencyContact");

                if (firstName.isEmpty() || lastName.isEmpty() || dobStr.isEmpty() || phone.isEmpty()) {
                    throw new IllegalArgumentException("First name, last name, date of birth, and phone number are required.");
                }

                patient.setFirstName(firstName);
                patient.setLastName(lastName);
                patient.setDateOfBirth(LocalDate.parse(dobStr));
                patient.setGender(Patient.Gender.valueOf(genderStr.toUpperCase()));
                patient.setBloodGroup(bloodGroup);
                patient.setPhone(phone);
                patient.setEmail(email);
                patient.setAddress(address);
                patient.setEmergencyContact(emergencyContact);

                service().updatePatient(patient);

                // Update user account details and active session
                service().updateUserProfile(user.getUserId(), patient.getFullName(), email, phone);
                user.setFullName(patient.getFullName());
                user.setEmail(email);
                user.setPhone(phone);
                request.getSession().setAttribute("user", user);

                flash(request.getSession(), "Your profile information has been updated successfully.");

            } else if ("book".equals(action)) {
                redirectTab = "appointments";
                String doctorIdStr = param(request, "doctorId");
                String dateStr = param(request, "appointmentDate");
                String timeStr = param(request, "appointmentTime");
                String reason = param(request, "reason");

                if (doctorIdStr.isEmpty() || dateStr.isEmpty() || timeStr.isEmpty()) {
                    throw new IllegalArgumentException("Doctor, date, and time are required to book an appointment.");
                }

                int doctorId = Integer.parseInt(doctorIdStr);
                LocalDate date = LocalDate.parse(dateStr);
                LocalTime time = LocalTime.parse(timeStr);

                if (date.isBefore(LocalDate.now())) {
                    throw new IllegalArgumentException("Appointment date cannot be in the past.");
                }

                Appointment appt = new Appointment();
                appt.setPatientId(patient.getPatientId());
                appt.setDoctorId(doctorId);
                appt.setAppointmentDate(date);
                appt.setAppointmentTime(time);
                appt.setReason(reason);
                appt.setStatus(Appointment.Status.SCHEDULED);

                int appointmentId = service().scheduleAppointment(appt);
                Doctor doctor = service().getDoctor(doctorId);
                String docName = (doctor != null && doctor.getFullName() != null) ? "Dr. " + doctor.getFullName() : "Doctor";
                flash(request.getSession(), "Appointment booked successfully with " + docName + " for " + date + " at " + time + " (ID #" + appointmentId + ").");

            } else if ("cancel".equals(action)) {
                redirectTab = "appointments";
                int appointmentId = Integer.parseInt(param(request, "appointmentId"));

                // Verify appointment ownership
                List<Appointment> patientAppts = service().getAppointmentsByPatient(patient.getPatientId());
                boolean ownsAppt = patientAppts.stream().anyMatch(a -> a.getAppointmentId() == appointmentId);
                if (!ownsAppt) {
                    throw new SecurityException("You are not authorized to cancel this appointment.");
                }

                service().updateAppointmentStatus(appointmentId, Appointment.Status.CANCELLED);
                flash(request.getSession(), "Appointment #" + appointmentId + " has been cancelled.");

            } else if ("pay".equals(action)) {
                redirectTab = "billing";
                int billId = Integer.parseInt(param(request, "billId"));
                String paymentMethod = param(request, "paymentMethod");
                if (paymentMethod.isEmpty()) {
                    paymentMethod = "ONLINE_CARD";
                }

                // Verify bill ownership
                List<Bill> patientBills = service().getBillsByPatient(patient.getPatientId());
                boolean ownsBill = patientBills.stream().anyMatch(b -> b.getBillId() == billId);
                if (!ownsBill) {
                    throw new SecurityException("You are not authorized to pay this bill.");
                }

                service().payBill(billId, paymentMethod);
                flash(request.getSession(), "Bill #" + billId + " paid successfully via " + paymentMethod + ".");
            }
        } catch (Exception e) {
            flashError(request.getSession(), e.getMessage());
        }

        response.sendRedirect(request.getContextPath() + "/patient/portal?tab=" + redirectTab);
    }
}
