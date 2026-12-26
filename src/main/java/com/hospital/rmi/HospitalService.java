package com.hospital.rmi;

import com.hospital.model.*;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

/**
 * Remote interface exposed via Java RMI.
 * All hospital operations flow through this distributed service.
 */
public interface HospitalService extends Remote {

    // Authentication & Users
    User login(String username, String password) throws RemoteException;
    int registerUser(String username, String password, String fullName, User.Role role, String email, String phone) throws RemoteException;
    List<User> getAllUsers() throws RemoteException;
    boolean updateUserProfile(int userId, String fullName, String email, String phone) throws RemoteException;

    // Patients
    int addPatient(Patient patient) throws RemoteException;
    int registerPatient(String username, String password, Patient patient) throws RemoteException;
    List<Patient> getAllPatients() throws RemoteException;
    Patient getPatient(int patientId) throws RemoteException;
    Patient getPatientByUserId(int userId) throws RemoteException;
    List<Patient> searchPatients(String query) throws RemoteException;
    boolean updatePatient(Patient patient) throws RemoteException;
    boolean deletePatient(int patientId) throws RemoteException;

    // Doctors
    int addDoctor(Doctor doctor) throws RemoteException;
    int registerDoctor(String username, String password, Doctor doctor, String email, String phone) throws RemoteException;
    List<Doctor> getAllDoctors() throws RemoteException;
    Doctor getDoctor(int doctorId) throws RemoteException;
    Doctor getDoctorByUserId(int userId) throws RemoteException;
    boolean updateDoctor(Doctor doctor) throws RemoteException;
    boolean deleteDoctor(int doctorId) throws RemoteException;

    // Appointments
    int scheduleAppointment(Appointment appointment) throws RemoteException;
    List<Appointment> getAllAppointments() throws RemoteException;
    List<Appointment> getAppointmentsByDoctor(int doctorId) throws RemoteException;
    List<Appointment> getAppointmentsByPatient(int patientId) throws RemoteException;
    boolean updateAppointmentStatus(int appointmentId, Appointment.Status status) throws RemoteException;

    // Medical records
    int addMedicalRecord(MedicalRecord record) throws RemoteException;
    List<MedicalRecord> getAllMedicalRecords() throws RemoteException;
    List<MedicalRecord> getMedicalRecordsByPatient(int patientId) throws RemoteException;

    // Billing
    int createBill(Bill bill) throws RemoteException;
    List<Bill> getAllBills() throws RemoteException;
    List<Bill> getBillsByPatient(int patientId) throws RemoteException;
    boolean payBill(int billId, String paymentMethod) throws RemoteException;

    // Rooms
    int addRoom(Room room) throws RemoteException;
    List<Room> getAllRooms() throws RemoteException;
    Room getRoom(int roomId) throws RemoteException;
    boolean allocateRoom(int roomId, int patientId) throws RemoteException;
    boolean vacateRoom(int roomId) throws RemoteException;
    boolean deleteRoom(int roomId) throws RemoteException;
}
