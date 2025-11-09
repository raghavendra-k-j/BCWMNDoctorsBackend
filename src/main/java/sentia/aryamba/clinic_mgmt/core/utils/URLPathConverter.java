package sentia.aryamba.clinic_mgmt.core.utils;

import java.io.File;

public class URLPathConverter {

    /**
     * Get the relative URL by removing the root path portion from the full path.
     *
     * @param rootPath The root directory path (e.g., C:/Apps/Project)
     * @param fullPath The full file path (e.g., C:/Apps/Project/Data/Files/1.txt)
     * @return The relative URL with forward slashes (e.g., Data/Files/1.txt)
     */
    public static String getRelativeURL(String rootPath, String fullPath) {
        // Normalize paths by replacing the file separators with '/' for URLs
        String normalizedRootPath = rootPath.replace(File.separator, "/");
        String normalizedFullPath = fullPath.replace(File.separator, "/");

        // Ensure both paths use consistent forward slashes
        if (!normalizedRootPath.endsWith("/")) {
            normalizedRootPath += "/";
        }

        // Remove the root part from the full path to get the relative URL
        return normalizedFullPath.replaceFirst(normalizedRootPath, "");
    }

    /**
     * Convert a relative URL to an absolute path based on the root directory.
     *
     * @param rootDirPath The root directory path (e.g., C:/Apps/Project)
     * @param relativeURL The relative URL (e.g., Data/Files/1.txt)
     * @return The absolute file path (e.g., C:/Apps/Project/Data/Files/1.txt)
     */
    public static String getAbsolutePath(String rootDirPath, String relativeURL) {
        // Normalize the root directory path
        String normalizedRootPath = rootDirPath.replace(File.separator, "/");
        if (!normalizedRootPath.endsWith("/")) {
            normalizedRootPath += "/";
        }

        // Normalize the relative URL path
        String normalizedRelativeURL = relativeURL.replace(File.separator, "/");

        // Combine the root path and relative URL to create the absolute path

        // Return the absolute path
        return normalizedRootPath + normalizedRelativeURL;
    }

}
