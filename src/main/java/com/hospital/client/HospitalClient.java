package com.hospital.client;

import com.hospital.model.*;
import com.hospital.rmi.HospitalService;
import com.hospital.util.ConfigLoader;

import java.math.BigDecimal;
import java.rmi.Naming;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

/**
 * RMI Client - connects to the remote hospital service.
 * Multiple clients can connect to the same server simultaneously.
 */
public class HospitalClient {

    private final HospitalService service;
    private final Scanner scanner = new Scanner(System.in);
    private User currentUser;

    public HospitalClient(HospitalService service) {
        this.service = service;
    }

    public static void main(String[] args) {
        try {
            String host = ConfigLoader.get("rmi.host", "localhost");
            int port = Integer.parseInt(ConfigLoader.get("rmi.port", "1099"));
            String serviceName = ConfigLoader.get("rmi.service.name", "HospitalService");
            String url = String.format("rmi://%s:%d/%s", host, port, serviceName);

            System.out.println("Connecting to " + url + " ...");
            HospitalService service = (HospitalService) Naming.lookup(url);
            System.out.println("Connected to Hospital Management System.\n");

            new HospitalClient(service).run();
        } catch (Exception e) {
            System.err.println("Client failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void run() {
        while (currentUser == null) {
            if (!login()) {
                System.out.println("Login failed. Try again or press Ctrl+C to exit.\n");
            }
        }

        boolean running = true;
        while (running) {
            printMainMenu();
            String choice = scanner.nextLine().trim();
            try {
                running = handleMainChoice(choice);
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
            System.out.println();
        }
        System.out.println("Goodbye!");
    }

    private boolean login() {
        System.out.println("=== Login ===");
        System.out.print("Username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Password: ");
        String password = scanner.nextLine().trim();

        try {
            currentUser = service.login(username, password);
            System.out.println("Welcome, " + currentUser.getFullName() + " (" + currentUser.getRole() + ")");
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private void printMainMenu() {
        System.out.println("========================================");
        System.out.println("  Hospital Management System");
        System.out.println("  Logged in: " + currentUser.getFullName() + " [" + currentUser.getRole() + "]");
        System.out.println("========================================");
        System.out.println("1.  Patient Management");
        System.out.println("2.  Doctor Management");
        System.out.println("3.  Appointments");
        System.out.println("4.  Medical Records");
        System.out.println("5.  Billing");
        if (currentUser.getRole() == User.Role.ADMIN) {
            System.out.println("6.  User Management");
        }
        System.out.println("0.  Logout / Exit");
        System.out.print("Choose option: ");
    }

    private boolean handleMainChoice(String choice) throws Exception {
        return switch (choice) {
            case "1" -> { patientMenu(); yield true; }
            case "2" -> { doctorMenu(); yield true; }
            case "3" -> { appointmentMenu(); yield true; }
            case "4" -> { medicalRecordMenu(); yield true; }
            case "5" -> { billingMenu(); yield true; }
            case "6" -> {
                if (currentUser.getRole() == User.Role.ADMIN) {
                    userMenu();
                } else {
                    System.out.println("Access denied.");
                }
                yield true;
            }
            case "0" -> false;
            default -> {
                System.out.println("Invalid option.");
                yield true;
            }
        };
    }

    // --- Patient Management ---

    private void patientMenu() throws Exception {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- Patient Management ---");
            System.out.println("1. List all patients");
            System.out.println("2. Register new patient");
            System.out.println("3. Search patients");
            System.out.println("4. View patient details");
            System.out.println("5. Update patient");
            System.out.println("6. Delete patient");
            System.out.println("0. Back");
            System.out.print("Choose: ");

            switch (scanner.nextLine().trim()) {
                case "1" -> listPatients(service.getAllPatients());
                case "2" -> registerPatient();
                case "3" -> searchPatients();
                case "4" -> viewPatient();
                case "5" -> updatePatient();
                case "6" -> deletePatient();
                case "0" -> back = true;
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private void listPatients(List<Patient> patients) {
        if (patients.isEmpty()) {
            System.out.println("No patients found.");
            return;
        }
        patients.forEach(System.out::println);
    }

    private void registerPatient() throws Exception {
        Patient patient = readPatientFromInput(null);
        int id = service.addPatient(patient);
        System.out.println("Patient registered with ID: " + id);
    }

    private void searchPatients() throws Exception {
        System.out.print("Search (name or phone): ");
        listPatients(service.searchPatients(scanner.nextLine().trim()));
    }

    private void viewPatient() throws Exception {
        int id = readInt("Patient ID: ");
        System.out.println(service.getPatient(id));
    }

    private void updatePatient() throws Exception {
        int id = readInt("Patient ID to update: ");
        Patient existing = service.getPatient(id);
        Patient updated = readPatientFromInput(existing);
        updated.setPatientId(id);
        if (service.updatePatient(updated)) {
            System.out.println("Patient updated.");
        } else {
            System.out.println("Update failed.");
        }
    }

    private void deletePatient() throws Exception {
        int id = readInt("Patient ID to delete: ");
        if (service.deletePatient(id)) {
            System.out.println("Patient deleted.");
        } else {
            System.out.println("Delete failed.");
        }
    }

    private Patient readPatientFromInput(Patient existing) {
        Patient patient = existing != null ? existing : new Patient();

        System.out.print("First name" + (existing != null ? " [" + existing.getFirstName() + "]" : "") + ": ");
        String first = scanner.nextLine().trim();
        if (!first.isEmpty()) patient.setFirstName(first);
        else if (existing == null) throw new IllegalArgumentException("First name required");

        System.out.print("Last name" + (existing != null ? " [" + existing.getLastName() + "]" : "") + ": ");
        String last = scanner.nextLine().trim();
        if (!last.isEmpty()) patient.setLastName(last);
        else if (existing == null) throw new IllegalArgumentException("Last name required");

        System.out.print("Date of birth (YYYY-MM-DD): ");
        String dob = scanner.nextLine().trim();
        if (!dob.isEmpty()) patient.setDateOfBirth(LocalDate.parse(dob));

        System.out.print("Gender (MALE/FEMALE/OTHER): ");
        String gender = scanner.nextLine().trim();
        if (!gender.isEmpty()) patient.setGender(Patient.Gender.valueOf(gender.toUpperCase()));

        System.out.print("Blood group (optional): ");
        String bg = scanner.nextLine().trim();
        if (!bg.isEmpty()) patient.setBloodGroup(bg);

        System.out.print("Phone: ");
        String phone = scanner.nextLine().trim();
        if (!phone.isEmpty()) patient.setPhone(phone);

        System.out.print("Email (optional): ");
        String email = scanner.nextLine().trim();
        if (!email.isEmpty()) patient.setEmail(email);

        System.out.print("Address (optional): ");
        String address = scanner.nextLine().trim();
        if (!address.isEmpty()) patient.setAddress(address);

        System.out.print("Emergency contact (optional): ");
        String ec = scanner.nextLine().trim();
        if (!ec.isEmpty()) patient.setEmergencyContact(ec);

        return patient;
    }

    // --- Doctor Management ---

    private void doctorMenu() throws Exception {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- Doctor Management ---");
            System.out.println("1. List all doctors");
            System.out.println("2. Add doctor");
            System.out.println("3. View doctor");
            System.out.println("4. Update doctor");
            System.out.println("5. Delete doctor");
            System.out.println("0. Back");
            System.out.print("Choose: ");

            switch (scanner.nextLine().trim()) {
                case "1" -> service.getAllDoctors().forEach(System.out::println);
                case "2" -> addDoctor();
                case "3" -> {
                    int id = readInt("Doctor ID: ");
                    System.out.println(service.getDoctor(id));
                }
                case "4" -> updateDoctor();
                case "5" -> {
                    int id = readInt("Doctor ID to delete: ");
                    System.out.println(service.deleteDoctor(id) ? "Deleted." : "Delete failed.");
                }
                case "0" -> back = true;
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private void addDoctor() throws Exception {
        Doctor doctor = new Doctor();
        System.out.print("Specialization: ");
        doctor.setSpecialization(scanner.nextLine().trim());
        System.out.print("License number: ");
        doctor.setLicenseNumber(scanner.nextLine().trim());
        System.out.print("Department: ");
        doctor.setDepartment(scanner.nextLine().trim());
        System.out.print("Consultation fee: ");
        doctor.setConsultationFee(new BigDecimal(scanner.nextLine().trim()));
        System.out.print("Linked user ID (optional, press Enter to skip): ");
        String userId = scanner.nextLine().trim();
        if (!userId.isEmpty()) doctor.setUserId(Integer.parseInt(userId));

        int id = service.addDoctor(doctor);
        System.out.println("Doctor added with ID: " + id);
    }

    private void updateDoctor() throws Exception {
        int id = readInt("Doctor ID: ");
        Doctor doctor = service.getDoctor(id);
        System.out.print("Specialization [" + doctor.getSpecialization() + "]: ");
        String s = scanner.nextLine().trim();
        if (!s.isEmpty()) doctor.setSpecialization(s);
        System.out.print("Department [" + doctor.getDepartment() + "]: ");
        String d = scanner.nextLine().trim();
        if (!d.isEmpty()) doctor.setDepartment(d);
        System.out.print("Consultation fee [" + doctor.getConsultationFee() + "]: ");
        String f = scanner.nextLine().trim();
        if (!f.isEmpty()) doctor.setConsultationFee(new BigDecimal(f));

        System.out.println(service.updateDoctor(doctor) ? "Updated." : "Update failed.");
    }

    // --- Appointments ---

    private void appointmentMenu() throws Exception {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- Appointments ---");
            System.out.println("1. List all appointments");
            System.out.println("2. Schedule appointment");
            System.out.println("3. View by patient");
            System.out.println("4. View by doctor");
            System.out.println("5. Update status");
            System.out.println("0. Back");
            System.out.print("Choose: ");

            switch (scanner.nextLine().trim()) {
                case "1" -> service.getAllAppointments().forEach(System.out::println);
                case "2" -> scheduleAppointment();
                case "3" -> {
                    int pid = readInt("Patient ID: ");
                    service.getAppointmentsByPatient(pid).forEach(System.out::println);
                }
                case "4" -> {
                    int did = readInt("Doctor ID: ");
                    service.getAppointmentsByDoctor(did).forEach(System.out::println);
                }
                case "5" -> updateAppointmentStatus();
                case "0" -> back = true;
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private void scheduleAppointment() throws Exception {
        Appointment appt = new Appointment();
        appt.setPatientId(readInt("Patient ID: "));
        appt.setDoctorId(readInt("Doctor ID: "));
        System.out.print("Date (YYYY-MM-DD): ");
        appt.setAppointmentDate(LocalDate.parse(scanner.nextLine().trim()));
        System.out.print("Time (HH:MM): ");
        appt.setAppointmentTime(LocalTime.parse(scanner.nextLine().trim()));
        System.out.print("Reason: ");
        appt.setReason(scanner.nextLine().trim());
        appt.setStatus(Appointment.Status.SCHEDULED);

        int id = service.scheduleAppointment(appt);
        System.out.println("Appointment scheduled with ID: " + id);
    }

    private void updateAppointmentStatus() throws Exception {
        int id = readInt("Appointment ID: ");
        System.out.print("New status (SCHEDULED/COMPLETED/CANCELLED/NO_SHOW): ");
        Appointment.Status status = Appointment.Status.valueOf(scanner.nextLine().trim().toUpperCase());
        System.out.println(service.updateAppointmentStatus(id, status) ? "Status updated." : "Update failed.");
    }

    // --- Medical Records ---

    private void medicalRecordMenu() throws Exception {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- Medical Records ---");
            System.out.println("1. List all records");
            System.out.println("2. Add record");
            System.out.println("3. View by patient");
            System.out.println("0. Back");
            System.out.print("Choose: ");

            switch (scanner.nextLine().trim()) {
                case "1" -> service.getAllMedicalRecords().forEach(System.out::println);
                case "2" -> addMedicalRecord();
                case "3" -> {
                    int pid = readInt("Patient ID: ");
                    service.getMedicalRecordsByPatient(pid).forEach(System.out::println);
                }
                case "0" -> back = true;
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private void addMedicalRecord() throws Exception {
        MedicalRecord record = new MedicalRecord();
        record.setPatientId(readInt("Patient ID: "));
        record.setDoctorId(readInt("Doctor ID: "));
        System.out.print("Appointment ID (optional): ");
        String apptId = scanner.nextLine().trim();
        if (!apptId.isEmpty()) record.setAppointmentId(Integer.parseInt(apptId));
        System.out.print("Visit date (YYYY-MM-DD): ");
        record.setVisitDate(LocalDate.parse(scanner.nextLine().trim()));
        System.out.print("Symptoms: ");
        record.setSymptoms(scanner.nextLine().trim());
        System.out.print("Diagnosis: ");
        record.setDiagnosis(scanner.nextLine().trim());
        System.out.print("Prescription: ");
        record.setPrescription(scanner.nextLine().trim());
        System.out.print("Lab results (optional): ");
        record.setLabResults(scanner.nextLine().trim());

        int id = service.addMedicalRecord(record);
        System.out.println("Medical record created with ID: " + id);
    }

    // --- Billing ---

    private void billingMenu() throws Exception {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- Billing ---");
            System.out.println("1. List all bills");
            System.out.println("2. Create bill");
            System.out.println("3. View by patient");
            System.out.println("4. Pay bill");
            System.out.println("0. Back");
            System.out.print("Choose: ");

            switch (scanner.nextLine().trim()) {
                case "1" -> service.getAllBills().forEach(System.out::println);
                case "2" -> createBill();
                case "3" -> {
                    int pid = readInt("Patient ID: ");
                    service.getBillsByPatient(pid).forEach(System.out::println);
                }
                case "4" -> payBill();
                case "0" -> back = true;
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private void createBill() throws Exception {
        Bill bill = new Bill();
        bill.setPatientId(readInt("Patient ID: "));
        System.out.print("Appointment ID (optional): ");
        String apptId = scanner.nextLine().trim();
        if (!apptId.isEmpty()) bill.setAppointmentId(Integer.parseInt(apptId));
        System.out.print("Amount: ");
        bill.setAmount(new BigDecimal(scanner.nextLine().trim()));
        System.out.print("Tax: ");
        bill.setTax(new BigDecimal(scanner.nextLine().trim()));
        bill.setTotal(bill.getAmount().add(bill.getTax()));
        bill.setStatus(Bill.Status.PENDING);

        int id = service.createBill(bill);
        System.out.println("Bill created with ID: " + id + ", Total: " + bill.getTotal());
    }

    private void payBill() throws Exception {
        int id = readInt("Bill ID: ");
        System.out.print("Payment method (CASH/CARD/ONLINE): ");
        String method = scanner.nextLine().trim();
        System.out.println(service.payBill(id, method) ? "Payment recorded." : "Payment failed.");
    }

    // --- User Management (Admin only) ---

    private void userMenu() throws Exception {
        System.out.println("\n--- User Management ---");
        System.out.println("1. Register new user");
        System.out.print("Choose: ");
        if ("1".equals(scanner.nextLine().trim())) {
            System.out.print("Username: ");
            String username = scanner.nextLine().trim();
            System.out.print("Password: ");
            String password = scanner.nextLine().trim();
            System.out.print("Full name: ");
            String fullName = scanner.nextLine().trim();
            System.out.print("Role (ADMIN/RECEPTIONIST/DOCTOR): ");
            User.Role role = User.Role.valueOf(scanner.nextLine().trim().toUpperCase());
            System.out.print("Email: ");
            String email = scanner.nextLine().trim();
            System.out.print("Phone: ");
            String phone = scanner.nextLine().trim();

            int id = service.registerUser(username, password, fullName, role, email, phone);
            System.out.println("User registered with ID: " + id);
        }
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }
}
