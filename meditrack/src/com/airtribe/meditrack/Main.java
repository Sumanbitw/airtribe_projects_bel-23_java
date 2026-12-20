package com.airtribe.meditrack;

import com.airtribe.meditrack.constants.Constants;
import com.airtribe.meditrack.entity.Appointment;
import com.airtribe.meditrack.entity.Bill;
import com.airtribe.meditrack.entity.BillSummary;
import com.airtribe.meditrack.entity.Doctor;
import com.airtribe.meditrack.entity.Patient;
import com.airtribe.meditrack.entity.Person;
import com.airtribe.meditrack.entity.Specialization;
import com.airtribe.meditrack.exception.AppointmentNotFoundException;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.service.AppointmentService;
import com.airtribe.meditrack.service.DoctorService;
import com.airtribe.meditrack.service.PatientService;
import com.airtribe.meditrack.util.Validator;

import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Menu-driven console UI for MediTrack.
 * Pass {@code --loadData} to load persisted CSV files at startup.
 */
public class Main {

    private final Scanner scanner;
    private final PatientService patientService;
    private final DoctorService doctorService;
    private final AppointmentService appointmentService;

    public Main() {
        this.scanner = new Scanner(System.in);
        this.patientService = new PatientService();
        this.doctorService = new DoctorService();
        this.appointmentService = new AppointmentService(patientService, doctorService);
    }

    public static void main(String[] args) {
        Main app = new Main();
        boolean loadData = false;
        for (String arg : args) {
            if (Constants.LOAD_DATA_ARG.equals(arg)) {
                loadData = true;
            }
        }
        if (loadData) {
            app.loadAll();
        }
        app.run();
    }

    private void run() {
        boolean running = true;
        while (running) {
            printMenu();
            String choice = readLine("Enter option: ");
            try {
                switch (choice) {
                    case "1":
                        addPatient();
                        break;
                    case "2":
                        viewPatients();
                        break;
                    case "3":
                        updatePatient();
                        break;
                    case "4":
                        deletePatient();
                        break;
                    case "5":
                        addDoctor();
                        break;
                    case "6":
                        viewDoctors();
                        break;
                    case "7":
                        updateDoctor();
                        break;
                    case "8":
                        deleteDoctor();
                        break;
                    case "9":
                        createAppointment();
                        break;
                    case "10":
                        viewAppointments();
                        break;
                    case "11":
                        cancelAppointment();
                        break;
                    case "12":
                        generateBill();
                        break;
                    case "13":
                        searchPatient();
                        break;
                    case "14":
                        searchDoctor();
                        break;
                    case "15":
                        showAnalytics();
                        break;
                    case "16":
                        saveAll();
                        break;
                    case "17":
                        loadAll();
                        break;
                    case "18":
                        demonstrateOop();
                        break;
                    case "0":
                        saveAll();
                        running = false;
                        System.out.println("Goodbye.");
                        break;
                    default:
                        System.out.println("Unknown option.");
                }
            } catch (InvalidDataException | AppointmentNotFoundException e) {
                System.out.println("Error: " + e.getMessage());
                if (e.getCause() != null) {
                    System.out.println("Cause: " + e.getCause().getMessage());
                }
            }
        }
    }

    private void printMenu() {
        System.out.println();
        System.out.println("===== MediTrack =====");
        System.out.println("1.  Add Patient");
        System.out.println("2.  View Patients");
        System.out.println("3.  Update Patient");
        System.out.println("4.  Delete Patient");
        System.out.println("5.  Add Doctor");
        System.out.println("6.  View Doctors");
        System.out.println("7.  Update Doctor");
        System.out.println("8.  Delete Doctor");
        System.out.println("9.  Create Appointment");
        System.out.println("10. View Appointments");
        System.out.println("11. Cancel Appointment");
        System.out.println("12. Generate Bill");
        System.out.println("13. Search Patient");
        System.out.println("14. Search Doctor");
        System.out.println("15. Analytics");
        System.out.println("16. Save Data");
        System.out.println("17. Load Data");
        System.out.println("18. OOP Demonstration");
        System.out.println("0.  Exit");
    }

    private void addPatient() throws InvalidDataException {
        String name = readLine("Name: ");
        int age = readInt("Age: ");
        String phone = readLine("Phone (10 digits): ");
        String email = readLine("Email: ");
        String bloodGroup = readLine("Blood group: ");
        Patient patient = patientService.addPatient(name, age, phone, email, bloodGroup);
        System.out.println("Added patient " + patient.getId());
    }

    private void viewPatients() {
        List<Patient> patients = patientService.getAllPatients();
        if (patients.isEmpty()) {
            System.out.println("No patients found.");
            return;
        }
        for (Patient patient : patients) {
            patient.printDetails();
        }
    }

    private void updatePatient() throws InvalidDataException {
        String id = readLine("Patient ID: ");
        String name = readLine("Name: ");
        int age = readInt("Age: ");
        String phone = readLine("Phone (10 digits): ");
        String email = readLine("Email: ");
        String bloodGroup = readLine("Blood group: ");
        patientService.updatePatient(id, name, age, phone, email, bloodGroup);
        System.out.println("Patient updated.");
    }

    private void deletePatient() throws InvalidDataException {
        String id = readLine("Patient ID: ");
        patientService.deletePatient(id);
        System.out.println("Patient deleted.");
    }

    private void addDoctor() throws InvalidDataException {
        String name = readLine("Name: ");
        int age = readInt("Age: ");
        String phone = readLine("Phone (10 digits): ");
        String email = readLine("Email: ");
        Specialization specialization = readSpecialization();
        double fee = readDouble("Consultation fee: ");
        Doctor doctor = doctorService.addDoctor(name, age, phone, email, specialization, fee);
        System.out.println("Added doctor " + doctor.getId());
    }

    private void viewDoctors() {
        List<Doctor> doctors = doctorService.getAllDoctors();
        if (doctors.isEmpty()) {
            System.out.println("No doctors found.");
            return;
        }
        for (Doctor doctor : doctors) {
            doctor.printDetails();
        }
    }

    private void updateDoctor() throws InvalidDataException {
        String id = readLine("Doctor ID: ");
        String name = readLine("Name: ");
        int age = readInt("Age: ");
        String phone = readLine("Phone (10 digits): ");
        String email = readLine("Email: ");
        Specialization specialization = readSpecialization();
        double fee = readDouble("Consultation fee: ");
        doctorService.updateDoctor(id, name, age, phone, email, specialization, fee);
        System.out.println("Doctor updated.");
    }

    private void deleteDoctor() throws InvalidDataException {
        String id = readLine("Doctor ID: ");
        doctorService.deleteDoctor(id);
        System.out.println("Doctor deleted.");
    }

    private void createAppointment() throws InvalidDataException {
        String patientId = readLine("Patient ID: ");
        String doctorId = readLine("Doctor ID: ");
        String when = readLine("Date/time (" + Constants.DATE_TIME_PATTERN + "): ");
        Appointment appointment = appointmentService.createAppointment(patientId, doctorId, when);
        System.out.println("Created appointment " + appointment.getId()
                + " with status " + appointment.getStatus());
    }

    private void viewAppointments() {
        List<Appointment> appointments = appointmentService.viewAppointments();
        if (appointments.isEmpty()) {
            System.out.println("No appointments found.");
            return;
        }
        for (Appointment appointment : appointments) {
            appointment.printDetails();
        }
    }

    private void cancelAppointment() throws AppointmentNotFoundException, InvalidDataException {
        String id = readLine("Appointment ID: ");
        Appointment appointment = appointmentService.cancelAppointment(id);
        System.out.println("Appointment " + appointment.getId() + " is now " + appointment.getStatus());
    }

    private void generateBill() throws AppointmentNotFoundException, InvalidDataException {
        String id = readLine("Appointment ID: ");
        Bill bill = appointmentService.generateBill(id);
        bill.printDetails();
        BillSummary summary = bill.toSummary(
                appointmentService.getAppointment(id).getPatient().getName(),
                appointmentService.getAppointment(id).getDoctor().getName()
        );
        System.out.println(summary);
    }

    private void searchPatient() throws InvalidDataException {
        System.out.println("Search by: 1) ID  2) Name  3) Age");
        String mode = readLine("Choice: ");
        switch (mode) {
            case "1":
                Patient byId = patientService.searchPatient(readLine("Patient ID: "));
                byId.printDetails();
                break;
            case "2":
                printPatients(patientService.searchPatient(readLine("Name: "), true));
                break;
            case "3":
                printPatients(patientService.searchPatient(readInt("Age: ")));
                break;
            default:
                System.out.println("Unknown search option.");
        }
    }

    private void searchDoctor() {
        String keyword = readLine("Doctor id, name, or specialization: ");
        List<Doctor> matches = doctorService.searchDoctor(keyword);
        if (matches.isEmpty()) {
            System.out.println("No doctors matched.");
            return;
        }
        for (Doctor doctor : matches) {
            doctor.printDetails();
        }
    }

    private void showAnalytics() {
        System.out.println("Filter doctors by specialization.");
        Specialization specialization = readSpecialization();
        List<Doctor> filtered = doctorService.filterBySpecialization(specialization);
        System.out.println("Doctors in " + specialization + ": " + filtered.size());
        for (Doctor doctor : filtered) {
            System.out.println(" - " + doctor.getId() + " " + doctor.getName());
        }
        System.out.println("Average consultation fee: " + doctorService.averageFee());
        Map<String, Long> perDoctor = appointmentService.appointmentsPerDoctor();
        System.out.println("Appointments per doctor:");
        if (perDoctor.isEmpty()) {
            System.out.println(" none");
        } else {
            for (Map.Entry<String, Long> entry : perDoctor.entrySet()) {
                System.out.println(" " + entry.getKey() + " -> " + entry.getValue());
            }
        }
    }

    private void saveAll() {
        try {
            patientService.saveToCsv();
            doctorService.saveToCsv();
            appointmentService.saveToCsv();
            patientService.saveSerialized();
            doctorService.saveSerialized();
            appointmentService.saveSerialized();
            System.out.println("Data saved to " + Constants.DATA_DIR + "/");
        } catch (InvalidDataException e) {
            System.out.println("Save failed: " + e.getMessage());
        }
    }

    private void loadAll() {
        try {
            patientService.loadFromCsv();
            doctorService.loadFromCsv();
            appointmentService.loadFromCsv();
            System.out.println("Data loaded from CSV files.");
        } catch (InvalidDataException e) {
            System.out.println("Load failed: " + e.getMessage());
            if (e.getCause() != null) {
                System.out.println("Cause: " + e.getCause().getMessage());
            }
        }
    }

    private void demonstrateOop() {
        System.out.println("Access modifiers: entity fields are private; services expose public methods.");
        System.out.println("Static vs instance: IdGenerator counters are static; patient name is instance state.");
        System.out.println("Tax rate from static block: " + Constants.TAX_RATE);

        int age = 30;
        double fee = 499.75;
        int feeAsInt = (int) fee;
        double ageAsDouble = age;
        System.out.println("Primitive casting: fee " + fee + " -> int " + feeAsInt
                + ", age " + age + " -> double " + ageAsDouble);

        try {
            Patient patient = new Patient("Demo Patient", 28, "9876543210", "demo.patient@mail.com", "O+");
            patient.setId("P-DEMO");
            Validator.validatePatient(patient);
            patient.getHistory().addNote("Seasonal allergy");
            Doctor doctor = new Doctor("Demo Doctor", 45, "9876501234", "demo.doctor@mail.com",
                    Specialization.GENERAL, 500.0);
            doctor.setId("D-DEMO");
            Validator.validateDoctor(doctor);

            Person asDoctor = doctor;
            Person asPatient = patient;
            System.out.println("Dynamic dispatch generateBill():");
            asDoctor.generateBill().printDetails();
            asPatient.generateBill().printDetails();

            Patient deep = patient.clone();
            Patient shallow = patient.shallowCopy();
            patient.getHistory().addNote("Updated after copy");
            System.out.println("Original history : " + patient.getHistory());
            System.out.println("Deep copy history: " + deep.getHistory());
            System.out.println("Shallow copy history (shared): " + shallow.getHistory());
        } catch (InvalidDataException e) {
            System.out.println("Demo failed: " + e.getMessage());
        }
    }

    private void printPatients(List<Patient> patients) {
        if (patients.isEmpty()) {
            System.out.println("No patients matched.");
            return;
        }
        for (Patient patient : patients) {
            patient.printDetails();
        }
    }

    private Specialization readSpecialization() {
        System.out.println("Specializations:");
        for (Specialization specialization : Specialization.values()) {
            System.out.println(" - " + specialization.name());
        }
        String value = readLine("Specialization: ").trim().toUpperCase();
        return Specialization.valueOf(value);
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine();
    }

    private int readInt(String prompt) throws InvalidDataException {
        String raw = readLine(prompt);
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            throw new InvalidDataException("Expected a whole number", e);
        }
    }

    private double readDouble(String prompt) throws InvalidDataException {
        String raw = readLine(prompt);
        try {
            return Double.parseDouble(raw.trim());
        } catch (NumberFormatException e) {
            throw new InvalidDataException("Expected a decimal number", e);
        }
    }
}
