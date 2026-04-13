package sentia.aryamba.clinic_mgmt.modules.transcriber.models;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Result object containing the transcription output.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TranscriptionResult {

    /**
     * Structured transcription data.
     */
    private JsonNode data;

    /**
     * True when the model reported silent, empty, noise-only, or unusable audio.
     */
    private boolean noVoiceDetected;

    /**
     * True when the audio contains speech but does not match the expected form/schema.
     */
    private boolean contentMismatch;
}
