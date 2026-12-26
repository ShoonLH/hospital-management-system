package com.hospital.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class MedicalRecord implements Serializable {
    private static final long serialVersionUID = 1L;

    private int recordId;
    private int patientId;
    private int doctorId;
    private Integer appointmentId;
    private String diagnosis;
    private String symptoms;
    private String prescription;
    private String labResults;
    private LocalDate visitDate;
    private LocalDateTime createdAt;
    private String patientName;
    private String doctorName;

    public MedicalRecord() {}

    public int getRecordId() { return recordId; }
    public void setRecordId(int recordId) { this.recordId = recordId; }

    public int getPatientId() { return patientId; }
    public void setPatientId(int patientId) { this.patientId = patientId; }

    public int getDoctorId() { return doctorId; }
    public void setDoctorId(int doctorId) { this.doctorId = doctorId; }

    public Integer getAppointmentId() { return appointmentId; }
    public void setAppointmentId(Integer appointmentId) { this.appointmentId = appointmentId; }

    public String getDiagnosis() { return diagnosis; }
    public void setDiagnosis(String diagnosis) { this.diagnosis = diagnosis; }

    public String getSymptoms() { return symptoms; }
    public void setSymptoms(String symptoms) { this.symptoms = symptoms; }

    public String getPrescription() { return prescription; }
    public void setPrescription(String prescription) { this.prescription = prescription; }

    public String getLabResults() { return labResults; }
    public void setLabResults(String labResults) { this.labResults = labResults; }

    public LocalDate getVisitDate() { return visitDate; }
    public void setVisitDate(LocalDate visitDate) { this.visitDate = visitDate; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }

    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }

    @Override
    public String toString() {
        return String.format("[%d] %s - Dr. %s on %s: %s",
                recordId, patientName, doctorName, visitDate,
                diagnosis != null ? diagnosis.substring(0, Math.min(40, diagnosis.length())) : "N/A");
    }
}
