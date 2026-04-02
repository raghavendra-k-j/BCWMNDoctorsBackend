package sentia.aryamba.clinic_mgmt.i18n;

import lombok.Getter;

/**
 * User-friendly messages for transcription operations.
 */
public enum MTranscriber implements Msg {

    //#region Errors - Titles
    transcription_disabled_title("Voice Input Unavailable"),
    file_too_large_title("Recording Too Large"),
    duration_too_short_title("Recording Too Short"),
    duration_too_long_title("Recording Too Long"),
    unsupported_format_title("Recording Not Supported"),
    transcription_failed_title("Something Went Wrong"),
    rate_limit_exceeded_title("Service Busy"),
    json_parse_error_title("Couldn't Fill the Form"),
    api_key_invalid_title("Service Not Configured"),
    api_bad_request_title("Something Went Wrong"),
    api_permission_denied_title("Service Not Available"),
    api_server_error_title("Service Unavailable"),
    //#endregion

    //#region Errors - Details
    transcription_disabled_detail("Voice input isn't enabled for your facility. Please contact your administrator."),
    file_too_large_detail("Your recording ({0} MB) is too large. Please record a shorter clip — keep it under {1} MB."),
    duration_too_short_detail("Your recording is too short ({0} sec). Please speak for a little longer and try again."),
    duration_too_long_detail("Your recording is {0} seconds long, which exceeds the limit. Please stop earlier and try again."),
    unsupported_format_detail("We couldn't use this recording. Please try recording again."),
    audio_file_required_detail("No recording found. Please record before submitting."),
    prompt_required_detail("Please select a form before starting your recording."),
    audio_read_error_detail("We couldn't read your recording. Please try again."),
    api_call_failed_detail("We couldn't reach the service. Please check your connection and try again."),
    api_response_error_detail("The service ran into an issue. Please try again in a moment."),
    transcription_failed_detail("We couldn't fill the form from your recording. Please try again."),
    rate_limit_exceeded_detail("Too many requests right now. Please wait a moment and try again."),
    json_parse_error_detail("We received your recording but couldn't fill the form. Please try again."),
    api_key_invalid_detail("Voice input isn't set up correctly. Please contact your administrator."),
    api_bad_request_detail("Something went wrong while processing your recording. Please try again."),
    api_permission_denied_detail("Voice input isn't available for your account. Please contact your administrator."),
    api_server_error_detail("The service is temporarily unavailable. Please wait a moment and try again."),
    //#endregion

    //#region Success Messages
    transcription_success_title("Form Filled"),
    transcription_success_detail("Your form has been filled from your recording. Please review and submit."),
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