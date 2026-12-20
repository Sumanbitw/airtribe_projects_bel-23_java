package airtribe.projects.library_management_system.entity;

import airtribe.projects.library_management_system.util.Validator;

import java.util.Objects;

/**
 * Shared identity for people who interact with the library.
 */
public abstract class Person {

    private final String id;
    private String name;
    private String email;
    private String phone;

    protected Person(String id, String name, String email, String phone) {
        this.id = Validator.requireText(id, "Id");
        this.name = Validator.requireText(name, "Name");
        this.email = Validator.requireEmail(email);
        this.phone = Validator.requireText(phone, "Phone");
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = Validator.requireText(name, "Name");
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = Validator.requireEmail(email);
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = Validator.requireText(phone, "Phone");
    }

    public abstract String getRole();

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Person person)) {
            return false;
        }
        return id.equals(person.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
