package com.hospital.model;

import java.io.Serializable;
import java.math.BigDecimal;

public class Doctor implements Serializable {
    private static final long serialVersionUID = 1L;

    private int doctorId;
    private Integer userId;
    private String specialization;
    private String licenseNumber;
    private String department;
    private BigDecimal consultationFee;
    private String fullName;

    public Doctor() {}

    public Doctor(int doctorId, Integer userId, String specialization, String licenseNumber,
                  String department, BigDecimal consultationFee, String fullName) {
        this.doctorId = doctorId;
        this.userId = userId;
        this.specialization = specialization;
        this.licenseNumber = licenseNumber;
        this.department = department;
        this.consultationFee = consultationFee;
        this.fullName = fullName;
    }

    public int getDoctorId() { return doctorId; }
    public void setDoctorId(int doctorId) { this.doctorId = doctorId; }

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }

    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }

    public String getLicenseNumber() { return licenseNumber; }
    public void setLicenseNumber(String licenseNumber) { this.licenseNumber = licenseNumber; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public BigDecimal getConsultationFee() { return consultationFee; }
    public void setConsultationFee(BigDecimal consultationFee) { this.consultationFee = consultationFee; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    @Override
    public String toString() {
        return String.format("[%d] Dr. %s - %s (%s)", doctorId,
                fullName != null ? fullName : "N/A", specialization, department);
    }
}
