package sentia.aryamba.clinic_mgmt.modules.userpassword;

import org.springframework.stereotype.Service;

import java.security.SecureRandom;

@Service
public class PasswordGenerator {

    private static final String UPPERCASE = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String LOWERCASE = "abcdefghijklmnopqrstuvwxyz";
    private static final String DIGITS = "0123456789";
    private static final String SPECIAL_CHARACTERS = "!@#$%";
    private static final String ALL_CHARACTERS = UPPERCASE + LOWERCASE + DIGITS + SPECIAL_CHARACTERS;

    private static final int DEFAULT_PASSWORD_LENGTH = 8;

    private final SecureRandom random = new SecureRandom();

    /**
     * Generates a temporary password with default length (8 characters)
     *
     * @return A randomly generated password
     */
    public String generateTemporaryPassword() {
        return generateTemporaryPassword(DEFAULT_PASSWORD_LENGTH);
    }

    /**
     * Generates a temporary password with specified length containing:
     * - Uppercase letters (A-Z)
     * - Lowercase letters (a-z)
     * - Digits (0-9)
     * - Simple special characters (!@#$%)
     *
     * @param length The desired password length (minimum 4)
     * @return A randomly generated password
     */
    public String generateTemporaryPassword(int length) {
        if (length < 4) {
            throw new IllegalArgumentException("Password length must be at least 4 characters");
        }

        StringBuilder password = new StringBuilder(length);

        // Ensure at least one character from each category
        password.append(UPPERCASE.charAt(random.nextInt(UPPERCASE.length())));
        password.append(LOWERCASE.charAt(random.nextInt(LOWERCASE.length())));
        password.append(DIGITS.charAt(random.nextInt(DIGITS.length())));
        password.append(SPECIAL_CHARACTERS.charAt(random.nextInt(SPECIAL_CHARACTERS.length())));

        // Fill remaining characters randomly from all categories
        for (int i = 4; i < length; i++) {
            password.append(ALL_CHARACTERS.charAt(random.nextInt(ALL_CHARACTERS.length())));
        }

        // Shuffle the password to avoid predictable patterns
        return shuffleString(password.toString());
    }

    /**
     * Shuffles the characters in a string randomly
     *
     * @param input The string to shuffle
     * @return A shuffled version of the input string
     */
    private String shuffleString(String input) {
        char[] chars = input.toCharArray();
        for (int i = chars.length - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            char temp = chars[i];
            chars[i] = chars[j];
            chars[j] = temp;
        }
        return new String(chars);
    }
}