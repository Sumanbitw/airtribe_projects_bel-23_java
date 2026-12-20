package com.airtribe.meditrack.interfaces;

/**
 * Marks an object that can compute a payable amount.
 */
public interface Payable {

    /**
     * @return base amount before tax
     */
    double calculateAmount();

    /**
     * Default tax calculation using the supplied rate.
     *
     * @param taxRate tax rate as a fraction, for example 0.18
     * @return tax amount
     */
    default double calculateTax(double taxRate) {
        return calculateAmount() * taxRate;
    }

    /**
     * Default total calculation: base amount plus tax.
     *
     * @param taxRate tax rate as a fraction
     * @return total payable amount
     */
    default double calculateTotal(double taxRate) {
        return calculateAmount() + calculateTax(taxRate);
    }
}
