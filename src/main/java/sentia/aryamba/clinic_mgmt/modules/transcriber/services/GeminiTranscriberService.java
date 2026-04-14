package sentia.aryamba.clinic_mgmt.modules.transcriber.services;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import sentia.aryamba.clinic_mgmt.config.TranscriptionGeminiConfig;
import sentia.aryamba.clinic_mgmt.modules.transcriber.Transcriber;
import sentia.aryamba.clinic_mgmt.modules.transcriber.exceptions.TranscriptionException;
import sentia.aryamba.clinic_mgmt.modules.transcriber.models.TranscriberResponse;
import sentia.aryamba.clinic_mgmt.modules.transcriber.models.TranscriptionRequest;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Base64;
import java.util.Map;

/**
 * Gemini-backed {@link Transcriber} implementation for structured audio transcription.
 *
 * Request flow:
 * 1. Validate the incoming request and audio file
 * 2. Detect the audio MIME type and Base64-encode the file
 * 3. Build the Gemini generateContent request body, including an optional system instruction
 * 4. Execute the API call with either the client-provided API key or the configured default key
 * 5. Extract raw model text, parsed JSON, usage metadata, and model name for downstream logging
 *
 * Error mapping:
 * - 400 -> {@link TranscriptionException#API_BAD_REQUEST} or {@link TranscriptionException#API_KEY_INVALID}
 * - 403 -> {@link TranscriptionException#API_PERMISSION_DENIED}
 * - 429 -> {@link TranscriptionException#API_RATE_LIMIT_EXCEEDED}
 * - 503 model busy -> {@link TranscriptionException#API_SERVICE_BUSY}
 * - other 5xx -> {@link TranscriptionException#API_SERVER_ERROR}
 * - transport failures -> {@link TranscriptionException#API_CALL_FAILED}
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class GeminiTranscriberService implements Transcriber {

    private final TranscriptionGeminiConfig geminiConfig;
    private final ObjectMapper objectMapper;
    private final RestTemplate restTemplate;
    private final ModelJsonExtractor modelJsonExtractor;

    private static final Map<String, String> AUDIO_MIME_TYPES = Map.of(
            "wav", "audio/wav",
            "mp3", "audio/mp3",
            "aiff", "audio/aiff",
            "aac", "audio/aac",
            "ogg", "audio/ogg",
            "flac", "audio/flac"
    );

    /**
     * Validates the request, prepares the Gemini payload, executes the API call, and extracts structured JSON output.
     */
    @Override
    public TranscriberResponse transcribe(TranscriptionRequest request) {
        File audioFile = request.getAudioFile();
        
        if (audioFile == null || !audioFile.exists()) {
            throw new TranscriptionException(TranscriptionException.AUDIO_FILE_REQUIRED, "Audio file is required");
        }

        if (StringUtils.isBlank(request.getUserPrompt())) {
            throw new TranscriptionException(TranscriptionException.USER_PROMPT_REQUIRED, "User prompt is required");
        }

        try {
            // Detect MIME type
            String mimeType = detectMimeType(audioFile);
            if (mimeType == null) {
                throw new TranscriptionException(TranscriptionException.UNSUPPORTED_AUDIO_FORMAT,
                        "Supported formats: WAV, MP3, AIFF, AAC, OGG, FLAC");
            }

            // Encode audio to Base64
            String base64Audio = encodeAudioToBase64(audioFile);

            // Build request body
            ObjectNode requestBody = buildRequestBody(request, mimeType, base64Audio);

            // Make API call (use client-provided API key if available)
            JsonNode response = callGeminiApi(requestBody, request.getApiKey());

            // Extract transcription from response
            return extractTranscription(response);

        } catch (TranscriptionException e) {
            throw e;
        } catch (IOException e) {
            log.error("Error reading audio file", e);
            throw new TranscriptionException(TranscriptionException.AUDIO_FILE_READ_ERROR, e.getMessage(), e);
        } catch (RestClientException e) {
            log.error("Error calling Gemini API", e);
            throw new TranscriptionException(TranscriptionException.API_CALL_FAILED, e.getMessage(), e);
        } catch (Exception e) {
            log.error("Unexpected error during transcription", e);
            throw new TranscriptionException(TranscriptionException.UNEXPECTED_ERROR, e.getMessage(), e);
        }
    }

    private String detectMimeType(File audioFile) {
        String filename = audioFile.getName();
        if (StringUtils.isBlank(filename)) {
            return null;
        }
        String extension = FilenameUtils.getExtension(filename).toLowerCase();
        return AUDIO_MIME_TYPES.get(extension);
    }

    private String encodeAudioToBase64(File audioFile) throws IOException {
        byte[] audioBytes = Files.readAllBytes(audioFile.toPath());
        return Base64.getEncoder().encodeToString(audioBytes);
    }

    private ObjectNode buildRequestBody(TranscriptionRequest request, String mimeType, String base64Audio) {
        ObjectNode requestBody = objectMapper.createObjectNode();

        if (StringUtils.isNotBlank(request.getSystemPrompt())) {
            ObjectNode systemInstruction = objectMapper.createObjectNode();
            systemInstruction.put("role", "user");
            ArrayNode systemParts = objectMapper.createArrayNode();
            ObjectNode systemTextPart = objectMapper.createObjectNode();
            systemTextPart.put("text", request.getSystemPrompt());
            systemParts.add(systemTextPart);
            systemInstruction.set("parts", systemParts);
            requestBody.set("systemInstruction", systemInstruction);
        }

        ArrayNode contents = objectMapper.createArrayNode();
        ObjectNode content = objectMapper.createObjectNode();
        content.put("role", "user");

        ArrayNode parts = objectMapper.createArrayNode();

        ObjectNode textPart = objectMapper.createObjectNode();
        textPart.put("text", request.getUserPrompt());
        parts.add(textPart);

        ObjectNode audioPart = objectMapper.createObjectNode();
        ObjectNode inlineData = objectMapper.createObjectNode();
        inlineData.put("mime_type", mimeType);
        inlineData.put("data", base64Audio);
        audioPart.set("inline_data", inlineData);
        parts.add(audioPart);

        content.set("parts", parts);
        contents.add(content);
        requestBody.set("contents", contents);

        ObjectNode generationConfig = objectMapper.createObjectNode();
        generationConfig.put("temperature", geminiConfig.getTemperature());
        generationConfig.put("maxOutputTokens", geminiConfig.getMaxOutputTokens());
        requestBody.set("generationConfig", generationConfig);

        return requestBody;
    }

    /**
     * Calls the Gemini API with the prepared request body using the client API key when present.
     *
     * @param requestBody The JSON request body
     * @param clientApiKey Optional client-provided API key (null to use default)
     * @return The API response as JsonNode
     * @throws TranscriptionException if the API responds with a mapped client/server error
     */
    private JsonNode callGeminiApi(ObjectNode requestBody, String clientApiKey) {
        String url = geminiConfig.getGenerateContentUrl();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        // Use client-provided API key if available, otherwise use default from config
        String effectiveApiKey = StringUtils.isNotBlank(clientApiKey) ? clientApiKey : geminiConfig.getApiKey();
        headers.set("x-goog-api-key", effectiveApiKey);

        HttpEntity<String> httpEntity = new HttpEntity<>(requestBody.toString(), headers);

        log.debug("Calling Gemini API: {}", url);

        try {
            ResponseEntity<JsonNode> response = restTemplate.postForEntity(url, httpEntity, JsonNode.class);
            return response.getBody();
        } catch (HttpStatusCodeException e) {
            throw handleHttpStatusError(e);
        }
    }

    /**
     * Converts a Gemini HTTP error into the module's normalized {@link TranscriptionException} codes.
     */
    private TranscriptionException handleHttpStatusError(HttpStatusCodeException e) {
        HttpStatus status = HttpStatus.resolve(e.getStatusCode().value());
        String errorBody = e.getResponseBodyAsString();
        String errorReason = extractGeminiErrorReason(errorBody);
        String errorMessage = extractGeminiErrorMessage(errorBody);

        log.error("Gemini API error: status={}, reason={}, message={}", status, errorReason, errorMessage);

        if (status == HttpStatus.TOO_MANY_REQUESTS) {
            return new TranscriptionException(
                    TranscriptionException.API_RATE_LIMIT_EXCEEDED,
                    "Rate Limit Exceeded",
                    "The API rate limit has been exceeded. Please try again later or use a different API key.");
        }

        if (status == HttpStatus.BAD_REQUEST) {
            if ("API_KEY_INVALID".equals(errorReason)) {
                return new TranscriptionException(
                        TranscriptionException.API_KEY_INVALID,
                        "Invalid API Key",
                        errorMessage != null ? errorMessage : "The API key is invalid or missing.");
            }
            return new TranscriptionException(
                    TranscriptionException.API_BAD_REQUEST,
                    "Bad Request",
                    errorMessage != null ? errorMessage : "The request was rejected by the API.");
        }

        if (status == HttpStatus.FORBIDDEN) {
            return new TranscriptionException(
                    TranscriptionException.API_PERMISSION_DENIED,
                    "Permission Denied",
                    errorMessage != null ? errorMessage : "The API key does not have permission for this operation.");
        }

        if (status == HttpStatus.SERVICE_UNAVAILABLE && isServiceBusy(errorReason, errorMessage)) {
            return new TranscriptionException(
                    TranscriptionException.API_SERVICE_BUSY,
                    "Service Busy",
                    errorMessage != null ? errorMessage : "The API service is temporarily overloaded.");
        }

        if (status != null && status.is5xxServerError()) {
            return new TranscriptionException(
                    TranscriptionException.API_SERVER_ERROR,
                    "Server Error",
                    errorMessage != null ? errorMessage : "The API service is experiencing issues.");
        }

        return new TranscriptionException(
                TranscriptionException.API_CALL_FAILED,
                errorMessage != null ? errorMessage : "API call failed: " + e.getStatusCode(),
                e);
    }

    private boolean isServiceBusy(String errorReason, String errorMessage) {
        String combined = ((errorReason != null ? errorReason : "") + " " + (errorMessage != null ? errorMessage : "")).toLowerCase();
        return combined.contains("busy")
                || combined.contains("overload")
                || combined.contains("overloaded")
                || combined.contains("high demand")
                || combined.contains("resource exhausted");
    }

    /**
     * Extracts the error reason from a Gemini API error response body.
     * Example response: {"error":{"status":"INVALID_ARGUMENT","details":[{"reason":"API_KEY_INVALID",...}]}}
     */
    private String extractGeminiErrorReason(String errorBody) {
        try {
            JsonNode body = objectMapper.readTree(errorBody);
            JsonNode details = body.path("error").path("details");
            if (details.isArray()) {
                for (JsonNode detail : details) {
                    if (detail.has("reason")) {
                        return detail.get("reason").asText();
                    }
                }
            }
            return body.path("error").path("status").asText(null);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Extracts the error message from a Gemini API error response body.
     */
    private String extractGeminiErrorMessage(String errorBody) {
        try {
            JsonNode body = objectMapper.readTree(errorBody);
            return body.path("error").path("message").asText(null);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Extracts the raw model text, parses the structured JSON payload, and returns logging metadata.
     */
    private TranscriberResponse extractTranscription(JsonNode response) {
        try {
            if (response == null) {
                throw new TranscriptionException(TranscriptionException.API_RESPONSE_PARSE_ERROR, "Empty response from API");
            }

            if (response.has("error")) {
                JsonNode error = response.get("error");
                String errorMessage = error.has("message") ? error.get("message").asText() : "Unknown API error";
                throw new TranscriptionException(TranscriptionException.API_RESPONSE_PARSE_ERROR, errorMessage);
            }

            String transcription = response
                    .path("candidates").path(0)
                    .path("content").path("parts").path(0)
                    .path("text").asText(null);

            if (transcription == null) {
                throw new TranscriptionException(TranscriptionException.API_RESPONSE_PARSE_ERROR,
                        "Could not extract transcription from API response");
            }

            // Use ModelJsonExtractor for robust JSON parsing
            JsonNode parsedData = modelJsonExtractor.extractJson(transcription).orElse(null);

            if (parsedData == null) {
                throw new TranscriptionException(TranscriptionException.API_RESPONSE_JSON_PARSE_ERROR,
                        "Failed to parse transcription response as valid JSON");
            }

            // Extract usage metadata and model name from response
            JsonNode usageMetadata = response.path("usageMetadata");
            String modelName = response.has("modelVersion") ? response.get("modelVersion").asText() : null;

            return TranscriberResponse.builder()
                    .rawApiResponse(response)
                    .transcription(transcription)
                    .parsedData(parsedData)
                    .usageMetadata(usageMetadata.isMissingNode() ? null : usageMetadata)
                    .modelName(modelName)
                    .build();

        } catch (TranscriptionException e) {
            throw e;
        } catch (Exception e) {
            throw new TranscriptionException(TranscriptionException.API_RESPONSE_PARSE_ERROR,
                    "Failed to parse API response: " + e.getMessage(), e);
        }
    }
}
