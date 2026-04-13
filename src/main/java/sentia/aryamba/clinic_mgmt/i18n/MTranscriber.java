package sentia.aryamba.clinic_mgmt.i18n;

import lombok.Getter;

/**
 * User-friendly messages for transcription operations.
 */
public enum MTranscriber implements Msg {

    //#region Errors - Titles
    transcription_disabled_title("Voice Input Not Enabled"),
    audio_file_required_title("No Recording Found"),
    prompt_required_title("No Form Selected"),
    file_too_large_title("Recording Too Large"),
    unsupported_format_title("Unsupported Recording Format"),
    audio_read_error_title("Recording Couldn't Be Read"),
    api_call_failed_title("Connection Error"),
    api_response_error_title("Unexpected Response"),
    transcription_failed_title("Recording Not Transcribed"),
    rate_limit_exceeded_title("Request Limit Reached"),
    json_parse_error_title("Form Fill Incomplete"),
    api_key_invalid_title("Service Not Configured"),
    api_bad_request_title("Processing Error"),
    api_permission_denied_title("Account Not Authorized"),
    api_service_busy_title("Service Temporarily Busy"),
    api_server_error_title("Service Temporarily Unavailable"),
    //#endregion

    //#region Errors - Details
    transcription_disabled_detail("Voice input hasn't been enabled for your facility. Contact your administrator to turn it on."),
    file_too_large_detail("Your recording ({0} MB) exceeds the {1} MB size limit. Please record a shorter clip and try again."),
    unsupported_format_detail("This recording's format can't be processed by voice input. Please try recording again using the in-app recorder."),
    audio_file_required_detail("No recording was found to submit. Please make a recording before trying again."),
    prompt_required_detail("No form is selected to record against. Please select a form before starting your recording."),
    audio_read_error_detail("Your recording couldn't be read from your device. Please try recording again."),
    api_call_failed_detail("We couldn't reach the voice input service. Please check your internet connection and try again."),
    api_response_error_detail("The service returned a response that couldn't be read. Please try again in a moment."),
    transcription_failed_detail("Your recording couldn't be transcribed due to an unexpected error. Please try recording again."),
    rate_limit_exceeded_detail("You've sent too many requests in a short time and hit the limit. Please wait a moment before trying again."),
    json_parse_error_detail("Your recording was received, but we weren't able to apply it to the form. Please try recording again."),
    api_key_invalid_detail("Voice input isn't configured correctly for your facility. Contact your administrator to fix the setup."),
    api_bad_request_detail("Your recording couldn't be processed due to an unexpected error. Please try recording again."),
    api_permission_denied_detail("Your account doesn't have permission to use voice input. Contact your administrator to request access."),
    api_service_busy_detail("The service is under heavy load and couldn't respond in time. Please wait a moment and try again."),
    api_server_error_detail("The service is temporarily down and can't handle requests right now. Please try again in a few minutes."),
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
