package com.airtribe.meditrack.service;

import com.airtribe.meditrack.constants.Constants;
import com.airtribe.meditrack.entity.Doctor;
import com.airtribe.meditrack.entity.Specialization;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.util.CSVUtil;
import com.airtribe.meditrack.util.DataStore;
import com.airtribe.meditrack.util.IdGenerator;
import com.airtribe.meditrack.util.Validator;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * CRUD, search, analytics, and persistence for doctors.
 */
public class DoctorService {

    private final DataStore<Doctor> store;

    public DoctorService() {
        this.store = new DataStore<>();
    }

    public DoctorService(DataStore<Doctor> store) {
        this.store = store;
    }

    public DataStore<Doctor> getStore() {
        return store;
    }

    public Doctor addDoctor(String name, int age, String phone, String email,
                            Specialization specialization, double fee) throws InvalidDataException {
        Doctor doctor = new Doctor(name, age, phone, email, specialization, fee);
        Validator.validateDoctor(doctor);
        doctor.setId(IdGenerator.nextDoctorId());
        store.add(doctor);
        return doctor;
    }

    public Doctor getDoctor(String id) throws InvalidDataException {
        Doctor doctor = store.getById(id);
        if (doctor == null) {
            throw new InvalidDataException("Doctor not found: " + id);
        }
        return doctor;
    }

    public ArrayList<Doctor> getAllDoctors() {
        ArrayList<Doctor> doctors = store.getAll();
        doctors.sort(Comparator.comparing(Doctor::getName));
        return doctors;
    }

    public Doctor updateDoctor(String id, String name, int age, String phone, String email,
                               Specialization specialization, double fee) throws InvalidDataException {
        Doctor doctor = getDoctor(id);
        doctor.setName(name);
        doctor.setAge(age);
        doctor.setPhone(phone);
        doctor.setEmail(email);
        doctor.setSpecialization(specialization);
        doctor.setConsultationFee(fee);
        Validator.validateDoctor(doctor);
        store.update(doctor);
        return doctor;
    }

    public void deleteDoctor(String id) throws InvalidDataException {
        if (!store.remove(id)) {
            throw new InvalidDataException("Doctor not found: " + id);
        }
    }

    public ArrayList<Doctor> searchDoctor(String keyword) {
        ArrayList<Doctor> matches = new ArrayList<>();
        for (Doctor doctor : store) {
            if (doctor.matchesOrEmpty(keyword)) {
                matches.add(doctor);
            }
        }
        return matches;
    }

    /**
     * Filter doctors by specialization using streams and lambdas.
     */
    public List<Doctor> filterBySpecialization(Specialization specialization) {
        return store.getAll().stream()
                .filter(doctor -> doctor.getSpecialization() == specialization)
                .collect(Collectors.toList());
    }

    /**
     * Average consultation fee using streams.
     */
    public double averageFee() {
        return store.getAll().stream()
                .mapToDouble(Doctor::getConsultationFee)
                .average()
                .orElse(0.0);
    }

    public void saveToCsv() throws InvalidDataException {
        List<String> lines = new ArrayList<>();
        for (Doctor doctor : store) {
            lines.add(doctor.toCsv());
        }
        try {
            CSVUtil.writeLines(Constants.DOCTORS_CSV, lines);
        } catch (IOException e) {
            throw new InvalidDataException("Failed to save doctors CSV", e);
        }
    }

    public void loadFromCsv() throws InvalidDataException {
        store.clear();
        try {
            List<String> lines = CSVUtil.readLines(Constants.DOCTORS_CSV);
            for (String line : lines) {
                Doctor doctor = Doctor.fromCsv(line);
                store.add(doctor);
                IdGenerator.syncFromExistingId(doctor.getId());
            }
        } catch (IOException e) {
            throw new InvalidDataException("Failed to load doctors CSV", e);
        }
    }

    public void saveSerialized() throws InvalidDataException {
        try {
            Files.createDirectories(Paths.get(Constants.DATA_DIR));
            try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(Constants.DOCTORS_SER))) {
                out.writeObject(store.getAll());
            }
        } catch (IOException e) {
            throw new InvalidDataException("Failed to serialize doctors", e);
        }
    }

    @SuppressWarnings("unchecked")
    public void loadSerialized() throws InvalidDataException {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(Constants.DOCTORS_SER))) {
            ArrayList<Doctor> doctors = (ArrayList<Doctor>) in.readObject();
            store.clear();
            for (Doctor doctor : doctors) {
                store.add(doctor);
                IdGenerator.syncFromExistingId(doctor.getId());
            }
        } catch (IOException | ClassNotFoundException e) {
            throw new InvalidDataException("Failed to deserialize doctors", e);
        }
    }
}
