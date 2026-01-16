package sentia.aryamba.clinic_mgmt.modules.transcriber.models;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Internal response from the transcriber for logging purposes.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TranscriberResponse {

    /**
     * The raw JSON response from the API (for logging).
     */
    private JsonNode rawApiResponse;

    /**
     * The extracted transcription text.
     */
    private String transcription;

    /**
     * Parsed JSON data if transcription is valid JSON.
     */
    private JsonNode parsedData;
}
