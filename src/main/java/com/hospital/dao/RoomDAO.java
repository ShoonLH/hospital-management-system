package com.hospital.dao;

import com.hospital.model.Room;
import com.hospital.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RoomDAO {

    public int create(Room room) throws SQLException {
        String sql = "INSERT INTO rooms (room_number, room_type, daily_rate, status) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, room.getRoomNumber());
            ps.setString(2, room.getRoomType().name());
            ps.setBigDecimal(3, room.getDailyRate());
            ps.setString(4, room.getStatus() != null ? room.getStatus().name() : Room.Status.AVAILABLE.name());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Failed to create room");
    }

    public List<Room> findAll() throws SQLException {
        String sql = "SELECT r.room_id, r.room_number, r.room_type, r.daily_rate, r.status, r.patient_id, r.allocated_at, " +
                     "CONCAT(p.first_name, ' ', p.last_name) AS patient_name " +
                     "FROM rooms r " +
                     "LEFT JOIN patients p ON r.patient_id = p.patient_id " +
                     "ORDER BY r.room_number";
        List<Room> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public Optional<Room> findById(int roomId) throws SQLException {
        String sql = "SELECT r.room_id, r.room_number, r.room_type, r.daily_rate, r.status, r.patient_id, r.allocated_at, " +
                     "CONCAT(p.first_name, ' ', p.last_name) AS patient_name " +
                     "FROM rooms r " +
                     "LEFT JOIN patients p ON r.patient_id = p.patient_id " +
                     "WHERE r.room_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, roomId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    public boolean allocateRoom(int roomId, int patientId) throws SQLException {
        String sql = "UPDATE rooms SET status = 'OCCUPIED', patient_id = ?, allocated_at = NOW() WHERE room_id = ? AND status = 'AVAILABLE'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, patientId);
            ps.setInt(2, roomId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean vacateRoom(int roomId) throws SQLException {
        String sql = "UPDATE rooms SET status = 'AVAILABLE', patient_id = NULL, allocated_at = NULL WHERE room_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, roomId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int roomId) throws SQLException {
        String sql = "DELETE FROM rooms WHERE room_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, roomId);
            return ps.executeUpdate() > 0;
        }
    }

    private Room mapRow(ResultSet rs) throws SQLException {
        Room r = new Room();
        r.setRoomId(rs.getInt("room_id"));
        r.setRoomNumber(rs.getString("room_number"));
        r.setRoomType(Room.Type.valueOf(rs.getString("room_type")));
        r.setDailyRate(rs.getBigDecimal("daily_rate"));
        r.setStatus(Room.Status.valueOf(rs.getString("status")));

        int pid = rs.getInt("patient_id");
        if (!rs.wasNull()) {
            r.setPatientId(pid);
            r.setPatientName(rs.getString("patient_name"));
        }
        Timestamp ts = rs.getTimestamp("allocated_at");
        if (ts != null) {
            r.setAllocatedAt(ts.toLocalDateTime());
        }
        return r;
    }
}
