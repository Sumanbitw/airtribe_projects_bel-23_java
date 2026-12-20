package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.constants.Constants;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.util.DateUtil;
import com.airtribe.meditrack.util.Validator;

import java.time.LocalDateTime;

/**
 * Appointment linking a patient and a doctor.
 * {@link #clone()} deep-copies nested patient and doctor objects.
 */
public class Appointment extends MedicalEntity implements Cloneable {

    private static final long serialVersionUID = 1L;

    private Patient patient;
    private Doctor doctor;
    private LocalDateTime appointmentTime;
    private AppointmentStatus status;

    public Appointment() {
        this.status = AppointmentStatus.PENDING;
    }

    public Appointment(String id, Patient patient, Doctor doctor,
                       LocalDateTime appointmentTime, AppointmentStatus status) {
        super(id);
        this.patient = patient;
        this.doctor = doctor;
        this.appointmentTime = appointmentTime;
        this.status = status;
    }

    public Patient getPatient() {
        return patient;
    }

    public void setPatient(Patient patient) throws InvalidDataException {
        Validator.validateNotNull(patient, "Patient");
        this.patient = patient;
    }

    public Doctor getDoctor() {
        return doctor;
    }

    public void setDoctor(Doctor doctor) throws InvalidDataException {
        Validator.validateNotNull(doctor, "Doctor");
        this.doctor = doctor;
    }

    public LocalDateTime getAppointmentTime() {
        return appointmentTime;
    }

    public void setAppointmentTime(LocalDateTime appointmentTime) throws InvalidDataException {
        Validator.validateNotNull(appointmentTime, "Appointment time");
        this.appointmentTime = appointmentTime;
    }

    public AppointmentStatus getStatus() {
        return status;
    }

    public void setStatus(AppointmentStatus status) throws InvalidDataException {
        Validator.validateNotNull(status, "Appointment status");
        this.status = status;
    }

    @Override
    public String getEntityType() {
        return "Appointment";
    }

    @Override
    protected void printBody() {
        System.out.println("ID      : " + getId());
        System.out.println("Patient : " + (patient == null ? "-" : patient.getName() + " (" + patient.getId() + ")"));
        System.out.println("Doctor  : " + (doctor == null ? "-" : doctor.getName() + " (" + doctor.getId() + ")"));
        System.out.println("When    : " + DateUtil.format(appointmentTime));
        System.out.println("Status  : " + status);
    }

    /**
     * Deep copy: nested patient and doctor are cloned so later edits stay isolated.
     */
    @Override
    public Appointment clone() {
        try {
            Appointment copy = (Appointment) super.clone();
            copy.patient = this.patient == null ? null : this.patient.clone();
            copy.doctor = this.doctor == null ? null : this.doctor.clone();
            return copy;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }

    /**
     * Shallow copy: nested patient and doctor references are shared.
     */
    public Appointment shallowCopy() {
        try {
            return (Appointment) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }

    /**
     * CSV row: id,patientId,doctorId,dateTime,status
     */
    public String toCsv() {
        return getId() + "," + patient.getId() + "," + doctor.getId() + ","
                + DateUtil.format(appointmentTime) + "," + status.name();
    }

    public static String[] parseCsv(String line) throws InvalidDataException {
        String[] parts = line.split(",");
        if (parts.length != 5) {
            throw new InvalidDataException("Invalid appointment CSV row: " + line);
        }
        return parts;
    }

    public String formattedTime() {
        return DateUtil.format(appointmentTime);
    }

    public boolean isActive() {
        return status != AppointmentStatus.CANCELLED;
    }

    public String taxHint() {
        return "Tax rate in use: " + Constants.TAX_RATE;
    }
}
