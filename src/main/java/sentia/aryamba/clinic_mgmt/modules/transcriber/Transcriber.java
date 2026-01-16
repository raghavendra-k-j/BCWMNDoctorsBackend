package sentia.aryamba.clinic_mgmt.modules.transcriber;

import sentia.aryamba.clinic_mgmt.modules.transcriber.models.TranscriberResponse;
import sentia.aryamba.clinic_mgmt.modules.transcriber.models.TranscriptionRequest;

/**
 * Interface for audio transcription services.
 */
public interface Transcriber {

    /**
     * Transcribes the audio file using the provided prompts.
     *
     * @param request The transcription request
     * @return TranscriberResponse containing transcription and raw response for logging
     */
    TranscriberResponse transcribe(TranscriptionRequest request);
}
