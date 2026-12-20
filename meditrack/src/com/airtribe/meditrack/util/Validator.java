package com.airtribe.meditrack.util;

import com.airtribe.meditrack.entity.Doctor;
import com.airtribe.meditrack.entity.Patient;
import com.airtribe.meditrack.exception.InvalidDataException;

/**
 * Centralized validation for MediTrack input.
 */
public final class Validator {

    private Validator() {
    }

    public static void validateNotNull(Object value, String fieldName) throws InvalidDataException {
        if (value == null) {
            throw new InvalidDataException(fieldName + " cannot be null");
        }
    }

    public static void validateNotBlank(String value, String fieldName) throws InvalidDataException {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidDataException(fieldName + " cannot be blank");
        }
        if (value.contains(",")) {
            throw new InvalidDataException(fieldName + " cannot contain a comma");
        }
    }

    public static void validateName(String name) throws InvalidDataException {
        validateNotBlank(name, "Name");
        if (name.trim().length() < 2) {
            throw new InvalidDataException("Name must be at least 2 characters");
        }
    }

    public static void validateAge(int age) throws InvalidDataException {
        if (age < 0 || age > 130) {
            throw new InvalidDataException("Age must be between 0 and 130");
        }
    }

    public static void validatePhone(String phone) throws InvalidDataException {
        validateNotBlank(phone, "Phone");
        if (!phone.matches("\\d{10}")) {
            throw new InvalidDataException("Phone must be 10 digits");
        }
    }

    public static void validateEmail(String email) throws InvalidDataException {
        validateNotBlank(email, "Email");
        if (!email.contains("@") || !email.contains(".")) {
            throw new InvalidDataException("Email is invalid");
        }
    }

    public static void validateFee(double fee) throws InvalidDataException {
        if (fee < 0) {
            throw new InvalidDataException("Fee cannot be negative");
        }
    }

    public static void validatePatient(Patient patient) throws InvalidDataException {
        validateNotNull(patient, "Patient");
        validateName(patient.getName());
        validateAge(patient.getAge());
        validatePhone(patient.getPhone());
        validateEmail(patient.getEmail());
        validateNotBlank(patient.getBloodGroup(), "Blood group");
    }

    public static void validateDoctor(Doctor doctor) throws InvalidDataException {
        validateNotNull(doctor, "Doctor");
        validateName(doctor.getName());
        validateAge(doctor.getAge());
        validatePhone(doctor.getPhone());
        validateEmail(doctor.getEmail());
        validateNotNull(doctor.getSpecialization(), "Specialization");
        validateFee(doctor.getConsultationFee());
    }
}
