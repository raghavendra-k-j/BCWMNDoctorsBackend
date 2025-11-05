package sentia.aryamba.clinic_mgmt.core.utils;

import org.apache.commons.lang3.StringUtils;

import java.io.File;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

public class FilePathUtils {

    private static final Pattern REGEX_INVALID_CHARACTERS = Pattern.compile("[\\\\/:*?\"<>|]");
    private static final Pattern REGEX_MULTIPLE_UNDERSCORES = Pattern.compile("_+");
    private static final int MAX_FILENAME_LENGTH = 160; // Limit for file name including extension

    /**
     * Returns the current working directory path.
     * Example: "/home/user/project"
     */
    public static String getUserDir() {
        return System.getProperty("user.dir");
    }

    /**
     * Returns the current working directory concatenated with the given path.
     * Example: getUserDir("uploads") -> "/home/user/project/uploads"
     */
    public static String getUserDir(String path) {
        return System.getProperty("user.dir") + File.separator + path;
    }

    /**
     * Converts OS-specific file separator to forward slash for URL compatibility.
     * Example: "uploads\\files\\doc.pdf" -> "uploads/files/doc.pdf"
     */
    public static String relativePathToRelativeUrl(String relativeFilePath) {
        relativeFilePath = StringUtils.trimToNull(relativeFilePath);
        if (relativeFilePath == null) {
            return null;
        }
        return relativeFilePath.replace(File.separator, "/");
    }

    /**
     * Sanitizes filename by replacing non-alphanumeric characters with underscores and URL-encoding.
     * Example: "my file!.pdf" -> "my_file_.pdf" (URL-encoded)
     */
    public static String sanitizeFileName(String originalFilename) {
        if (StringUtils.isBlank(originalFilename)) {
            return "";
        }
        String sanitizedFilename = originalFilename.replaceAll("[^a-zA-Z0-9.\\-]", "_");
        return URLEncoder.encode(sanitizedFilename, StandardCharsets.UTF_8);
    }

    /**
     * Creates parent directories if they don't exist for the given file path.
     * Example: "/uploads/2024/file.pdf" -> creates "/uploads/2024/" if missing
     */
    public static boolean createParentDirIfNotExists(String path) {
        File file = new File(path);
        return createParentDirIfNotExists(file);
    }

    /**
     * Creates parent directories if they don't exist for the given File object.
     * Returns true if directories exist or were created successfully.
     */
    public static boolean createParentDirIfNotExists(File file) {
        File parentDir = file.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            return parentDir.mkdirs();
        }
        return true;
    }

    /**
     * Converts forward slashes to OS-specific file separators.
     * Example: "uploads/files/doc.pdf" -> "uploads\\files\\doc.pdf" (on Windows)
     */
    public static String convert2OSRelativePath(String relativePath) {
        return relativePath.replace("/", File.separator);
    }

    /**
     * Sanitizes filename for Windows filesystem and URL, removes invalid characters,
     * truncates to max length, and adds extension if provided.
     * Example: sanitizeFileName4URL("my*file", "pdf", "default") -> "my_file.pdf"
     */
    public static String sanitizeFileName4URL(String fileName, String extension, String defaultFileName) {
        if (fileName == null || fileName.trim().isEmpty()) {
            fileName = defaultFileName;
        } else {
            // Decode URL encoding (replaces %20 with space, etc.)
            fileName = URLDecoder.decode(fileName, StandardCharsets.UTF_8);
            // Replace invalid characters with underscores
            fileName = REGEX_INVALID_CHARACTERS.matcher(fileName).replaceAll("_");
            // Replace multiple underscores with a single underscore
            fileName = REGEX_MULTIPLE_UNDERSCORES.matcher(fileName).replaceAll("_").trim();

            // If the name is now just underscores or empty, use the default name
            if (fileName.equals("_") || fileName.isEmpty()) {
                fileName = defaultFileName;
            }
        }

        // Add extension if provided
        if (extension != null && !extension.trim().isEmpty()) {
            extension = extension.trim();
            int maxNameLength = MAX_FILENAME_LENGTH - (extension.length() + 1); // 1 for the dot
            if (fileName.length() > maxNameLength) {
                fileName = fileName.substring(0, maxNameLength);
            }
            fileName += "." + extension;
        } else {
            // No extension provided, so truncate directly if necessary
            if (fileName.length() > MAX_FILENAME_LENGTH) {
                fileName = fileName.substring(0, MAX_FILENAME_LENGTH);
            }
        }

        return fileName;
    }

    /**
     * Sanitizes filename with optional prefix and suffix, removes invalid characters,
     * truncates to max length accounting for prefix/suffix, and adds extension.
     * Example: sanitizeFileName4URL("file", "pdf", "default", "doc_", "_v1") -> "doc_file_v1.pdf"
     */
    public static String sanitizeFileName4URL(String fileName, String extension, String defaultFileName, String prefix, String suffix) {
        // Set default name if fileName is null or empty
        if (fileName == null || fileName.trim().isEmpty()) {
            fileName = defaultFileName;
        } else {
            // Replace invalid characters with underscores
            fileName = REGEX_INVALID_CHARACTERS.matcher(fileName).replaceAll("_");
            // Replace multiple underscores with a single underscore
            fileName = REGEX_MULTIPLE_UNDERSCORES.matcher(fileName).replaceAll("_").trim();

            // If the name is just underscores or empty after sanitizing, use default name
            if (fileName.equals("_") || fileName.isEmpty()) {
                fileName = defaultFileName;
            }
        }

        // Sanitize and trim prefix and suffix
        prefix = (prefix != null && !prefix.trim().isEmpty()) ? prefix.trim() : "";
        suffix = (suffix != null && !suffix.trim().isEmpty()) ? suffix.trim() : "";

        // Handle extension and ensure it doesn't already have a leading dot
        if (extension != null && !extension.trim().isEmpty()) {
            extension = extension.startsWith(".") ? extension.trim().substring(1) : extension.trim();
        } else {
            extension = ""; // No extension if blank or null
        }

        // Calculate max length for the base file name (accounting for prefix, suffix, and extension)
        int maxBaseLength = MAX_FILENAME_LENGTH - (prefix.length() + suffix.length() + (extension.isEmpty() ? 0 : extension.length() + 1)); // +1 for dot

        // Truncate file name if it exceeds the allowed length
        if (fileName.length() > maxBaseLength) {
            fileName = fileName.substring(0, maxBaseLength);
        }

        // Construct final file name
        StringBuilder finalFileName = new StringBuilder();
        if (!prefix.isEmpty()) {
            finalFileName.append(prefix);
        }
        finalFileName.append(fileName);
        if (!suffix.isEmpty()) {
            finalFileName.append(suffix);
        }
        if (!extension.isEmpty()) {
            finalFileName.append(".").append(extension);
        }

        return finalFileName.toString();
    }

    /**
     * Creates a directory at the specified path if it doesn't already exist.
     * Example: createDirIfNotExists("/uploads/cache") -> creates directory and returns true
     */
    public static boolean createDirIfNotExists(String cacheDirPath) {
        File dir = new File(cacheDirPath);
        if (!dir.exists()) {
            return dir.mkdirs();
        }
        return true;
    }
}
