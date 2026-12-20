package com.airtribe.meditrack.service;

import com.airtribe.meditrack.constants.Constants;
import com.airtribe.meditrack.entity.Patient;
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
import java.util.Iterator;
import java.util.List;

/**
 * CRUD, search, and persistence for patients.
 */
public class PatientService {

    private final DataStore<Patient> store;

    public PatientService() {
        this.store = new DataStore<>();
    }

    public PatientService(DataStore<Patient> store) {
        this.store = store;
    }

    public DataStore<Patient> getStore() {
        return store;
    }

    public Patient addPatient(String name, int age, String phone, String email, String bloodGroup)
            throws InvalidDataException {
        Patient patient = new Patient(name, age, phone, email, bloodGroup);
        Validator.validatePatient(patient);
        patient.setId(IdGenerator.nextPatientId());
        store.add(patient);
        return patient;
    }

    public Patient getPatient(String id) throws InvalidDataException {
        Patient patient = store.getById(id);
        if (patient == null) {
            throw new InvalidDataException("Patient not found: " + id);
        }
        return patient;
    }

    public ArrayList<Patient> getAllPatients() {
        ArrayList<Patient> patients = store.getAll();
        patients.sort(Comparator.comparing(Patient::getName));
        return patients;
    }

    public Patient updatePatient(String id, String name, int age, String phone, String email, String bloodGroup)
            throws InvalidDataException {
        Patient patient = getPatient(id);
        patient.setName(name);
        patient.setAge(age);
        patient.setPhone(phone);
        patient.setEmail(email);
        patient.setBloodGroup(bloodGroup);
        Validator.validatePatient(patient);
        store.update(patient);
        return patient;
    }

    public void deletePatient(String id) throws InvalidDataException {
        if (!store.remove(id)) {
            throw new InvalidDataException("Patient not found: " + id);
        }
    }

    /**
     * Search by patient id.
     */
    public Patient searchPatient(String id) throws InvalidDataException {
        return getPatient(id);
    }

    /**
     * Search by patient name. The boolean flag distinguishes this overload from id search.
     */
    public ArrayList<Patient> searchPatient(String name, boolean byName) {
        ArrayList<Patient> matches = new ArrayList<>();
        if (!byName) {
            Patient byId = store.getById(name);
            if (byId != null) {
                matches.add(byId);
            }
            return matches;
        }
        Iterator<Patient> iterator = store.iterator();
        while (iterator.hasNext()) {
            Patient patient = iterator.next();
            if (patient.getName() != null && patient.getName().toLowerCase().contains(name.toLowerCase())) {
                matches.add(patient);
            }
        }
        return matches;
    }

    /**
     * Search by patient age.
     */
    public ArrayList<Patient> searchPatient(int age) {
        ArrayList<Patient> matches = new ArrayList<>();
        for (Patient patient : store) {
            if (patient.getAge() == age) {
                matches.add(patient);
            }
        }
        return matches;
    }

    public void saveToCsv() throws InvalidDataException {
        List<String> lines = new ArrayList<>();
        for (Patient patient : store) {
            lines.add(patient.toCsv());
        }
        try {
            CSVUtil.writeLines(Constants.PATIENTS_CSV, lines);
        } catch (IOException e) {
            throw new InvalidDataException("Failed to save patients CSV", e);
        }
    }

    public void loadFromCsv() throws InvalidDataException {
        store.clear();
        try {
            List<String> lines = CSVUtil.readLines(Constants.PATIENTS_CSV);
            for (String line : lines) {
                Patient patient = Patient.fromCsv(line);
                store.add(patient);
                IdGenerator.syncFromExistingId(patient.getId());
            }
        } catch (IOException e) {
            throw new InvalidDataException("Failed to load patients CSV", e);
        }
    }

    public void saveSerialized() throws InvalidDataException {
        try {
            Files.createDirectories(Paths.get(Constants.DATA_DIR));
            try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(Constants.PATIENTS_SER))) {
                out.writeObject(store.getAll());
            }
        } catch (IOException e) {
            throw new InvalidDataException("Failed to serialize patients", e);
        }
    }

    @SuppressWarnings("unchecked")
    public void loadSerialized() throws InvalidDataException {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(Constants.PATIENTS_SER))) {
            ArrayList<Patient> patients = (ArrayList<Patient>) in.readObject();
            store.clear();
            for (Patient patient : patients) {
                store.add(patient);
                IdGenerator.syncFromExistingId(patient.getId());
            }
        } catch (IOException | ClassNotFoundException e) {
            throw new InvalidDataException("Failed to deserialize patients", e);
        }
    }
}
