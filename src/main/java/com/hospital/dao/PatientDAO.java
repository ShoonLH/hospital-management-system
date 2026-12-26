package com.hospital.dao;

import com.hospital.model.Patient;
import com.hospital.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PatientDAO {

    public int create(Patient patient) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            return create(conn, patient);
        }
    }

    public int create(Connection conn, Patient patient) throws SQLException {
        String sql = """
            INSERT INTO patients (user_id, first_name, last_name, date_of_birth, gender, blood_group,
                                  phone, email, address, emergency_contact)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            if (patient.getUserId() != null) {
                ps.setInt(1, patient.getUserId());
            } else {
                ps.setNull(1, Types.INTEGER);
            }
            ps.setString(2, patient.getFirstName());
            ps.setString(3, patient.getLastName());
            ps.setDate(4, Date.valueOf(patient.getDateOfBirth()));
            ps.setString(5, patient.getGender().name());
            ps.setString(6, patient.getBloodGroup());
            ps.setString(7, patient.getPhone());
            ps.setString(8, patient.getEmail());
            ps.setString(9, patient.getAddress());
            ps.setString(10, patient.getEmergencyContact());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Failed to create patient");
    }

    public List<Patient> findAll() throws SQLException {
        String sql = "SELECT * FROM patients ORDER BY patient_id";
        List<Patient> patients = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                patients.add(mapRow(rs));
            }
        }
        return patients;
    }

    public Optional<Patient> findById(int patientId) throws SQLException {
        String sql = "SELECT * FROM patients WHERE patient_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, patientId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    public Optional<Patient> findByUserId(int userId) throws SQLException {
        String sql = "SELECT * FROM patients WHERE user_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    public List<Patient> searchByName(String query) throws SQLException {
        String sql = """
            SELECT * FROM patients
            WHERE first_name LIKE ? OR last_name LIKE ? OR phone LIKE ?
            ORDER BY patient_id
            """;
        String pattern = "%" + query + "%";
        List<Patient> patients = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    patients.add(mapRow(rs));
                }
            }
        }
        return patients;
    }

    public boolean update(Patient patient) throws SQLException {
        String sql = """
            UPDATE patients SET user_id=?, first_name=?, last_name=?, date_of_birth=?, gender=?,
                                blood_group=?, phone=?, email=?, address=?, emergency_contact=?
            WHERE patient_id=?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (patient.getUserId() != null) {
                ps.setInt(1, patient.getUserId());
            } else {
                ps.setNull(1, Types.INTEGER);
            }
            ps.setString(2, patient.getFirstName());
            ps.setString(3, patient.getLastName());
            ps.setDate(4, Date.valueOf(patient.getDateOfBirth()));
            ps.setString(5, patient.getGender().name());
            ps.setString(6, patient.getBloodGroup());
            ps.setString(7, patient.getPhone());
            ps.setString(8, patient.getEmail());
            ps.setString(9, patient.getAddress());
            ps.setString(10, patient.getEmergencyContact());
            ps.setInt(11, patient.getPatientId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int patientId) throws SQLException {
        String sql = "DELETE FROM patients WHERE patient_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, patientId);
            return ps.executeUpdate() > 0;
        }
    }

    private Patient mapRow(ResultSet rs) throws SQLException {
        Patient patient = new Patient();
        patient.setPatientId(rs.getInt("patient_id"));
        int userId = rs.getInt("user_id");
        patient.setUserId(rs.wasNull() ? null : userId);
        patient.setFirstName(rs.getString("first_name"));
        patient.setLastName(rs.getString("last_name"));
        patient.setDateOfBirth(rs.getDate("date_of_birth").toLocalDate());
        patient.setGender(Patient.Gender.valueOf(rs.getString("gender")));
        patient.setBloodGroup(rs.getString("blood_group"));
        patient.setPhone(rs.getString("phone"));
        patient.setEmail(rs.getString("email"));
        patient.setAddress(rs.getString("address"));
        patient.setEmergencyContact(rs.getString("emergency_contact"));
        Timestamp registered = rs.getTimestamp("registered_at");
        if (registered != null) {
            patient.setRegisteredAt(registered.toLocalDateTime());
        }
        return patient;
    }
}
