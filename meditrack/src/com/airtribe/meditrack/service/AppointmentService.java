package com.airtribe.meditrack.service;

import com.airtribe.meditrack.constants.Constants;
import com.airtribe.meditrack.entity.Appointment;
import com.airtribe.meditrack.entity.AppointmentStatus;
import com.airtribe.meditrack.entity.Bill;
import com.airtribe.meditrack.entity.BillSummary;
import com.airtribe.meditrack.entity.Doctor;
import com.airtribe.meditrack.entity.Patient;
import com.airtribe.meditrack.exception.AppointmentNotFoundException;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.util.CSVUtil;
import com.airtribe.meditrack.util.DataStore;
import com.airtribe.meditrack.util.DateUtil;
import com.airtribe.meditrack.util.IdGenerator;
import com.airtribe.meditrack.util.Validator;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Create, view, cancel appointments and generate bills.
 */
public class AppointmentService {

    private final DataStore<Appointment> store;
    private final PatientService patientService;
    private final DoctorService doctorService;

    public AppointmentService(PatientService patientService, DoctorService doctorService) {
        this.store = new DataStore<>();
        this.patientService = patientService;
        this.doctorService = doctorService;
    }

    public DataStore<Appointment> getStore() {
        return store;
    }

    public Appointment createAppointment(String patientId, String doctorId, String dateTime)
            throws InvalidDataException {
        Patient patient = patientService.getPatient(patientId);
        Doctor doctor = doctorService.getDoctor(doctorId);
        LocalDateTime when = DateUtil.parse(dateTime);
        Appointment appointment = new Appointment(
                IdGenerator.nextAppointmentId(),
                patient,
                doctor,
                when,
                AppointmentStatus.CONFIRMED
        );
        Validator.validateNotNull(appointment.getPatient(), "Patient");
        store.add(appointment);
        return appointment;
    }

    public Appointment getAppointment(String id) throws AppointmentNotFoundException {
        Appointment appointment = store.getById(id);
        if (appointment == null) {
            throw new AppointmentNotFoundException("Appointment not found: " + id);
        }
        return appointment;
    }

    public ArrayList<Appointment> viewAppointments() {
        return store.getAll();
    }

    public Appointment cancelAppointment(String id) throws AppointmentNotFoundException, InvalidDataException {
        Appointment appointment = getAppointment(id);
        appointment.setStatus(AppointmentStatus.CANCELLED);
        store.update(appointment);
        return appointment;
    }

    /**
     * Dynamic dispatch: the runtime type of the person decides which generateBill() runs.
     */
    public Bill generateBill(String appointmentId) throws AppointmentNotFoundException, InvalidDataException {
        Appointment appointment = getAppointment(appointmentId);
        if (appointment.getStatus() == AppointmentStatus.CANCELLED) {
            throw new InvalidDataException("Cannot bill a cancelled appointment");
        }
        Doctor doctor = appointment.getDoctor();
        Bill bill = doctor.generateBill();
        bill.setId(IdGenerator.nextBillId());
        bill.setPatientId(appointment.getPatient().getId());
        bill.generateBill();
        return bill;
    }

    public BillSummary generateBillSummary(String appointmentId)
            throws AppointmentNotFoundException, InvalidDataException {
        Appointment appointment = getAppointment(appointmentId);
        Bill bill = generateBill(appointmentId);
        return bill.toSummary(appointment.getPatient().getName(), appointment.getDoctor().getName());
    }

    /**
     * Appointments per doctor using streams.
     */
    public Map<String, Long> appointmentsPerDoctor() {
        return store.getAll().stream()
                .filter(Appointment::isActive)
                .collect(Collectors.groupingBy(
                        appointment -> appointment.getDoctor().getId(),
                        Collectors.counting()
                ));
    }

    public void saveToCsv() throws InvalidDataException {
        List<String> lines = new ArrayList<>();
        for (Appointment appointment : store) {
            lines.add(appointment.toCsv());
        }
        try {
            CSVUtil.writeLines(Constants.APPOINTMENTS_CSV, lines);
        } catch (IOException e) {
            throw new InvalidDataException("Failed to save appointments CSV", e);
        }
    }

    public void loadFromCsv() throws InvalidDataException {
        store.clear();
        try {
            List<String> lines = CSVUtil.readLines(Constants.APPOINTMENTS_CSV);
            for (String line : lines) {
                String[] parts = Appointment.parseCsv(line);
                Patient patient = patientService.getPatient(parts[1].trim());
                Doctor doctor = doctorService.getDoctor(parts[2].trim());
                Appointment appointment = new Appointment(
                        parts[0].trim(),
                        patient,
                        doctor,
                        DateUtil.parse(parts[3].trim()),
                        AppointmentStatus.valueOf(parts[4].trim())
                );
                store.add(appointment);
                IdGenerator.syncFromExistingId(appointment.getId());
            }
        } catch (IOException e) {
            throw new InvalidDataException("Failed to load appointments CSV", e);
        }
    }

    public void saveSerialized() throws InvalidDataException {
        try {
            Files.createDirectories(Paths.get(Constants.DATA_DIR));
            try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(Constants.APPOINTMENTS_SER))) {
                out.writeObject(store.getAll());
            }
        } catch (IOException e) {
            throw new InvalidDataException("Failed to serialize appointments", e);
        }
    }

    @SuppressWarnings("unchecked")
    public void loadSerialized() throws InvalidDataException {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(Constants.APPOINTMENTS_SER))) {
            ArrayList<Appointment> appointments = (ArrayList<Appointment>) in.readObject();
            store.clear();
            for (Appointment appointment : appointments) {
                store.add(appointment);
                IdGenerator.syncFromExistingId(appointment.getId());
            }
        } catch (IOException | ClassNotFoundException e) {
            throw new InvalidDataException("Failed to deserialize appointments", e);
        }
    }

    public HashMap<String, Appointment> asMap() {
        HashMap<String, Appointment> map = new HashMap<>();
        for (Appointment appointment : store) {
            map.put(appointment.getId(), appointment);
        }
        return map;
    }
}
