package com.hospital.rmi;

import com.hospital.dao.*;
import com.hospital.model.*;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.sql.Date;
import java.sql.Connection;
import com.hospital.util.DatabaseConnection;
import com.hospital.util.LoopbackServerSocketFactory;
import java.sql.SQLException;
import java.sql.Time;
import java.util.List;
import java.math.BigDecimal;
import java.util.Optional;

public class HospitalServiceImpl extends UnicastRemoteObject implements HospitalService {
    private static final long serialVersionUID = 1L;

    private final UserDAO userDAO = new UserDAO();
    private final PatientDAO patientDAO = new PatientDAO();
    private final DoctorDAO doctorDAO = new DoctorDAO();
    private final AppointmentDAO appointmentDAO = new AppointmentDAO();
    private final MedicalRecordDAO medicalRecordDAO = new MedicalRecordDAO();
    private final BillDAO billDAO = new BillDAO();
    private final RoomDAO roomDAO = new RoomDAO();

    public HospitalServiceImpl() throws RemoteException {
        super(0, null, LoopbackServerSocketFactory.INSTANCE);
    }

    @Override
    public User login(String username, String password) throws RemoteException {
        try {
            return userDAO.authenticate(username, password)
                    .orElseThrow(() -> new RemoteException("Invalid username or password"));
        } catch (SQLException e) {
            throw new RemoteException("Login failed: " + e.getMessage(), e);
        }
    }

    @Override
    public int registerUser(String username, String password, String fullName, User.Role role, String email, String phone) throws RemoteException {
        try {
            return userDAO.createUser(username, password, fullName, role, email, phone);
        } catch (SQLException e) {
            throw new RemoteException("Failed to register user: " + e.getMessage(), e);
        }
    }

    @Override
    public List<User> getAllUsers() throws RemoteException {
        try {
            return userDAO.findAll();
        } catch (SQLException e) {
            throw new RemoteException("Failed to fetch users: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean updateUserProfile(int userId, String fullName, String email, String phone) throws RemoteException {
        try {
            return userDAO.updateProfile(userId, fullName, email, phone);
        } catch (SQLException e) {
            throw new RemoteException("Failed to update user profile: " + e.getMessage(), e);
        }
    }

    @Override
    public int addPatient(Patient patient) throws RemoteException {
        try {
            return patientDAO.create(patient);
        } catch (SQLException e) {
            throw new RemoteException("Failed to add patient: " + e.getMessage(), e);
        }
    }

    @Override
    public int registerPatient(String username, String password, Patient patient) throws RemoteException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                int userId = userDAO.createUser(connection, username, password, patient.getFullName(), User.Role.PATIENT, patient.getEmail(), patient.getPhone());
                patient.setUserId(userId);
                int patientId = patientDAO.create(connection, patient);
                connection.commit();
                return patientId;
            } catch (SQLException | RuntimeException error) {
                connection.rollback();
                throw error;
            }
        } catch (SQLException | IllegalArgumentException e) {
            throw new RemoteException("Failed to register patient account. Check the provided details.", e);
        }
    }

    @Override
    public List<Patient> getAllPatients() throws RemoteException {
        try {
            return patientDAO.findAll();
        } catch (SQLException e) {
            throw new RemoteException("Failed to fetch patients: " + e.getMessage(), e);
        }
    }

    @Override
    public Patient getPatient(int patientId) throws RemoteException {
        try {
            return patientDAO.findById(patientId)
                    .orElseThrow(() -> new RemoteException("Patient not found: " + patientId));
        } catch (SQLException e) {
            throw new RemoteException("Failed to fetch patient: " + e.getMessage(), e);
        }
    }

    @Override
    public Patient getPatientByUserId(int userId) throws RemoteException {
        try {
            return patientDAO.findByUserId(userId)
                    .orElseThrow(() -> new RemoteException("No patient profile linked to user: " + userId));
        } catch (SQLException e) {
            throw new RemoteException("Failed to fetch patient by user: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Patient> searchPatients(String query) throws RemoteException {
        try {
            return patientDAO.searchByName(query);
        } catch (SQLException e) {
            throw new RemoteException("Failed to search patients: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean updatePatient(Patient patient) throws RemoteException {
        try {
            return patientDAO.update(patient);
        } catch (SQLException e) {
            throw new RemoteException("Failed to update patient: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean deletePatient(int patientId) throws RemoteException {
        try {
            return patientDAO.delete(patientId);
        } catch (SQLException e) {
            throw new RemoteException("Failed to delete patient: " + e.getMessage(), e);
        }
    }

    @Override
    public int addDoctor(Doctor doctor) throws RemoteException {
        try {
            return doctorDAO.create(doctor);
        } catch (SQLException e) {
            throw new RemoteException("Failed to add doctor: " + e.getMessage(), e);
        }
    }

    @Override
    public int registerDoctor(String username, String password, Doctor doctor, String email, String phone) throws RemoteException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                int userId = userDAO.createUser(connection, username, password, doctor.getFullName(), User.Role.DOCTOR, email, phone);
                doctor.setUserId(userId);
                int doctorId = doctorDAO.create(connection, doctor);
                connection.commit();
                return doctorId;
            } catch (SQLException | RuntimeException error) {
                connection.rollback();
                throw error;
            }
        } catch (SQLException | IllegalArgumentException error) {
            throw new RemoteException("Unable to create the doctor account and profile. Check the details or license number.", error);
        }
    }

    @Override
    public List<Doctor> getAllDoctors() throws RemoteException {
        try {
            return doctorDAO.findAll();
        } catch (SQLException e) {
            throw new RemoteException("Failed to fetch doctors: " + e.getMessage(), e);
        }
    }

    @Override
    public Doctor getDoctor(int doctorId) throws RemoteException {
        try {
            return doctorDAO.findById(doctorId)
                    .orElseThrow(() -> new RemoteException("Doctor not found: " + doctorId));
        } catch (SQLException e) {
            throw new RemoteException("Failed to fetch doctor: " + e.getMessage(), e);
        }
    }

    @Override
    public Doctor getDoctorByUserId(int userId) throws RemoteException {
        try {
            return doctorDAO.findByUserId(userId)
                    .orElseThrow(() -> new RemoteException("No doctor profile linked to user: " + userId));
        } catch (SQLException e) {
            throw new RemoteException("Failed to fetch doctor by user: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean updateDoctor(Doctor doctor) throws RemoteException {
        try {
            return doctorDAO.update(doctor);
        } catch (SQLException e) {
            throw new RemoteException("Failed to update doctor: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean deleteDoctor(int doctorId) throws RemoteException {
        try {
            return doctorDAO.delete(doctorId);
        } catch (SQLException e) {
            throw new RemoteException("Failed to delete doctor: " + e.getMessage(), e);
        }
    }

    @Override
    public int scheduleAppointment(Appointment appointment) throws RemoteException {
        try {
            boolean available = appointmentDAO.isSlotAvailable(
                    appointment.getDoctorId(),
                    Date.valueOf(appointment.getAppointmentDate()),
                    Time.valueOf(appointment.getAppointmentTime())
            );
            if (!available) {
                throw new RemoteException("Time slot is already booked for this doctor");
            }
            return appointmentDAO.create(appointment);
        } catch (SQLException e) {
            throw new RemoteException("Failed to schedule appointment: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Appointment> getAllAppointments() throws RemoteException {
        try {
            return appointmentDAO.findAll();
        } catch (SQLException e) {
            throw new RemoteException("Failed to fetch appointments: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Appointment> getAppointmentsByDoctor(int doctorId) throws RemoteException {
        try {
            return appointmentDAO.findByDoctor(doctorId);
        } catch (SQLException e) {
            throw new RemoteException("Failed to fetch appointments: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Appointment> getAppointmentsByPatient(int patientId) throws RemoteException {
        try {
            return appointmentDAO.findByPatient(patientId);
        } catch (SQLException e) {
            throw new RemoteException("Failed to fetch appointments: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean updateAppointmentStatus(int appointmentId, Appointment.Status status) throws RemoteException {
        try {
            boolean updated = appointmentDAO.updateStatus(appointmentId, status);
            if (updated && status == Appointment.Status.COMPLETED) {
                // Check if a bill already exists for this appointment
                Optional<Bill> existingBill = billDAO.findByAppointmentId(appointmentId);
                if (existingBill.isEmpty()) {
                    Optional<Appointment> optAppt = appointmentDAO.findById(appointmentId);
                    if (optAppt.isPresent()) {
                        Appointment appt = optAppt.get();
                        Optional<Doctor> optDoc = doctorDAO.findById(appt.getDoctorId());
                        if (optDoc.isPresent()) {
                            Doctor doc = optDoc.get();
                            BigDecimal fee = doc.getConsultationFee();
                            if (fee == null) {
                                fee = BigDecimal.ZERO;
                            }
                            BigDecimal taxRate = new BigDecimal("0.10"); // 10% tax
                            BigDecimal tax = fee.multiply(taxRate).setScale(2, java.math.RoundingMode.HALF_UP);
                            BigDecimal total = fee.add(tax).setScale(2, java.math.RoundingMode.HALF_UP);

                            Bill bill = new Bill();
                            bill.setPatientId(appt.getPatientId());
                            bill.setAppointmentId(appointmentId);
                            bill.setAmount(fee);
                            bill.setTax(tax);
                            bill.setTotal(total);
                            bill.setStatus(Bill.Status.PENDING);
                            billDAO.create(bill);
                        }
                    }
                }
            }
            return updated;
        } catch (SQLException e) {
            throw new RemoteException("Failed to update appointment: " + e.getMessage(), e);
        }
    }

    @Override
    public int addMedicalRecord(MedicalRecord record) throws RemoteException {
        try {
            return medicalRecordDAO.create(record);
        } catch (SQLException e) {
            throw new RemoteException("Failed to add medical record: " + e.getMessage(), e);
        }
    }

    @Override
    public List<MedicalRecord> getAllMedicalRecords() throws RemoteException {
        try {
            return medicalRecordDAO.findAll();
        } catch (SQLException e) {
            throw new RemoteException("Failed to fetch medical records: " + e.getMessage(), e);
        }
    }

    @Override
    public List<MedicalRecord> getMedicalRecordsByPatient(int patientId) throws RemoteException {
        try {
            return medicalRecordDAO.findByPatient(patientId);
        } catch (SQLException e) {
            throw new RemoteException("Failed to fetch medical records: " + e.getMessage(), e);
        }
    }

    @Override
    public int createBill(Bill bill) throws RemoteException {
        try {
            return billDAO.create(bill);
        } catch (SQLException e) {
            throw new RemoteException("Failed to create bill: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Bill> getAllBills() throws RemoteException {
        try {
            return billDAO.findAll();
        } catch (SQLException e) {
            throw new RemoteException("Failed to fetch bills: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Bill> getBillsByPatient(int patientId) throws RemoteException {
        try {
            return billDAO.findByPatient(patientId);
        } catch (SQLException e) {
            throw new RemoteException("Failed to fetch bills: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean payBill(int billId, String paymentMethod) throws RemoteException {
        try {
            return billDAO.markPaid(billId, paymentMethod);
        } catch (SQLException e) {
            throw new RemoteException("Failed to pay bill: " + e.getMessage(), e);
        }
    }

    @Override
    public int addRoom(Room room) throws RemoteException {
        try {
            return roomDAO.create(room);
        } catch (SQLException e) {
            throw new RemoteException("Failed to add room: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Room> getAllRooms() throws RemoteException {
        try {
            return roomDAO.findAll();
        } catch (SQLException e) {
            throw new RemoteException("Failed to fetch rooms: " + e.getMessage(), e);
        }
    }

    @Override
    public Room getRoom(int roomId) throws RemoteException {
        try {
            return roomDAO.findById(roomId)
                    .orElseThrow(() -> new RemoteException("Room not found: " + roomId));
        } catch (SQLException e) {
            throw new RemoteException("Failed to fetch room: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean allocateRoom(int roomId, int patientId) throws RemoteException {
        try {
            return roomDAO.allocateRoom(roomId, patientId);
        } catch (SQLException e) {
            throw new RemoteException("Failed to allocate room: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean vacateRoom(int roomId) throws RemoteException {
        try {
            return roomDAO.vacateRoom(roomId);
        } catch (SQLException e) {
            throw new RemoteException("Failed to vacate room: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean deleteRoom(int roomId) throws RemoteException {
        try {
            return roomDAO.delete(roomId);
        } catch (SQLException e) {
            throw new RemoteException("Failed to delete room: " + e.getMessage(), e);
        }
    }
}
