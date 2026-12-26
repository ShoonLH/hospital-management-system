package com.hospital.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Room implements Serializable {
    private static final long serialVersionUID = 1L;

    private int roomId;
    private String roomNumber;
    private Type roomType;
    private BigDecimal dailyRate;
    private Status status;
    private Integer patientId;
    private String patientName;
    private LocalDateTime allocatedAt;

    public enum Type implements Serializable {
        GENERAL, SEMI_PRIVATE, PRIVATE, ICU
    }

    public enum Status implements Serializable {
        AVAILABLE, OCCUPIED, MAINTENANCE
    }

    public Room() {}

    public int getRoomId() { return roomId; }
    public void setRoomId(int roomId) { this.roomId = roomId; }

    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }

    public Type getRoomType() { return roomType; }
    public void setRoomType(Type roomType) { this.roomType = roomType; }

    public BigDecimal getDailyRate() { return dailyRate; }
    public void setDailyRate(BigDecimal dailyRate) { this.dailyRate = dailyRate; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public Integer getPatientId() { return patientId; }
    public void setPatientId(Integer patientId) { this.patientId = patientId; }

    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }

    public LocalDateTime getAllocatedAt() { return allocatedAt; }
    public void setAllocatedAt(LocalDateTime allocatedAt) { this.allocatedAt = allocatedAt; }

    @Override
    public String toString() {
        return String.format("[%d] Room %s (%s) - %s, Rate: %s", roomId, roomNumber, roomType, status, dailyRate);
    }
}
