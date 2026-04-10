package com.clinic.util;

public final class Constants {

    private Constants() {
    }

    public static final String PATIENT_NOT_FOUND = "Patient not found";
    public static final String PATIENT_ALREADY_EXISTS = "Patient with this document already exists";
    public static final String PATIENT_REGISTERED = "Patient registered successfully";
    public static final String PATIENT_FOUND = "Patient found successfully";

    public static final String APPOINTMENT_SCHEDULED = "Appointment scheduled successfully";
    public static final String APPOINTMENT_CANCELLED = "Appointment cancelled successfully";
    public static final String APPOINTMENT_NOT_FOUND = "Appointment not found";
    public static final String NO_AVAILABLE_DOCTORS = "No available doctors for the requested specialty and date";

    public static final String DOCTORS_FOUND = "Doctors found successfully";
    public static final String NO_DOCTORS_FOUND = "No doctors found for the specified specialty";

    public static final String CONSULTATION_REGISTERED = "Consultation registered successfully";
    public static final String ALLERGY_REGISTERED = "Allergy registered successfully";
    public static final String HISTORY_FOUND = "Clinical history retrieved successfully";

    public static final String PRESCRIPTION_CREATED = "Prescription created successfully";
    public static final String PRESCRIPTION_ALLERGY_WARNING = "Prescription created with allergy warnings";

    public static final String LAB_TEST_REQUESTED = "Laboratory tests requested successfully";
    public static final String LAB_RESULTS_FOUND = "Laboratory results retrieved successfully";
    public static final String LAB_RESULTS_NOT_FOUND = "No laboratory results found for this patient";

    public static final String LOGIN_SUCCESS = "Login successful";
    public static final String REGISTER_SUCCESS = "User registered successfully";
    public static final String EMAIL_ALREADY_EXISTS = "Email already exists";
    public static final String INVALID_CREDENTIALS = "Invalid credentials";
    public static final String TOKEN_VALID = "Token is valid";
    public static final String TOKEN_INVALID = "Invalid or expired token";
    public static final String LOGOUT_SUCCESS = "Logout successful";

    public static final String REMINDER_PREFIX = "Reminder: You have an appointment on ";
    public static final String REMINDER_SUFFIX = ". Please arrive 15 minutes early.";

    public static final int LAB_RESULT_DAYS = 3;
}
