package sentia.aryamba.clinic_mgmt.modules.commons.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.config.AppConfig;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Function;

/**
 * Common service to generate custom 12-digit IDs for any entity.
 * Format: YYMMDD + 6 random digits (e.g., 250121847293)
 * <p>
 * Uses batch collision checking for efficiency - generates multiple candidates
 * and checks all at once in a single DB query.
 * <p>
 * Capacity: 900,000 unique IDs per day per entity type
 * <p>
 * Code Review: COMPLETED
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AppIdGenerator {

    private final AppConfig appConfig;

    private static final DateTimeFormatter DATE_PREFIX_FORMATTER = DateTimeFormatter.ofPattern("yyMMdd");
    private static final int BATCH_SIZE = 5;
    private static final int MAX_BATCHES = 3;

    // Random range: 100000 to 999999 (ensures exactly 6 digits)
    private static final long RANDOM_MIN = 100000L;
    private static final long RANDOM_MAX = 1000000L;

    /**
     * Generates a unique 12-digit ID using batch collision checking.
     * 
     * @param existsCheckBatch Function that takes a list of candidate IDs and returns the set of IDs that already exist
     * @param context          Context name for logging (e.g., "Appointment", "Staff")
     * @return A unique 12-digit ID
     * <p>
     * Code Review: COMPLETED
     */
    public Long generateUniqueId(Function<List<Long>, Set<Long>> existsCheckBatch, String context) {
        String datePrefix = LocalDate.now(appConfig.getZoneId()).format(DATE_PREFIX_FORMATTER);
        
        for (int batch = 0; batch < MAX_BATCHES; batch++) {
            List<Long> candidates = generateCandidates(datePrefix, BATCH_SIZE);
            Set<Long> existingIds = existsCheckBatch.apply(candidates);
            
            for (Long candidate : candidates) {
                if (!existingIds.contains(candidate)) {
                    return candidate;
                }
            }
            log.warn("Batch {} collision for {} IDs. Retrying...", batch + 1, context);
        }
        
        log.error("CRITICAL: Failed to generate unique {} ID after {} attempts on date {}",
                  context, MAX_BATCHES * BATCH_SIZE, datePrefix);
        throw new RuntimeException("Failed to generate unique " + context + " ID after " + (MAX_BATCHES * BATCH_SIZE) + " attempts");
    }

    /**
     * Generates a list of candidate IDs with the given date prefix.
     * Uses range 100000-999999 to ensure exactly 6 digits.
     * <p>
     * Code Review: COMPLETED
     */
    private List<Long> generateCandidates(String datePrefix, int count) {
        List<Long> candidates = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            // Generate 6-digit random number (100000-999999) to ensure exactly 12-digit ID
            long randomPart = ThreadLocalRandom.current().nextLong(RANDOM_MIN, RANDOM_MAX);
            String idString = datePrefix + randomPart;
            candidates.add(Long.parseLong(idString));
        }
        return candidates;
    }
}
