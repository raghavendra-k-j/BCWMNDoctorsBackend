package sentia.aryamba.clinic_mgmt.constants;

public class EntityPattern {

    // Username: alphanumeric with underscore and dot
    public static final String USERNAME = "^[a-zA-Z0-9._]+$";

    // Person name: supports any language characters and spaces
    public static final String PERSON_NAME_PART = "^[\\p{L}\\s]+$";

    // Indian phone: starts with 6-9, total 10 digits
    public static final String PHONE_INDIAN = "^[6-9][0-9]{9}$";

    // International phone: optional +, 7-15 digits
    public static final String PHONE_INTL = "^[+]?[0-9]{7,15}$";

    // Prevent instantiation
    private EntityPattern() {
        throw new UnsupportedOperationException("Utility class");
    }
}
