package com.hospital.dao;

import com.hospital.model.Appointment;
import com.hospital.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AppointmentDAO {

    public int create(Appointment appointment) throws SQLException {
        String sql = """
            INSERT INTO appointments (patient_id, doctor_id, appointment_date, appointment_time, status, reason, notes)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, appointment.getPatientId());
            ps.setInt(2, appointment.getDoctorId());
            ps.setDate(3, Date.valueOf(appointment.getAppointmentDate()));
            ps.setTime(4, Time.valueOf(appointment.getAppointmentTime()));
            ps.setString(5, appointment.getStatus() != null ? appointment.getStatus().name() : Appointment.Status.SCHEDULED.name());
            ps.setString(6, appointment.getReason());
            ps.setString(7, appointment.getNotes());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Failed to create appointment");
    }

    public List<Appointment> findAll() throws SQLException {
        return queryWithJoin("ORDER BY a.appointment_date DESC, a.appointment_time DESC");
    }

    public List<Appointment> findByDoctor(int doctorId) throws SQLException {
        return queryWithJoin("WHERE a.doctor_id = ? ORDER BY a.appointment_date, a.appointment_time", doctorId);
    }

    public List<Appointment> findByPatient(int patientId) throws SQLException {
        return queryWithJoin("WHERE a.patient_id = ? ORDER BY a.appointment_date DESC", patientId);
    }

    public Optional<Appointment> findById(int appointmentId) throws SQLException {
        List<Appointment> results = queryWithJoin("WHERE a.appointment_id = ?", appointmentId);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    public boolean updateStatus(int appointmentId, Appointment.Status status) throws SQLException {
        String sql = "UPDATE appointments SET status = ? WHERE appointment_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setInt(2, appointmentId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean isSlotAvailable(int doctorId, Date date, Time time) throws SQLException {
        String sql = """
            SELECT COUNT(*) FROM appointments
            WHERE doctor_id = ? AND appointment_date = ? AND appointment_time = ?
            AND status NOT IN ('CANCELLED')
            """;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, doctorId);
            ps.setDate(2, date);
            ps.setTime(3, time);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) == 0;
            }
        }
    }

    private List<Appointment> queryWithJoin(String whereClause, Object... params) throws SQLException {
        String sql = """
            SELECT a.*, CONCAT(p.first_name, ' ', p.last_name) AS patient_name,
                   COALESCE(u.full_name, 'Unknown') AS doctor_name
            FROM appointments a
            JOIN patients p ON a.patient_id = p.patient_id
            JOIN doctors d ON a.doctor_id = d.doctor_id
            LEFT JOIN users u ON d.user_id = u.user_id
            """ + whereClause;

        List<Appointment> appointments = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    appointments.add(mapRow(rs));
                }
            }
        }
        return appointments;
    }

    private Appointment mapRow(ResultSet rs) throws SQLException {
        Appointment appointment = new Appointment();
        appointment.setAppointmentId(rs.getInt("appointment_id"));
        appointment.setPatientId(rs.getInt("patient_id"));
        appointment.setDoctorId(rs.getInt("doctor_id"));
        appointment.setAppointmentDate(rs.getDate("appointment_date").toLocalDate());
        appointment.setAppointmentTime(rs.getTime("appointment_time").toLocalTime());
        appointment.setStatus(Appointment.Status.valueOf(rs.getString("status")));
        appointment.setReason(rs.getString("reason"));
        appointment.setNotes(rs.getString("notes"));
        Timestamp created = rs.getTimestamp("created_at");
        if (created != null) {
            appointment.setCreatedAt(created.toLocalDateTime());
        }
        appointment.setPatientName(rs.getString("patient_name"));
        appointment.setDoctorName(rs.getString("doctor_name"));
        return appointment;
    }
}
