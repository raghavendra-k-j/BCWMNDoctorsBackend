package sentia.aryamba.clinic_mgmt.modules.transcriber.constants;

/**
 * Table and column name constants for transcription entities.
 */
public final class TranscriptionConst {

    private TranscriptionConst() {
    }

    // Table name
    public static final String TBL_TRANSCRIPTION_LOG = "transcription_log";

    // Column names
    public static final String COL_ID = "id";
    public static final String COL_FACILITY_ID = "facility_id";
    public static final String COL_USER_ID = "user_id";
    public static final String COL_USER_TYPE = "user_type";
    public static final String COL_AUDIO_FILE_PATH = "audio_file_path";
    public static final String COL_AUDIO_FILE_NAME = "audio_file_name";
    public static final String COL_AUDIO_FILE_SIZE_BYTES = "audio_file_size_bytes";
    public static final String COL_INPUT_PROMPT = "input_prompt";
    public static final String COL_MODEL_RESPONSE = "model_response";
    public static final String COL_MODEL_NAME = "model_name";
    public static final String COL_USAGE_TOKENS = "usage_tokens";
    public static final String COL_USAGE_METADATA = "usage_metadata";
    public static final String COL_COST_USD = "cost_usd";
    public static final String COL_STATUS = "status";
    public static final String COL_ERROR_CODE = "error_code";
    public static final String COL_ERROR_MESSAGE = "error_message";
    public static final String COL_CREATED_AT = "created_at";
    public static final String COL_DURATION_MS = "duration_ms";
}
