package sentia.aryamba.clinic_mgmt.core.utils;

public class AppStrFormatter {


    /**
     * Formats the first name, last name and salutation into full name
     * Example: ("Rahul", "Sharma", "Dr") -> "Dr. Rahul Sharma"
     * Example: ("Sanjana", "Sharma", null) -> "Sanjana Sharma"
     * Example: ("Sanjana", null, null) -> "Sanjana"
     * Example: ("Sanjana", null, "Ms") -> "Ms. Sanjana"
     * Code Review: COMPLETED
     */
    public static String fullName(String firstName, String lastName, String salutation) {
        StringBuilder sb = new StringBuilder();
        if (salutation != null && !salutation.isBlank()) {
            sb.append(salutation.trim());
            if (!salutation.trim().endsWith(".")) {
                sb.append(".");
            }
            sb.append(" ");
        }
        sb.append(firstName);
        if (lastName != null && !lastName.isBlank()) {
            sb.append(" ").append(lastName);
        }
        return sb.toString();
    }
}
