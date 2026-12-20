package com.airtribe.meditrack.entity;

/**
 * Immutable bill snapshot. All fields are final, there are no setters,
 * and the class is thread-safe because its state cannot change after construction.
 */
public final class BillSummary {

    private final String billId;
    private final String patientName;
    private final String doctorName;
    private final double baseAmount;
    private final double taxAmount;
    private final double totalAmount;

    public BillSummary(String billId, String patientName, String doctorName,
                       double baseAmount, double taxAmount, double totalAmount) {
        this.billId = billId;
        this.patientName = patientName;
        this.doctorName = doctorName;
        this.baseAmount = baseAmount;
        this.taxAmount = taxAmount;
        this.totalAmount = totalAmount;
    }

    public String getBillId() {
        return billId;
    }

    public String getPatientName() {
        return patientName;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public double getBaseAmount() {
        return baseAmount;
    }

    public double getTaxAmount() {
        return taxAmount;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    @Override
    public String toString() {
        return "BillSummary{billId='" + billId + "', patientName='" + patientName
                + "', doctorName='" + doctorName + "', baseAmount=" + baseAmount
                + ", taxAmount=" + taxAmount + ", totalAmount=" + totalAmount + "}";
    }
}
