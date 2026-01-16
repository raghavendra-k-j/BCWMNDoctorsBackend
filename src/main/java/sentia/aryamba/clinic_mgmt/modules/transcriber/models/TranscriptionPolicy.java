package sentia.aryamba.clinic_mgmt.modules.transcriber.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO representing the transcription policy/configuration for clients.
 * Returned to clients so they can validate before uploading.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TranscriptionPolicy {

    /**
     * Whether transcription is enabled for the facility.
     */
    private boolean enabled;

    /**
     * Maximum file size in megabytes.
     */
    private long maxFileSizeMB;

    /**
     * Minimum audio duration in seconds.
     */
    private long minDurationSeconds;

    /**
     * Maximum audio duration in seconds.
     */
    private long maxDurationSeconds;
}
