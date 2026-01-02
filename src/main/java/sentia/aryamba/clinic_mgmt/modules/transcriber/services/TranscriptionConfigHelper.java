package sentia.aryamba.clinic_mgmt.modules.transcriber.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.config.TranscriptionConfig;
import sentia.aryamba.clinic_mgmt.modules.configmgmt.services.ConfigService;
import sentia.aryamba.clinic_mgmt.modules.transcriber.constants.TranscriptionKeys;

/**
 * Helper service for reading transcription configurations.
 * Provides per-facility configuration with fallback to global defaults.
 */
@Service
@RequiredArgsConstructor
public class TranscriptionConfigHelper {

    private final ConfigService configService;
    private final TranscriptionConfig transcriptionConfig;

    /**
     * Checks if transcription is enabled for the facility.
     * Defaults to true if not configured.
     */
    public boolean isTranscriptionEnabled(Long facilityId) {
        return configService.getBooleanValue(facilityId, TranscriptionKeys.KEY_TRANSCRIPTION_ENABLED)
                .orElse(true);
    }

    /**
     * Gets the maximum file size in MB for audio files.
     * Falls back to global config if not set per-facility.
     */
    public long getMaxFileSizeMB(Long facilityId) {
        return configService.getLongValue(facilityId, TranscriptionKeys.KEY_MAX_FILE_SIZE_MB)
                .orElse(transcriptionConfig.getMaxFileSizeMB());
    }

    /**
     * Gets the minimum audio duration in seconds.
     * Falls back to global config if not set per-facility.
     */
    public long getMinDurationSeconds(Long facilityId) {
        return configService.getLongValue(facilityId, TranscriptionKeys.KEY_MIN_DURATION_SECONDS)
                .orElse(transcriptionConfig.getMinDurationSeconds());
    }

    /**
     * Gets the maximum audio duration in seconds.
     * Falls back to global config if not set per-facility.
     */
    public long getMaxDurationSeconds(Long facilityId) {
        return configService.getLongValue(facilityId, TranscriptionKeys.KEY_MAX_DURATION_SECONDS)
                .orElse(transcriptionConfig.getMaxDurationSeconds());
    }
}
