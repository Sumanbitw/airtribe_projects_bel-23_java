package com.airtribe.meditrack.test;

import com.airtribe.meditrack.constants.Constants;
import com.airtribe.meditrack.entity.Appointment;
import com.airtribe.meditrack.entity.AppointmentStatus;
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
import com.airtribe.meditrack.util.CSVUtil;
import com.airtribe.meditrack.util.DataStore;
import com.airtribe.meditrack.util.DateUtil;
import com.airtribe.meditrack.util.IdGenerator;
import com.airtribe.meditrack.util.Validator;

import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Manual test runner. Prints PASS or FAIL for each check.
 */
public class TestRunner {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        testValidation();
        testCrudAndSearchOverloads();
        testAppointmentAndBilling();
        testDynamicDispatch();
        testDeepVsShallowCopy();
        testImmutableSummary();
        testEqualsAndHashCode();
        testCsvAndDateUtil();
        testStreams();
        testExceptions();
        testConcurrency();
        testPersistence();

        System.out.println();
        System.out.println("Passed: " + passed + "  Failed: " + failed);
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void testValidation() {
        try {
            Validator.validateName("A");
            fail("short name should be rejected");
        } catch (InvalidDataException e) {
            pass("Validator rejects short name");
        }
        try {
            Validator.validatePhone("123");
            fail("invalid phone should be rejected");
        } catch (InvalidDataException e) {
            pass("Validator rejects invalid phone");
        }
        check(Constants.TAX_RATE == 0.18, "static block initialized tax rate");
    }

    private static void testCrudAndSearchOverloads() {
        try {
            PatientService patients = new PatientService();
            Patient first = patients.addPatient("Anita Sharma", 32, "9000000001", "anita@mail.com", "B+");
            patients.addPatient("Ravi Kumar", 32, "9000000002", "ravi@mail.com", "O+");
            patients.addPatient("Anita Rao", 40, "9000000003", "anita.rao@mail.com", "A+");

            check(patients.searchPatient(first.getId()).getName().equals("Anita Sharma"),
                    "searchPatient by ID");
            check(patients.searchPatient("Anita", true).size() == 2, "searchPatient by name");
            check(patients.searchPatient(32).size() == 2, "searchPatient by age");

            patients.updatePatient(first.getId(), "Anita S", 33, "9000000001", "anita@mail.com", "B+");
            check(patients.getPatient(first.getId()).getAge() == 33, "update patient");
            patients.deletePatient(first.getId());
            try {
                patients.getPatient(first.getId());
                fail("deleted patient should not be found");
            } catch (InvalidDataException e) {
                pass("delete patient");
            }

            DoctorService doctors = new DoctorService();
            Doctor doctor = doctors.addDoctor("Dr Mehta", 50, "9111111111", "mehta@mail.com",
                    Specialization.CARDIOLOGY, 800.0);
            check(doctors.getDoctor(doctor.getId()).getSpecialization() == Specialization.CARDIOLOGY,
                    "add and get doctor");
            doctors.updateDoctor(doctor.getId(), "Dr Mehta", 51, "9111111111", "mehta@mail.com",
                    Specialization.CARDIOLOGY, 850.0);
            check(doctors.getDoctor(doctor.getId()).getConsultationFee() == 850.0, "update doctor");
        } catch (InvalidDataException e) {
            fail("CRUD/search threw: " + e.getMessage());
        }
    }

    private static void testAppointmentAndBilling() {
        try {
            PatientService patients = new PatientService();
            DoctorService doctors = new DoctorService();
            AppointmentService appointments = new AppointmentService(patients, doctors);
            Patient patient = patients.addPatient("Kiran Das", 29, "9222222222", "kiran@mail.com", "AB+");
            Doctor doctor = doctors.addDoctor("Dr Sen", 44, "9333333333", "sen@mail.com",
                    Specialization.DERMATOLOGY, 600.0);
            Appointment appointment = appointments.createAppointment(
                    patient.getId(), doctor.getId(), "2026-12-21 10:30");
            check(appointment.getStatus() == AppointmentStatus.CONFIRMED, "create appointment");
            check(appointments.viewAppointments().size() == 1, "view appointments");

            Bill bill = appointments.generateBill(appointment.getId());
            check(bill.getTotalAmount() > bill.getBaseAmount(), "bill includes tax");

            appointments.cancelAppointment(appointment.getId());
            check(appointments.getAppointment(appointment.getId()).getStatus() == AppointmentStatus.CANCELLED,
                    "cancel appointment");
        } catch (Exception e) {
            fail("appointment/billing threw: " + e.getMessage());
        }
    }

    private static void testDynamicDispatch() {
        Person doctor = new Doctor("D1", "Dr Roy", 40, "9444444444", "roy@mail.com",
                Specialization.GENERAL, 400.0);
        Person patient = new Patient("P1", "Neha", 25, "9555555555", "neha@mail.com", "O-", null);
        Bill doctorBill = doctor.generateBill();
        Bill patientBill = patient.generateBill();
        check(doctorBill.getBaseAmount() == 400.0, "dynamic dispatch uses Doctor.generateBill");
        check(patientBill.getBaseAmount() == Constants.PATIENT_REGISTRATION_FEE,
                "dynamic dispatch uses Patient.generateBill");
    }

    private static void testDeepVsShallowCopy() {
        try {
            Patient original = new Patient("Copy Patient", 30, "9666666666", "copy@mail.com", "B-");
            original.setId("P-COPY");
            original.getHistory().addNote("Asthma");
            Patient deep = original.clone();
            Patient shallow = original.shallowCopy();
            original.getHistory().addNote("Changed");
            check(deep.getHistory().getNotes().size() == 1, "deep copy isolates nested history");
            check(shallow.getHistory().getNotes().size() == 2, "shallow copy shares nested history");

            Doctor doctor = new Doctor("D-COPY", "Dr Copy", 41, "9777777777", "dcopy@mail.com",
                    Specialization.PEDIATRICS, 350.0);
            Appointment appointment = new Appointment("A-COPY", original, doctor,
                    DateUtil.parse("2026-12-22 09:00"), AppointmentStatus.PENDING);
            Appointment cloned = appointment.clone();
            original.setName("Changed Name");
            check("Copy Patient".equals(cloned.getPatient().getName()),
                    "appointment clone deep-copies patient");
        } catch (InvalidDataException e) {
            fail("clone test threw: " + e.getMessage());
        }
    }

    private static void testImmutableSummary() {
        BillSummary summary = new BillSummary("B1", "Pat", "Doc", 100.0, 18.0, 118.0);
        check(summary.getTotalAmount() == 118.0, "BillSummary exposes totals");
        check(summary.getClass().getDeclaredFields().length == 6, "BillSummary has only declared fields");
    }

    private static void testEqualsAndHashCode() {
        Patient a = new Patient("Same", 20, "9888888888", "same@mail.com", "A+");
        a.setId("P-EQ");
        Patient b = new Patient("Other", 21, "9888888889", "other@mail.com", "B+");
        b.setId("P-EQ");
        check(a.equals(b) && a.hashCode() == b.hashCode(), "equals/hashCode based on id");
        DataStore<Patient> store = new DataStore<>();
        store.add(a);
        Iterator<Patient> iterator = store.iterator();
        check(iterator.hasNext() && iterator.next().getId().equals("P-EQ"), "DataStore iterator");
    }

    private static void testCsvAndDateUtil() {
        String[] parts = CSVUtil.split("P1,Anita,32");
        check(parts.length == 3 && "Anita".equals(parts[1]), "CSVUtil uses String.split");
        try {
            check("2026-12-21 10:30".equals(DateUtil.format(DateUtil.parse("2026-12-21 10:30"))),
                    "DateUtil parse/format");
        } catch (InvalidDataException e) {
            fail("DateUtil threw: " + e.getMessage());
        }
    }

    private static void testStreams() {
        try {
            DoctorService doctors = new DoctorService();
            doctors.addDoctor("Dr A", 40, "9000000011", "a@mail.com", Specialization.NEUROLOGY, 1000.0);
            doctors.addDoctor("Dr B", 41, "9000000012", "b@mail.com", Specialization.NEUROLOGY, 500.0);
            doctors.addDoctor("Dr C", 42, "9000000013", "c@mail.com", Specialization.GENERAL, 300.0);
            List<Doctor> neuro = doctors.filterBySpecialization(Specialization.NEUROLOGY);
            check(neuro.size() == 2, "stream filter by specialization");
            check(doctors.averageFee() > 0, "stream average fee");

            PatientService patients = new PatientService();
            AppointmentService appointments = new AppointmentService(patients, doctors);
            Patient patient = patients.addPatient("Stream Patient", 27, "9000000014", "sp@mail.com", "O+");
            appointments.createAppointment(patient.getId(), neuro.get(0).getId(), "2026-12-23 11:00");
            Map<String, Long> counts = appointments.appointmentsPerDoctor();
            check(counts.getOrDefault(neuro.get(0).getId(), 0L) == 1L, "stream appointments per doctor");
        } catch (InvalidDataException e) {
            fail("streams threw: " + e.getMessage());
        }
    }

    private static void testExceptions() {
        AppointmentService appointments = new AppointmentService(new PatientService(), new DoctorService());
        try {
            appointments.getAppointment("missing");
            fail("missing appointment should throw");
        } catch (AppointmentNotFoundException e) {
            pass("AppointmentNotFoundException");
        }
        try {
            DateUtil.parse("not-a-date");
            fail("bad date should throw");
        } catch (InvalidDataException e) {
            check(e.getCause() != null, "InvalidDataException chains the parse cause");
        }
    }

    private static void testConcurrency() {
        AtomicInteger atomic = new AtomicInteger(0);
        final int[] locked = {0};
        Thread t1 = new Thread(() -> {
            for (int i = 0; i < 1000; i++) {
                atomic.incrementAndGet();
                synchronized (locked) {
                    locked[0]++;
                }
            }
        });
        Thread t2 = new Thread(() -> {
            for (int i = 0; i < 1000; i++) {
                atomic.incrementAndGet();
                synchronized (locked) {
                    locked[0]++;
                }
            }
        });
        t1.start();
        t2.start();
        try {
            t1.join();
            t2.join();
        } catch (InterruptedException e) {
            fail("concurrency interrupted");
            return;
        }
        check(atomic.get() == 2000, "AtomicInteger increments from two threads");
        check(locked[0] == 2000, "synchronized block protects shared counter");

        final boolean[] fired = {false};
        Timer timer = new Timer();
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                fired[0] = true;
            }
        }, 50);
        try {
            Thread.sleep(200);
        } catch (InterruptedException e) {
            fail("timer wait interrupted");
        }
        timer.cancel();
        check(fired[0], "TimerTask ran");
        check(IdGenerator.nextPatientId().startsWith("P"), "IdGenerator uses AtomicInteger counters");
    }

    private static void testPersistence() {
        try {
            PatientService patients = new PatientService();
            DoctorService doctors = new DoctorService();
            AppointmentService appointments = new AppointmentService(patients, doctors);
            Patient patient = patients.addPatient("File Patient", 31, "9000000021", "file@mail.com", "A-");
            Doctor doctor = doctors.addDoctor("Dr File", 48, "9000000022", "dfile@mail.com",
                    Specialization.ORTHOPEDICS, 700.0);
            appointments.createAppointment(patient.getId(), doctor.getId(), "2026-12-24 16:00");
            patients.saveToCsv();
            doctors.saveToCsv();
            appointments.saveToCsv();
            patients.saveSerialized();
            doctors.saveSerialized();
            appointments.saveSerialized();

            PatientService loadedPatients = new PatientService();
            DoctorService loadedDoctors = new DoctorService();
            AppointmentService loadedAppointments = new AppointmentService(loadedPatients, loadedDoctors);
            loadedPatients.loadFromCsv();
            loadedDoctors.loadFromCsv();
            loadedAppointments.loadFromCsv();
            check(loadedPatients.getPatient(patient.getId()).getName().equals("File Patient"),
                    "CSV load restores patient");
            check(loadedAppointments.viewAppointments().size() >= 1, "CSV load restores appointment");

            PatientService deserialized = new PatientService();
            deserialized.loadSerialized();
            check(deserialized.getStore().size() >= 1, "serialization restores patients");
        } catch (Exception e) {
            fail("persistence threw: " + e.getMessage());
        }
    }

    private static void check(boolean condition, String message) {
        if (condition) {
            pass(message);
        } else {
            fail(message);
        }
    }

    private static void pass(String message) {
        passed++;
        System.out.println("PASS: " + message);
    }

    private static void fail(String message) {
        failed++;
        System.out.println("FAIL: " + message);
    }
}
