package sentia.aryamba.clinic_mgmt.modules.commons.utils;

import sentia.aryamba.clinic_mgmt.constants.EntityConst;

import java.util.regex.Pattern;

/**
 * IdentityValidator
 * Returns a debuggable error message when invalid; returns null when valid.
 */
public class IdentityValidator {

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}$",
            Pattern.CASE_INSENSITIVE
    );

    // Username: start with a letter; then letters/digits/._- allowed
    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[A-Za-z][A-Za-z0-9._-]*$");

    /**
     * Validate email against length bounds (EntityConst) and a pragmatic RFC5322-lite regex.
     *
     * @return null if valid, otherwise a descriptive error message.
     */
    public static String validateEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return "Email is required.";
        }
        String e = email.trim();
        int len = e.length();
        if (len < EntityConst.EMAIL_MIN_LEN || len > EntityConst.EMAIL_MAX_LEN) {
            return "Email length must be between " + EntityConst.EMAIL_MIN_LEN + " and " + EntityConst.EMAIL_MAX_LEN + " characters.";
        }
        if (!EMAIL_PATTERN.matcher(e).matches()) {
            return "Email format is invalid.";
        }
        return null;
    }

    /**
     * Validate phone number in strict E.164 format:
     * - Must start with '+'
     * - First digit after '+' must be 1–9 (no leading zero country code)
     * - Remaining must be digits only
     * - Total digits (excluding '+') must be between PHONE_MIN_LEN and PHONE_MAX_LEN (inclusive)
     *
     * @return null if valid, otherwise a descriptive error message.
     */
    public static String validatePhoneE164(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return "Phone is required.";
        }
        String p = phone.trim();
        if (p.charAt(0) != '+') {
            return "Phone must start with '+', e.g., +14155552671.";
        }

        String digits = p.substring(1);
        if (digits.isEmpty()) {
            return "Phone must include digits after '+'.";
        }
        // Must be all digits
        for (int i = 0; i < digits.length(); i++) {
            if (!Character.isDigit(digits.charAt(i))) {
                return "Phone must contain digits only after '+'.";
            }
        }
        // First digit after '+' must be 1-9 (no leading zero country code)
        if (digits.charAt(0) == '0') {
            return "Phone country code cannot start with '0'.";
        }

        int len = digits.length();
        if (len < EntityConst.PHONE_MIN_LEN || len > EntityConst.PHONE_MAX_LEN) {
            return "Phone must have between " + EntityConst.PHONE_MIN_LEN + " and " + EntityConst.PHONE_MAX_LEN + " digits after '+'.";
        }
        return null;
    }

    /**
     * Validate username:
     * - Required (non-null/non-blank)
     * - Max length per EntityConst.USERNAME_MAX_LEN
     * - Must start with a letter
     * - Allowed characters: letters, digits, '.', '_', '-'
     *
     * @return null if valid, otherwise a descriptive error message.
     */
    public static String validateUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return "Username is required.";
        }
        String u = username.trim();
        if (u.length() > EntityConst.USERNAME_MAX_LEN) {
            return "Username length must be at most " + EntityConst.USERNAME_MAX_LEN + " characters.";
        }
        if (!USERNAME_PATTERN.matcher(u).matches()) {
            return "Username must start with a letter and contain only letters, digits, '.', '_', or '-'.";
        }
        return null;
    }

    public static String validatePassword(String password) {
        if (password == null || password.isEmpty()) {
            return "Password is required.";
        }
        int len = password.length();
        if (len < EntityConst.PASSWORD_MIN_LEN || len > EntityConst.PASSWORD_MAX_LEN) {
            return "Password length must be between " + EntityConst.PASSWORD_MIN_LEN + " and " + EntityConst.PASSWORD_MAX_LEN + " characters.";
        }
        return null;
    }
}