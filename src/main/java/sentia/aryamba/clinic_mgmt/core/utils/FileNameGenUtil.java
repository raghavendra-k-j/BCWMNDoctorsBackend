package sentia.aryamba.clinic_mgmt.core.utils;

import org.apache.commons.io.FilenameUtils;

import java.io.File;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public class FileNameGenUtil {

    /**
     * Generates a filename by appending the current system time to the base name
     * of the given file name, truncating base name to 20 characters if longer.
     * Example: "report.pdf" -> "report_1709429157322.pdf"
     *
     * @param fileName the original file name
     * @return generated time-based file name
     */
    public static String genTimeBasedFileName(String fileName) {
        String extension = FilenameUtils.getExtension(fileName);
        String baseName = FilenameUtils.getBaseName(fileName);
        String systemTime = String.valueOf(System.currentTimeMillis());

        if (baseName.length() > 20) {
            baseName = baseName.substring(0, 20);
        }

        return baseName + "_" + systemTime + "." + extension;
    }

    /**
     * Generates a unique incremented file name within the given directory.
     * If the original file name exists, appends _1, _2, etc. until a unique name
     * is found. Example: If "report.pdf" exists, generates "report_1.pdf".
     *
     * @param dir      the directory to check for existing files
     * @param fileName the original file name
     * @return unique incremented file name
     */
    public static String genIncFileName(File dir, String fileName) {
        String extension = FilenameUtils.getExtension(fileName);
        String baseName = FilenameUtils.getBaseName(fileName);
        Set<String> existingFileNames = new HashSet<>();

        if (dir.isDirectory()) {
            for (File file : Objects.requireNonNull(dir.listFiles())) {
                existingFileNames.add(file.getName());
            }
        }

        String newFileName = fileName;
        int i = 1;
        while (existingFileNames.contains(newFileName)) {
            newFileName = baseName + "_" + i + "." + extension;
            i++;
        }

        return newFileName;
    }
}
