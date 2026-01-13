package sentia.aryamba.clinic_mgmt.i18n;

import lombok.Getter;

/**
 * User-friendly messages for transcription operations.
 */
public enum MTranscriber implements Msg {

    //#region Transcription Errors - Titles
    transcription_disabled_title("Transcription Not Available"),
    file_too_large_title("File Too Large"),
    duration_too_short_title("Audio Too Short"),
    duration_too_long_title("Audio Too Long"),
    unsupported_format_title("Unsupported Format"),
    transcription_failed_title("Transcription Failed"),
    rate_limit_exceeded_title("Service Temporarily Unavailable"),
    //#endregion

    //#region Transcription Errors - Details
    transcription_disabled_detail("Transcription service is currently disabled for your facility."),
    file_too_large_detail("The audio file size ({0} MB) exceeds the maximum limit of {1} MB. Please upload a smaller file."),
    duration_too_short_detail("The audio must be at least {0} seconds long."),
    duration_too_long_detail("The audio exceeds the maximum allowed duration of {0} seconds."),
    unsupported_format_detail("The uploaded file format ({0}) is not supported. Supported formats: {1}."),
    audio_file_required_detail("An audio file is required for transcription."),
    prompt_required_detail("A prompt is required for transcription."),
    audio_read_error_detail("Unable to read the audio file. Please try uploading again."),
    api_call_failed_detail("Unable to connect to the transcription service. Please try again later."),
    api_response_error_detail("The transcription service returned an error. Please try again."),
    transcription_failed_detail("An unexpected error occurred during transcription. Please try again."),
    rate_limit_exceeded_detail("We've reached the usage limit for transcription. Please wait a moment and try again, or provide your own API key."),
    //#endregion

    //#region Success Messages
    transcription_success_title("Transcription Complete"),
    transcription_success_detail("Your audio has been successfully transcribed."),
    //#endregion
    ;

    public static final String PREFIX = "transcriber.";

    @Getter
    private final String value;

    MTranscriber(String value) {
        this.value = value;
    }

    @Override
    public String getKey() {
        return PREFIX + this.name();
    }
}
