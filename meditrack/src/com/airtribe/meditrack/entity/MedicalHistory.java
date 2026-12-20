package com.airtribe.meditrack.entity;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Nested patient history used to demonstrate deep copy.
 */
public class MedicalHistory implements Cloneable, Serializable {

    private static final long serialVersionUID = 1L;

    private ArrayList<String> notes;

    public MedicalHistory() {
        this.notes = new ArrayList<>();
    }

    public MedicalHistory(List<String> notes) {
        this.notes = new ArrayList<>(notes);
    }

    public void addNote(String note) {
        notes.add(note);
    }

    public ArrayList<String> getNotes() {
        return notes;
    }

    public void setNotes(ArrayList<String> notes) {
        this.notes = notes;
    }

    /**
     * Deep copy: clones the notes list so later edits do not affect the original.
     */
    @Override
    public MedicalHistory clone() {
        try {
            MedicalHistory copy = (MedicalHistory) super.clone();
            copy.notes = new ArrayList<>(this.notes);
            return copy;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }

    /**
     * Shallow copy: copies the object but shares the same notes list.
     */
    public MedicalHistory shallowCopy() {
        try {
            return (MedicalHistory) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }

    @Override
    public String toString() {
        return notes.toString();
    }
}
