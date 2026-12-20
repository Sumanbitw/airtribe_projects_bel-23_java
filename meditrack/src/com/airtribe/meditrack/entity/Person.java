package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.util.Validator;

/**
 * Shared person data for {@link Doctor} and {@link Patient}.
 */
public class Person extends MedicalEntity {

    private static final long serialVersionUID = 1L;

    private String name;
    private int age;
    private String phone;
    private String email;

    public Person() {
        this("Unknown", 0, "0000000000", "unknown@meditrack.local");
    }

    public Person(String name, int age, String phone, String email) {
        this(null, name, age, phone, email);
    }

    public Person(String id, String name, int age, String phone, String email) {
        super(id);
        this.name = name;
        this.age = age;
        this.phone = phone;
        this.email = email;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) throws InvalidDataException {
        Validator.validateName(name);
        this.name = name;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) throws InvalidDataException {
        Validator.validateAge(age);
        this.age = age;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) throws InvalidDataException {
        Validator.validatePhone(phone);
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) throws InvalidDataException {
        Validator.validateEmail(email);
        this.email = email;
    }

    @Override
    public String getEntityType() {
        return "Person";
    }

    @Override
    protected void printBody() {
        System.out.println("ID    : " + getId());
        System.out.println("Name  : " + name);
        System.out.println("Age   : " + age);
        System.out.println("Phone : " + phone);
        System.out.println("Email : " + email);
    }

    /**
     * Default bill for a person. Subclasses override this behavior.
     *
     * @return a bill with a zero base amount
     */
    public Bill generateBill() {
        Bill bill = new Bill(getId() + "-BILL", getId(), 0.0);
        bill.generateBill();
        return bill;
    }

    @Override
    public String toString() {
        return getEntityType() + "{id='" + getId() + "', name='" + name + "', age=" + age + "}";
    }
}
