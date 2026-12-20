package com.airtribe.meditrack.entity;

import java.io.Serializable;
import java.util.Objects;

/**
 * Abstract base type for MediTrack domain objects.
 * Uses the Template Method pattern for printing: {@link #printDetails()}
 * always prints a header, then delegates the body to subclasses.
 */
public abstract class MedicalEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    private String id;

    protected MedicalEntity() {
        this.id = null;
    }

    protected MedicalEntity(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    /**
     * @return short type label such as "Doctor" or "Patient"
     */
    public abstract String getEntityType();

    /**
     * Subclasses fill in the details printed by {@link #printDetails()}.
     */
    protected abstract void printBody();

    /**
     * Template method: shared print flow with subclass-specific body.
     */
    public final void printDetails() {
        System.out.println("---- " + getEntityType() + " ----");
        printBody();
    }

    /**
     * Primitive casting helper used by billing: fee stored as double, displayed as int rupees when needed.
     *
     * @param amount decimal amount
     * @return amount truncated toward zero
     */
    protected int toWholeRupees(double amount) {
        return (int) amount;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        MedicalEntity that = (MedicalEntity) other;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass(), id);
    }

    @Override
    public String toString() {
        return getEntityType() + "{id='" + id + "'}";
    }
}
