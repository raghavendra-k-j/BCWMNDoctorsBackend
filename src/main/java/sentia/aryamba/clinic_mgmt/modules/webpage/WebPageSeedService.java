package sentia.aryamba.clinic_mgmt.modules.webpage;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sentia.aryamba.clinic_mgmt.config.StaticResourcesConfig;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.FacilityEntity;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.repos.FacilityRepo;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Service to seed default web pages from the file system for all facilities.
 * Web pages are read from the webpages directory where each subdirectory
 * represents a page with the folder name as the page slug.
 * Each folder should contain:
 * - title.txt (optional) - The page title
 * - subtitle.txt (optional) - The page subtitle
 * - content.html (required) - The page content (HTML format)
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WebPageSeedService {

    private final WebPageRepo webPageRepo;
    private final FacilityRepo facilityRepo;
    private final StaticResourcesConfig staticResourcesConfig;

    private static final String TITLE_FILE = "title.txt";
    private static final String SUBTITLE_FILE = "subtitle.txt";
    private static final String CONTENT_FILE = "content.html";

    /**
     * Seeds default web pages for all active facilities by iterating through all folders
     * in the webpages directory.
     */
    @Transactional
    public void seedDefaultWebPages() {
        String basePath = staticResourcesConfig.getWebpagesBasePath();
        log.info("Starting to seed web pages from folder: {}", basePath);

        Path webpagesDir = Paths.get(basePath);

        if (!Files.exists(webpagesDir)) {
            log.warn("Web pages directory not found: {}", webpagesDir);
            return;
        }

        if (!Files.isDirectory(webpagesDir)) {
            log.warn("Web pages path is not a directory: {}", webpagesDir);
            return;
        }

        List<FacilityEntity> facilities = facilityRepo.findAll();
        if (facilities.isEmpty()) {
            log.warn("No facilities found. Skipping web page seeding.");
            return;
        }

        log.info("Found {} facilities to seed web pages for", facilities.size());

        for (FacilityEntity facility : facilities) {
            seedWebPagesForFacility(facility, webpagesDir);
        }

        log.info("Completed seeding web pages for all facilities");
    }

    /**
     * Seeds web pages for a single facility.
     *
     * @param facility The facility to seed pages for
     * @param webpagesDir The directory containing web page templates
     */
    private void seedWebPagesForFacility(FacilityEntity facility, Path webpagesDir) {
        Long facilityId = facility.getFacilityId();
        log.info("Seeding web pages for facility: {} (ID: {})", facility.getName(), facilityId);

        int seededCount = 0;
        int skippedCount = 0;

        try (DirectoryStream<Path> stream = Files.newDirectoryStream(webpagesDir)) {
            for (Path folderPath : stream) {
                if (Files.isDirectory(folderPath)) {
                    boolean seeded = seedWebPage(facilityId, folderPath);
                    if (seeded) {
                        seededCount++;
                    } else {
                        skippedCount++;
                    }
                }
            }
        } catch (IOException e) {
            log.error("Error reading web pages directory: {}", webpagesDir, e);
        }

        log.info("Facility {} - Seeded: {}, Skipped: {}", facilityId, seededCount, skippedCount);
    }

    /**
     * Seeds a single web page for a facility from the given folder.
     * The folder name is used as the page slug.
     *
     * @param facilityId The facility ID
     * @param folderPath Path to the web page folder
     * @return true if page was seeded, false if skipped
     */
    private boolean seedWebPage(Long facilityId, Path folderPath) {
        String pageSlug = folderPath.getFileName().toString();

        if (webPageExists(facilityId, pageSlug)) {
            log.debug("Web page already exists for facility {}, skipping: {}", facilityId, pageSlug);
            return false;
        }

        Path titleFile = folderPath.resolve(TITLE_FILE);
        Path subtitleFile = folderPath.resolve(SUBTITLE_FILE);
        Path contentFile = folderPath.resolve(CONTENT_FILE);

        if (!Files.exists(contentFile)) {
            log.warn("Missing {} in web page folder: {}", CONTENT_FILE, pageSlug);
            return false;
        }

        try {
            String title = readFileIfExists(titleFile);
            String subtitle = readFileIfExists(subtitleFile);
            String content = Files.readString(contentFile);

            // Use slug as title if title file is not present
            if (title == null || title.isBlank()) {
                title = formatSlugAsTitle(pageSlug);
            }

            WebPageEntity webPage = new WebPageEntity();
            webPage.setFacilityId(facilityId);
            webPage.setWebpageSlug(pageSlug);
            webPage.setTitle(title);
            webPage.setSubtitle(subtitle);
            webPage.setContent(content);
            webPage.setPageVersion(1);
            webPage.setCreatedAt(LocalDateTime.now());
            webPage.setUpdatedAt(LocalDateTime.now());

            webPageRepo.save(webPage);
            log.info("Seeded web page for facility {}: {}", facilityId, pageSlug);
            return true;

        } catch (IOException e) {
            log.error("Error reading web page files for: {}", pageSlug, e);
            return false;
        }
    }

    /**
     * Reads file content if the file exists, returns null otherwise.
     *
     * @param filePath Path to the file
     * @return File content trimmed, or null if file doesn't exist
     * @throws IOException if there's an error reading the file
     */
    private String readFileIfExists(Path filePath) throws IOException {
        if (Files.exists(filePath)) {
            return Files.readString(filePath).trim();
        }
        return null;
    }

    /**
     * Checks if a web page with the given slug already exists for the facility.
     *
     * @param facilityId The facility ID
     * @param pageSlug The page slug to check
     * @return true if page exists, false otherwise
     */
    private boolean webPageExists(Long facilityId, String pageSlug) {
        return webPageRepo.existsByFacilityIdAndWebpageSlug(facilityId, pageSlug);
    }

    /**
     * Converts a slug to a human-readable title.
     * Example: "privacy-policy" -> "Privacy Policy"
     *
     * @param slug The slug to format
     * @return The formatted title
     */
    private String formatSlugAsTitle(String slug) {
        if (slug == null || slug.isBlank()) {
            return "";
        }
        String[] words = slug.split("-");
        StringBuilder title = new StringBuilder();
        for (String word : words) {
            if (!word.isEmpty()) {
                if (title.length() > 0) {
                    title.append(" ");
                }
                title.append(Character.toUpperCase(word.charAt(0)));
                if (word.length() > 1) {
                    title.append(word.substring(1).toLowerCase());
                }
            }
        }
        return title.toString();
    }
}
