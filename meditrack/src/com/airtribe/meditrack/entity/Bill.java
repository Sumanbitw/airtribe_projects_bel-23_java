package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.constants.Constants;
import com.airtribe.meditrack.interfaces.Payable;

/**
 * Bill for a patient or consultation. Tax is applied from {@link Constants#TAX_RATE}.
 */
public class Bill extends MedicalEntity implements Payable {

    private static final long serialVersionUID = 1L;

    private String patientId;
    private double baseAmount;
    private double taxAmount;
    private double totalAmount;

    public Bill() {
        this(null, null, 0.0);
    }

    public Bill(String id, String patientId, double baseAmount) {
        super(id);
        this.patientId = patientId;
        this.baseAmount = baseAmount;
        this.taxAmount = 0.0;
        this.totalAmount = 0.0;
    }

    public String getPatientId() {
        return patientId;
    }

    public void setPatientId(String patientId) {
        this.patientId = patientId;
    }

    public double getBaseAmount() {
        return baseAmount;
    }

    public void setBaseAmount(double baseAmount) {
        this.baseAmount = baseAmount;
    }

    public double getTaxAmount() {
        return taxAmount;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    /**
     * Computes tax and total from the current base amount.
     */
    public void generateBill() {
        this.taxAmount = calculateTax(Constants.TAX_RATE);
        this.totalAmount = calculateTotal(Constants.TAX_RATE);
    }

    @Override
    public double calculateAmount() {
        return baseAmount;
    }

    @Override
    public String getEntityType() {
        return "Bill";
    }

    @Override
    protected void printBody() {
        System.out.println("Bill ID    : " + getId());
        System.out.println("Patient ID : " + patientId);
        System.out.println("Base       : " + baseAmount);
        System.out.println("Tax        : " + taxAmount);
        System.out.println("Total      : " + totalAmount);
        System.out.println("Total (int): " + toWholeRupees(totalAmount));
    }

    /**
     * Snapshot of this bill as an immutable summary.
     */
    public BillSummary toSummary(String patientName, String doctorName) {
        return new BillSummary(getId(), patientName, doctorName, baseAmount, taxAmount, totalAmount);
    }
}
