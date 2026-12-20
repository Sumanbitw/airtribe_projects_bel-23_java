package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.constants.Constants;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.interfaces.Searchable;
import com.airtribe.meditrack.util.Validator;

/**
 * Patient is a {@link Person} with blood group and nested medical history.
 * {@link #clone()} performs a deep copy of the nested history.
 */
public class Patient extends Person implements Searchable, Cloneable {

    private static final long serialVersionUID = 1L;

    private String bloodGroup;
    private MedicalHistory history;

    public Patient() {
        this("Unknown Patient", 0, "0000000000", "patient@meditrack.local", "NA");
    }

    public Patient(String name, int age, String phone, String email, String bloodGroup) {
        this(null, name, age, phone, email, bloodGroup, new MedicalHistory());
    }

    public Patient(String id, String name, int age, String phone, String email,
                   String bloodGroup, MedicalHistory history) {
        super(id, name, age, phone, email);
        this.bloodGroup = bloodGroup;
        this.history = history == null ? new MedicalHistory() : history;
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public void setBloodGroup(String bloodGroup) throws InvalidDataException {
        Validator.validateNotBlank(bloodGroup, "Blood group");
        this.bloodGroup = bloodGroup;
    }

    public MedicalHistory getHistory() {
        return history;
    }

    public void setHistory(MedicalHistory history) {
        this.history = history;
    }

    @Override
    public String getEntityType() {
        return "Patient";
    }

    @Override
    protected void printBody() {
        super.printBody();
        System.out.println("Blood group : " + bloodGroup);
        System.out.println("History     : " + history);
    }

    /**
     * Registration bill for a patient.
     */
    @Override
    public Bill generateBill() {
        Bill bill = new Bill(getId() + "-BILL", getId(), Constants.PATIENT_REGISTRATION_FEE);
        bill.generateBill();
        return bill;
    }

    @Override
    public boolean matches(String keyword) {
        if (keyword == null) {
            return false;
        }
        String needle = keyword.toLowerCase();
        return (getId() != null && getId().toLowerCase().contains(needle))
                || (getName() != null && getName().toLowerCase().contains(needle))
                || (bloodGroup != null && bloodGroup.toLowerCase().contains(needle));
    }

    /**
     * Deep copy: nested {@link MedicalHistory} is cloned as well.
     */
    @Override
    public Patient clone() {
        try {
            Patient copy = (Patient) super.clone();
            copy.history = this.history == null ? null : this.history.clone();
            return copy;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }

    /**
     * Shallow copy: nested history reference is shared with the original.
     */
    public Patient shallowCopy() {
        try {
            return (Patient) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }

    /**
     * CSV row: id,name,age,phone,email,bloodGroup,notesJoinedByPipe
     */
    public String toCsv() {
        String notes = String.join("|", history.getNotes());
        return getId() + "," + getName() + "," + getAge() + "," + getPhone() + ","
                + getEmail() + "," + bloodGroup + "," + notes;
    }

    public static Patient fromCsv(String line) throws InvalidDataException {
        String[] parts = line.split(",", -1);
        if (parts.length < 6) {
            throw new InvalidDataException("Invalid patient CSV row: " + line);
        }
        try {
            MedicalHistory history = new MedicalHistory();
            if (parts.length >= 7 && !parts[6].trim().isEmpty()) {
                String[] notes = parts[6].split("\\|");
                for (String note : notes) {
                    if (!note.trim().isEmpty()) {
                        history.addNote(note.trim());
                    }
                }
            }
            Patient patient = new Patient(
                    parts[0].trim(),
                    parts[1].trim(),
                    Integer.parseInt(parts[2].trim()),
                    parts[3].trim(),
                    parts[4].trim(),
                    parts[5].trim(),
                    history
            );
            Validator.validatePatient(patient);
            return patient;
        } catch (RuntimeException e) {
            throw new InvalidDataException("Failed to parse patient CSV row: " + line, e);
        }
    }
}
