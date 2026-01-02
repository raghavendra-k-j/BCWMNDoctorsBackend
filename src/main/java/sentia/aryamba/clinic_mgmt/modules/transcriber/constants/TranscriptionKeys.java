package sentia.aryamba.clinic_mgmt.modules.transcriber.constants;

/**
 * Configuration keys for transcription settings stored in the database.
 * These are per-facility configurations.
 */
public final class TranscriptionKeys {

    private TranscriptionKeys() {
    }

    /**
     * Whether transcription feature is enabled for the facility.
     */
    public static final String KEY_TRANSCRIPTION_ENABLED = "transcription.enabled";

    /**
     * Maximum file size in MB for audio files.
     */
    public static final String KEY_MAX_FILE_SIZE_MB = "transcription.max-file-size-mb";

    /**
     * Minimum audio duration in seconds.
     */
    public static final String KEY_MIN_DURATION_SECONDS = "transcription.min-duration-seconds";

    /**
     * Maximum audio duration in seconds.
     */
    public static final String KEY_MAX_DURATION_SECONDS = "transcription.max-duration-seconds";
}
