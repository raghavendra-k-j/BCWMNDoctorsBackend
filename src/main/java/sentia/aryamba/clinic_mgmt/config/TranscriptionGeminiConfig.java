package sentia.aryamba.clinic_mgmt.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration properties for Gemini API used specifically for audio transcription.
 * Properties are prefixed with "transcription.gemini" to allow separate configurations
 * for different Gemini API use cases.
 */
@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "transcription.gemini")
public class TranscriptionGeminiConfig {

    /**
     * API key for authenticating with the Gemini API.
     */
    private String apiKey;

    /**
     * Base URL for the Gemini API.
     * Default: https://generativelanguage.googleapis.com
     */
    private String baseUrl = "https://generativelanguage.googleapis.com";

    /**
     * The Gemini model to use for transcription.
     * Default: gemini-2.5-flash
     */
    private String model = "gemini-2.5-flash";

    /**
     * Temperature for generation. Lower values (0.1-0.3) are recommended
     * for more deterministic transcription output.
     * Default: 0.2
     */
    private Double temperature = 0.2;

    /**
     * Maximum number of output tokens for the response.
     * Default: 8192
     */
    private Integer maxOutputTokens = 8192;

    /**
     * Cost per 1,000,000 input tokens in USD.
     * Gemini 2.5 Flash pricing: $0.30 per 1M input tokens.
     */
    private Double inputCostPerMillion = 0.30;

    /**
     * Cost per 1,000,000 output tokens in USD.
     * Gemini 2.5 Flash pricing: $2.50 per 1M output tokens.
     */
    private Double outputCostPerMillion = 2.50;

    /**
     * Builds the full API endpoint URL for generating content.
     *
     * @return The complete URL for the generateContent endpoint
     */
    public String getGenerateContentUrl() {
        return String.format("%s/v1beta/models/%s:generateContent", baseUrl, model);
    }
}
