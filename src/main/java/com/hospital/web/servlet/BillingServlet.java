package com.hospital.web.servlet;

import com.hospital.model.Bill;
import com.hospital.model.User;
import com.hospital.web.BaseServlet;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.thymeleaf.context.Context;

import java.io.IOException;
import java.math.BigDecimal;

@WebServlet("/billing")
public class BillingServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        requireLogin(request, response);
        User user = currentUser(request);
        if (user != null && user.getRole() == User.Role.PATIENT) {
            response.sendRedirect(request.getContextPath() + "/patient/portal?tab=billing");
            return;
        } else if (user != null && user.getRole() == User.Role.DOCTOR) {
            response.sendRedirect(request.getContextPath() + "/doctor/portal");
            return;
        }

        Context context = baseContext(request, "Billing", "billing");
        try {
            context.setVariable("bills", service().getAllBills());
            context.setVariable("patients", service().getAllPatients());
        } catch (Exception e) {
            context.setVariable("error", e.getMessage());
            context.setVariable("bills", java.util.Collections.emptyList());
            context.setVariable("patients", java.util.Collections.emptyList());
        }
        render(response, "billing", context);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        requireLogin(request, response);
        if (response.isCommitted()) return;

        String action = param(request, "action");
        try {
            if ("create".equals(action)) {
                Bill bill = new Bill();
                bill.setPatientId(Integer.parseInt(param(request, "patientId")));
                String apptId = param(request, "appointmentId");
                if (!apptId.isEmpty()) {
                    bill.setAppointmentId(Integer.parseInt(apptId));
                }
                bill.setAmount(new BigDecimal(param(request, "amount")));
                bill.setTax(new BigDecimal(param(request, "tax")));
                bill.setTotal(bill.getAmount().add(bill.getTax()));
                bill.setStatus(Bill.Status.PENDING);
                int id = service().createBill(bill);
                flash(request.getSession(), "Bill #" + id + " created.");
            } else if ("pay".equals(action)) {
                int id = Integer.parseInt(param(request, "billId"));
                String method = param(request, "paymentMethod");
                service().payBill(id, method);
                flash(request.getSession(), "Payment recorded for bill #" + id + ".");
            }
        } catch (Exception e) {
            flashError(request.getSession(), e.getMessage());
        }
        response.sendRedirect(request.getContextPath() + "/billing");
    }
}
