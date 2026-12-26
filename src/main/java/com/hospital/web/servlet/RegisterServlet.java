package com.hospital.web.servlet;

import com.hospital.model.Patient;
import com.hospital.model.User;
import com.hospital.web.BaseServlet;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.thymeleaf.context.Context;

import java.io.IOException;
import java.time.LocalDate;

@WebServlet("/register")
public class RegisterServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        User user = currentUser(request);
        if (user != null) {
            if (user.getRole() == User.Role.PATIENT) {
                response.sendRedirect(request.getContextPath() + "/patient/portal");
            } else if (user.getRole() == User.Role.DOCTOR) {
                response.sendRedirect(request.getContextPath() + "/doctor/portal");
            } else {
                response.sendRedirect(request.getContextPath() + "/dashboard");
            }
            return;
        }

        Context context = new Context();
        context.setVariable("contextPath", request.getContextPath());
        context.setVariable("genders", Patient.Gender.values());
        render(response, "register", context);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String username = param(request, "username");
        String password = param(request, "password");
        String firstName = param(request, "firstName");
        String lastName = param(request, "lastName");
        String dobStr = param(request, "dateOfBirth");
        String genderStr = param(request, "gender");
        String bloodGroup = param(request, "bloodGroup");
        String phone = param(request, "phone");
        String email = param(request, "email");
        String address = param(request, "address");
        String emergencyContact = param(request, "emergencyContact");

        try {
            if (username.isEmpty() || password.isEmpty() || firstName.isEmpty() || lastName.isEmpty() || dobStr.isEmpty() || phone.isEmpty()) {
                throw new IllegalArgumentException("Please fill in all required fields.");
            }

            Patient patient = new Patient();
            patient.setFirstName(firstName);
            patient.setLastName(lastName);
            patient.setDateOfBirth(LocalDate.parse(dobStr));
            patient.setGender(Patient.Gender.valueOf(genderStr.toUpperCase()));
            patient.setBloodGroup(bloodGroup);
            patient.setPhone(phone);
            patient.setEmail(email);
            patient.setAddress(address);
            patient.setEmergencyContact(emergencyContact);

            service().registerPatient(username, password, patient);

            // Automatically authenticate newly registered patient
            User authenticatedUser = service().login(username, password);
            HttpSession session = request.getSession(true);
            request.changeSessionId();
            session.setAttribute("user", authenticatedUser);
            flash(session, "Welcome to SweetieHome Hospital, " + firstName + "! Your patient account has been created.");
            response.sendRedirect(request.getContextPath() + "/patient/portal");

        } catch (Exception e) {
            Context context = new Context();
            context.setVariable("contextPath", request.getContextPath());
            context.setVariable("error", e.getMessage());
            context.setVariable("username", username);
            context.setVariable("firstName", firstName);
            context.setVariable("lastName", lastName);
            context.setVariable("dateOfBirth", dobStr);
            context.setVariable("gender", genderStr);
            context.setVariable("bloodGroup", bloodGroup);
            context.setVariable("phone", phone);
            context.setVariable("email", email);
            context.setVariable("address", address);
            context.setVariable("emergencyContact", emergencyContact);
            context.setVariable("genders", Patient.Gender.values());
            render(response, "register", context);
        }
    }
}
