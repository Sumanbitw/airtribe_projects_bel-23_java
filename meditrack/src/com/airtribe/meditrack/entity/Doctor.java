package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.constants.Constants;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.interfaces.Searchable;
import com.airtribe.meditrack.util.Validator;

/**
 * Doctor is a {@link Person} with a specialization and consultation fee.
 */
public class Doctor extends Person implements Searchable, Cloneable {

    private static final long serialVersionUID = 1L;

    private Specialization specialization;
    private double consultationFee;

    public Doctor() {
        this("Unknown Doctor", 30, "0000000000", "doctor@meditrack.local",
                Specialization.GENERAL, 0.0);
    }

    public Doctor(String name, int age, String phone, String email,
                  Specialization specialization, double consultationFee) {
        this(null, name, age, phone, email, specialization, consultationFee);
    }

    public Doctor(String id, String name, int age, String phone, String email,
                  Specialization specialization, double consultationFee) {
        super(id, name, age, phone, email);
        this.specialization = specialization;
        this.consultationFee = consultationFee;
    }

    public Specialization getSpecialization() {
        return specialization;
    }

    public void setSpecialization(Specialization specialization) throws InvalidDataException {
        Validator.validateNotNull(specialization, "Specialization");
        this.specialization = specialization;
    }

    public double getConsultationFee() {
        return consultationFee;
    }

    public void setConsultationFee(double consultationFee) throws InvalidDataException {
        Validator.validateFee(consultationFee);
        this.consultationFee = consultationFee;
    }

    @Override
    public String getEntityType() {
        return "Doctor";
    }

    @Override
    protected void printBody() {
        super.printBody();
        System.out.println("Specialization : " + specialization);
        System.out.println("Fee            : " + consultationFee);
        System.out.println("Fee (int cast) : " + toWholeRupees(consultationFee));
    }

    /**
     * Consultation bill based on this doctor's fee.
     */
    @Override
    public Bill generateBill() {
        Bill bill = new Bill(getId() + "-BILL", getId(), consultationFee);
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
                || (specialization != null && specialization.name().toLowerCase().contains(needle));
    }

    @Override
    public Doctor clone() {
        try {
            return (Doctor) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }

    /**
     * CSV row: id,name,age,phone,email,specialization,fee
     */
    public String toCsv() {
        return getId() + "," + getName() + "," + getAge() + "," + getPhone() + ","
                + getEmail() + "," + specialization.name() + "," + consultationFee;
    }

    public static Doctor fromCsv(String line) throws InvalidDataException {
        String[] parts = line.split(",");
        if (parts.length != 7) {
            throw new InvalidDataException("Invalid doctor CSV row: " + line);
        }
        try {
            Doctor doctor = new Doctor(
                    parts[0].trim(),
                    parts[1].trim(),
                    Integer.parseInt(parts[2].trim()),
                    parts[3].trim(),
                    parts[4].trim(),
                    Specialization.valueOf(parts[5].trim()),
                    Double.parseDouble(parts[6].trim())
            );
            Validator.validateDoctor(doctor);
            return doctor;
        } catch (RuntimeException e) {
            throw new InvalidDataException("Failed to parse doctor CSV row: " + line, e);
        }
    }

    /**
     * Tax-inclusive consultation total, shown for Payable-style billing.
     */
    public double consultationTotalWithTax() {
        double fee = consultationFee;
        double tax = fee * Constants.TAX_RATE;
        return fee + tax;
    }
}
