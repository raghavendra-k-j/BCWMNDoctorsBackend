package sentia.aryamba.clinic_mgmt.core.utils;

import org.apache.commons.lang3.StringUtils;
import sentia.aryamba.clinic_mgmt.modules.commons.models.IdentifierType;

/**
 * Utility class for identifier type detection and masking.
 */
public final class IdentifierUtil {

    private IdentifierUtil() {
    }

    /** Determines the type of identifier (EMAIL, PHONE). Returns null if blank. */
    public static IdentifierType getIdentifierType(String identifier) {
        if (looksLikeEmail(identifier)) {
            return IdentifierType.EMAIL;
        }
        if (looksLikePhone(identifier)) {
            return IdentifierType.PHONE;
        }
        return null;
    }

    /** Returns true if identifier contains '@'. */
    public static boolean looksLikeEmail(String identifier) {
        return StringUtils.isNotBlank(identifier) && identifier.contains("@");
    }

    /** Returns true if identifier is numeric after stripping phone formatting. */
    public static boolean looksLikePhone(String identifier) {
        if (StringUtils.isBlank(identifier)) {
            return false;
        }
        String stripped = StringUtils.replaceEach(
                identifier,
                new String[]{"+", " ", "-", "(", ")"},
                new String[]{"", "", "", "", ""}
        );
        return StringUtils.isNumeric(stripped);
    }

    /** Masks email: john.doe@example.com -> jo*****e@example.com */
    public static String maskEmail(String email) {
        if (StringUtils.isBlank(email) || !email.contains("@")) {
            return email;
        }

        int atIndex = email.indexOf("@");
        String localPart = email.substring(0, atIndex);
        String domainPart = email.substring(atIndex);

        if (localPart.length() <= 3) {
            return localPart.charAt(0) + "***" + domainPart;
        }

        String start = localPart.substring(0, 2);
        String end = localPart.substring(localPart.length() - 1);
        String mask = "*".repeat(localPart.length() - 3);

        return start + mask + end + domainPart;
    }

    /** Masks phone: +919876543210 -> +91*****3210 */
    public static String maskPhone(String phone) {
        if (StringUtils.isBlank(phone)) {
            return phone;
        }

        String cleaned = phone.replaceAll("[^0-9+]", "");
        int length = cleaned.length();

        if (length <= 7) {
            return cleaned.charAt(0) + "****" + cleaned.substring(length - 1);
        }

        String start = cleaned.substring(0, 3);
        String end = cleaned.substring(length - 4);
        String mask = "*".repeat(length - 7);

        return start + mask + end;
    }

    /** Masks identifier based on detected type. */
    public static String maskIdentifier(String identifier) {
        IdentifierType type = getIdentifierType(identifier);
        if (type == null) return identifier;
        return switch (type) {
            case EMAIL -> maskEmail(identifier);
            case PHONE -> maskPhone(identifier);
        };
    }
}