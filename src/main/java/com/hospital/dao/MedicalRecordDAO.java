package com.hospital.dao;

import com.hospital.model.MedicalRecord;
import com.hospital.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MedicalRecordDAO {

    public int create(MedicalRecord record) throws SQLException {
        String sql = """
            INSERT INTO medical_records (patient_id, doctor_id, appointment_id, diagnosis,
                                         symptoms, prescription, lab_results, visit_date)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, record.getPatientId());
            ps.setInt(2, record.getDoctorId());
            if (record.getAppointmentId() != null) {
                ps.setInt(3, record.getAppointmentId());
            } else {
                ps.setNull(3, Types.INTEGER);
            }
            ps.setString(4, record.getDiagnosis());
            ps.setString(5, record.getSymptoms());
            ps.setString(6, record.getPrescription());
            ps.setString(7, record.getLabResults());
            ps.setDate(8, Date.valueOf(record.getVisitDate()));
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Failed to create medical record");
    }

    public List<MedicalRecord> findAll() throws SQLException {
        return queryWithJoin("ORDER BY mr.visit_date DESC");
    }

    public List<MedicalRecord> findByPatient(int patientId) throws SQLException {
        return queryWithJoin("WHERE mr.patient_id = ? ORDER BY mr.visit_date DESC", patientId);
    }

    public Optional<MedicalRecord> findById(int recordId) throws SQLException {
        List<MedicalRecord> results = queryWithJoin("WHERE mr.record_id = ?", recordId);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    private List<MedicalRecord> queryWithJoin(String whereClause, Object... params) throws SQLException {
        String sql = """
            SELECT mr.*, CONCAT(p.first_name, ' ', p.last_name) AS patient_name,
                   COALESCE(u.full_name, 'Unknown') AS doctor_name
            FROM medical_records mr
            JOIN patients p ON mr.patient_id = p.patient_id
            JOIN doctors d ON mr.doctor_id = d.doctor_id
            LEFT JOIN users u ON d.user_id = u.user_id
            """ + whereClause;

        List<MedicalRecord> records = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    records.add(mapRow(rs));
                }
            }
        }
        return records;
    }

    private MedicalRecord mapRow(ResultSet rs) throws SQLException {
        MedicalRecord record = new MedicalRecord();
        record.setRecordId(rs.getInt("record_id"));
        record.setPatientId(rs.getInt("patient_id"));
        record.setDoctorId(rs.getInt("doctor_id"));
        int apptId = rs.getInt("appointment_id");
        record.setAppointmentId(rs.wasNull() ? null : apptId);
        record.setDiagnosis(rs.getString("diagnosis"));
        record.setSymptoms(rs.getString("symptoms"));
        record.setPrescription(rs.getString("prescription"));
        record.setLabResults(rs.getString("lab_results"));
        record.setVisitDate(rs.getDate("visit_date").toLocalDate());
        Timestamp created = rs.getTimestamp("created_at");
        if (created != null) {
            record.setCreatedAt(created.toLocalDateTime());
        }
        record.setPatientName(rs.getString("patient_name"));
        record.setDoctorName(rs.getString("doctor_name"));
        return record;
    }
}
