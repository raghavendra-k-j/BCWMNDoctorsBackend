package sentia.aryamba.clinic_mgmt.modules.messaging.core.utils;

import java.util.regex.Pattern;

/**
 * Utility class for phone number validation and normalization.
 * 
 * <p>Supports Indian mobile numbers and common formatting patterns.</p>
 */
public final class PhoneNumberValidator {
    
    /**
     * Pattern for Indian mobile numbers.
     * Accepts formats: 9876543210, 09876543210, 919876543210, +919876543210
     */
    private static final Pattern INDIAN_MOBILE_PATTERN = Pattern.compile(
            "^(?:\\+?91|0)?[6-9]\\d{9}$"
    );
    
    /**
     * Pattern for basic international phone numbers.
     * Must start with + and country code.
     */
    private static final Pattern INTERNATIONAL_PATTERN = Pattern.compile(
            "^\\+[1-9]\\d{6,14}$"
    );
    
    private PhoneNumberValidator() {
        // Utility class
    }
    
    /**
     * Validates if the given string is a valid Indian mobile number.
     *
     * @param phoneNumber the phone number to validate
     * @return true if valid Indian mobile number, false otherwise
     */
    public static boolean isValidIndianMobile(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.isBlank()) {
            return false;
        }
        String cleaned = cleanPhoneNumber(phoneNumber);
        return INDIAN_MOBILE_PATTERN.matcher(cleaned).matches();
    }
    
    /**
     * Validates if the given string is a valid international phone number.
     *
     * @param phoneNumber the phone number to validate
     * @return true if valid international number, false otherwise
     */
    public static boolean isValidInternational(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.isBlank()) {
            return false;
        }
        String cleaned = cleanPhoneNumber(phoneNumber);
        return INTERNATIONAL_PATTERN.matcher(cleaned).matches();
    }
    
    /**
     * Normalizes an Indian mobile number to 10-digit format (without country code).
     *
     * @param phoneNumber the phone number to normalize
     * @return 10-digit phone number or null if invalid
     */
    public static String normalizeToTenDigits(String phoneNumber) {
        if (!isValidIndianMobile(phoneNumber)) {
            return null;
        }
        String cleaned = cleanPhoneNumber(phoneNumber);
        
        // Remove leading +91, 91, or 0
        if (cleaned.startsWith("+91")) {
            cleaned = cleaned.substring(3);
        } else if (cleaned.startsWith("91") && cleaned.length() == 12) {
            cleaned = cleaned.substring(2);
        } else if (cleaned.startsWith("0") && cleaned.length() == 11) {
            cleaned = cleaned.substring(1);
        }
        
        return cleaned;
    }
    
    /**
     * Normalizes an Indian mobile number to include country code (91XXXXXXXXXX).
     *
     * @param phoneNumber the phone number to normalize
     * @return 12-digit phone number with 91 prefix or null if invalid
     */
    public static String normalizeWithCountryCode(String phoneNumber) {
        String tenDigit = normalizeToTenDigits(phoneNumber);
        if (tenDigit == null) {
            return null;
        }
        return "91" + tenDigit;
    }
    
    /**
     * Removes all non-digit characters except the leading + sign.
     *
     * @param phoneNumber the phone number to clean
     * @return cleaned phone number
     */
    public static String cleanPhoneNumber(String phoneNumber) {
        if (phoneNumber == null) {
            return "";
        }
        // Keep leading + for international numbers
        if (phoneNumber.startsWith("+")) {
            return "+" + phoneNumber.substring(1).replaceAll("[^\\d]", "");
        }
        return phoneNumber.replaceAll("[^\\d]", "");
    }
    
    /**
     * Validates multiple comma-separated phone numbers.
     *
     * @param phoneNumbers comma-separated phone numbers
     * @return true if all numbers are valid Indian mobiles, false otherwise
     */
    public static boolean areAllValidIndianMobiles(String phoneNumbers) {
        if (phoneNumbers == null || phoneNumbers.isBlank()) {
            return false;
        }
        String[] numbers = phoneNumbers.split(",");
        for (String number : numbers) {
            if (!isValidIndianMobile(number.trim())) {
                return false;
            }
        }
        return true;
    }
}
