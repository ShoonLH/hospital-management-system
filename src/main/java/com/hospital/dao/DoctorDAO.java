package com.hospital.dao;

import com.hospital.model.Doctor;
import com.hospital.util.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class DoctorDAO {

    public int create(Doctor doctor) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            return create(conn, doctor);
        }
    }

    public int create(Connection conn, Doctor doctor) throws SQLException {
        String sql = "INSERT INTO doctors (user_id, specialization, license_number, department, consultation_fee) " +
                     "VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            if (doctor.getUserId() != null) {
                ps.setInt(1, doctor.getUserId());
            } else {
                ps.setNull(1, Types.INTEGER);
            }
            ps.setString(2, doctor.getSpecialization());
            ps.setString(3, doctor.getLicenseNumber());
            ps.setString(4, doctor.getDepartment());
            ps.setBigDecimal(5, doctor.getConsultationFee() != null ? doctor.getConsultationFee() : BigDecimal.ZERO);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Failed to create doctor");
    }

    public List<Doctor> findAll() throws SQLException {
        String sql = """
            SELECT d.doctor_id, d.user_id, d.specialization, d.license_number,
                   d.department, d.consultation_fee, u.full_name
            FROM doctors d
            LEFT JOIN users u ON d.user_id = u.user_id
            ORDER BY d.doctor_id
            """;

        List<Doctor> doctors = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                doctors.add(mapRow(rs));
            }
        }
        return doctors;
    }

    public Optional<Doctor> findById(int doctorId) throws SQLException {
        String sql = """
            SELECT d.doctor_id, d.user_id, d.specialization, d.license_number,
                   d.department, d.consultation_fee, u.full_name
            FROM doctors d
            LEFT JOIN users u ON d.user_id = u.user_id
            WHERE d.doctor_id = ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, doctorId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    public Optional<Doctor> findByUserId(int userId) throws SQLException {
        String sql = """
            SELECT d.doctor_id, d.user_id, d.specialization, d.license_number,
                   d.department, d.consultation_fee, u.full_name
            FROM doctors d
            LEFT JOIN users u ON d.user_id = u.user_id
            WHERE d.user_id = ?
            """;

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

    public boolean update(Doctor doctor) throws SQLException {
        String sql = "UPDATE doctors SET user_id=?, specialization=?, license_number=?, department=?, consultation_fee=? " +
                     "WHERE doctor_id=?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (doctor.getUserId() != null) {
                ps.setInt(1, doctor.getUserId());
            } else {
                ps.setNull(1, Types.INTEGER);
            }
            ps.setString(2, doctor.getSpecialization());
            ps.setString(3, doctor.getLicenseNumber());
            ps.setString(4, doctor.getDepartment());
            ps.setBigDecimal(5, doctor.getConsultationFee());
            ps.setInt(6, doctor.getDoctorId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int doctorId) throws SQLException {
        String sql = "DELETE FROM doctors WHERE doctor_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, doctorId);
            return ps.executeUpdate() > 0;
        }
    }

    private Doctor mapRow(ResultSet rs) throws SQLException {
        Doctor doctor = new Doctor();
        doctor.setDoctorId(rs.getInt("doctor_id"));
        int userId = rs.getInt("user_id");
        doctor.setUserId(rs.wasNull() ? null : userId);
        doctor.setSpecialization(rs.getString("specialization"));
        doctor.setLicenseNumber(rs.getString("license_number"));
        doctor.setDepartment(rs.getString("department"));
        doctor.setConsultationFee(rs.getBigDecimal("consultation_fee"));
        doctor.setFullName(rs.getString("full_name"));
        return doctor;
    }
}
