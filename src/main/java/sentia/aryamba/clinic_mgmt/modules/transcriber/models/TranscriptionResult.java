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
     * The extracted transcription text.
     */
    private String transcription;

    /**
     * If the transcription is valid JSON, this contains the parsed object.
     * Null if transcription is plain text.
     */
    private JsonNode data;
}
