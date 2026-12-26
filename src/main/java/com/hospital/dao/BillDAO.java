package com.hospital.dao;

import com.hospital.model.Bill;
import com.hospital.util.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BillDAO {

    public int create(Bill bill) throws SQLException {
        String sql = """
            INSERT INTO bills (patient_id, appointment_id, amount, tax, total, status, payment_method)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, bill.getPatientId());
            if (bill.getAppointmentId() != null) {
                ps.setInt(2, bill.getAppointmentId());
            } else {
                ps.setNull(2, Types.INTEGER);
            }
            ps.setBigDecimal(3, bill.getAmount());
            ps.setBigDecimal(4, bill.getTax() != null ? bill.getTax() : BigDecimal.ZERO);
            ps.setBigDecimal(5, bill.getTotal());
            ps.setString(6, bill.getStatus() != null ? bill.getStatus().name() : Bill.Status.PENDING.name());
            ps.setString(7, bill.getPaymentMethod());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Failed to create bill");
    }

    public List<Bill> findAll() throws SQLException {
        return queryWithJoin("ORDER BY b.issued_at DESC");
    }

    public List<Bill> findByPatient(int patientId) throws SQLException {
        return queryWithJoin("WHERE b.patient_id = ? ORDER BY b.issued_at DESC", patientId);
    }

    public Optional<Bill> findById(int billId) throws SQLException {
        List<Bill> results = queryWithJoin("WHERE b.bill_id = ?", billId);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    public Optional<Bill> findByAppointmentId(int appointmentId) throws SQLException {
        List<Bill> results = queryWithJoin("WHERE b.appointment_id = ?", appointmentId);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    public boolean markPaid(int billId, String paymentMethod) throws SQLException {
        String sql = "UPDATE bills SET status = 'PAID', payment_method = ?, paid_at = CURRENT_TIMESTAMP WHERE bill_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, paymentMethod);
            ps.setInt(2, billId);
            return ps.executeUpdate() > 0;
        }
    }

    private List<Bill> queryWithJoin(String whereClause, Object... params) throws SQLException {
        String sql = """
            SELECT b.*, CONCAT(p.first_name, ' ', p.last_name) AS patient_name
            FROM bills b
            JOIN patients p ON b.patient_id = p.patient_id
            """ + whereClause;

        List<Bill> bills = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    bills.add(mapRow(rs));
                }
            }
        }
        return bills;
    }

    private Bill mapRow(ResultSet rs) throws SQLException {
        Bill bill = new Bill();
        bill.setBillId(rs.getInt("bill_id"));
        bill.setPatientId(rs.getInt("patient_id"));
        int apptId = rs.getInt("appointment_id");
        bill.setAppointmentId(rs.wasNull() ? null : apptId);
        bill.setAmount(rs.getBigDecimal("amount"));
        bill.setTax(rs.getBigDecimal("tax"));
        bill.setTotal(rs.getBigDecimal("total"));
        bill.setStatus(Bill.Status.valueOf(rs.getString("status")));
        bill.setPaymentMethod(rs.getString("payment_method"));
        Timestamp issued = rs.getTimestamp("issued_at");
        if (issued != null) {
            bill.setIssuedAt(issued.toLocalDateTime());
        }
        Timestamp paid = rs.getTimestamp("paid_at");
        if (paid != null) {
            bill.setPaidAt(paid.toLocalDateTime());
        }
        bill.setPatientName(rs.getString("patient_name"));
        return bill;
    }
}
