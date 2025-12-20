package sentia.aryamba.clinic_mgmt.core.utils;

import jakarta.validation.constraints.NotNull;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class IdentityMaskUtil {

    /**
     * Masks email: john.doe@example.com -> jo******e@example.com
     */
    public static String maskEmail(@NotNull String email) {
        if (!StringUtils.hasText(email) || !email.contains("@")) {
            return email;
        }

        int atIndex = email.indexOf("@");
        String localPart = email.substring(0, atIndex);
        String domainPart = email.substring(atIndex);

        // If local part is too short, just show the first letter
        if (localPart.length() <= 3) {
            return localPart.charAt(0) + "***" + domainPart;
        }

        // Reveal first 2 characters and the last character of the local part
        String start = localPart.substring(0, 2);
        String end = localPart.substring(localPart.length() - 1);
        String mask = "*".repeat(localPart.length() - 3);

        return start + mask + end + domainPart;
    }

    /**
     * Masks phone: +919876543210 -> +91*****3210
     */
    public static String maskPhone(@NotNull String phone) {
        if (!StringUtils.hasText(phone)) {
            return phone;
        }

        // Remove non-digit characters except '+' for length calculation
        String cleaned = phone.replaceAll("[^0-9+]", "");
        int length = cleaned.length();

        // If short, just mask the middle
        if (length <= 7) {
            return cleaned.charAt(0) + "****" + cleaned.substring(length - 1);
        }

        // Reveal first 3 (country/area code) and last 4 digits
        String start = cleaned.substring(0, 3);
        String end = cleaned.substring(length - 4);
        String mask = "*".repeat(length - 7);

        return start + mask + end;
    }
}