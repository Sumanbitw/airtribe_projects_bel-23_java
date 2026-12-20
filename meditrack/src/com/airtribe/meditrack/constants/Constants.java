package com.airtribe.meditrack.constants;

/**
 * Application-wide constants. Values are initialized in a static block.
 */
public final class Constants {

    public static final double TAX_RATE;
    public static final double PATIENT_REGISTRATION_FEE;
    public static final String DATA_DIR;
    public static final String PATIENTS_CSV;
    public static final String DOCTORS_CSV;
    public static final String APPOINTMENTS_CSV;
    public static final String PATIENTS_SER;
    public static final String DOCTORS_SER;
    public static final String APPOINTMENTS_SER;
    public static final String DATE_TIME_PATTERN;
    public static final String LOAD_DATA_ARG;

    static {
        TAX_RATE = 0.18;
        PATIENT_REGISTRATION_FEE = 100.0;
        DATA_DIR = "data";
        PATIENTS_CSV = DATA_DIR + "/patients.csv";
        DOCTORS_CSV = DATA_DIR + "/doctors.csv";
        APPOINTMENTS_CSV = DATA_DIR + "/appointments.csv";
        PATIENTS_SER = DATA_DIR + "/patients.ser";
        DOCTORS_SER = DATA_DIR + "/doctors.ser";
        APPOINTMENTS_SER = DATA_DIR + "/appointments.ser";
        DATE_TIME_PATTERN = "yyyy-MM-dd HH:mm";
        LOAD_DATA_ARG = "--loadData";
    }

    private Constants() {
    }
}
