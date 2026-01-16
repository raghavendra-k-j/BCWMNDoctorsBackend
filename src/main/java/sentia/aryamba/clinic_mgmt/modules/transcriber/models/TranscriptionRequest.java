package sentia.aryamba.clinic_mgmt.modules.transcriber.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.File;

/**
 * Request object for audio transcription.
 * Contains the prompts and audio file to be transcribed.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TranscriptionRequest {

    /**
     * System instruction that sets the model's behavior and persona.
     */
    private String systemPrompt;

    /**
     * User prompt containing specific instructions for the transcription task.
     */
    private String userPrompt;

    /**
     * The audio file to be transcribed.
     * Supported formats: WAV, MP3, AIFF, AAC, OGG, FLAC
     */
    private File audioFile;

    /**
     * Optional client-provided API key.
     * If not provided, the default configured API key will be used.
     */
    private String apiKey;
}
