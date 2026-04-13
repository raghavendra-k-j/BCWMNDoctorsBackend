package sentia.aryamba.clinic_mgmt.modules.transcriber.services;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FilenameUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import sentia.aryamba.clinic_mgmt.config.TranscriptionConfig;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MTranscriber;
import sentia.aryamba.clinic_mgmt.modules.commons.services.UIDService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentPatient;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.transcriber.Transcriber;
import sentia.aryamba.clinic_mgmt.modules.transcriber.entities.TranscriptionLogEntity;
import sentia.aryamba.clinic_mgmt.modules.transcriber.entities.TranscriptionStatus;
import sentia.aryamba.clinic_mgmt.modules.transcriber.exceptions.TranscriptionException;
import sentia.aryamba.clinic_mgmt.modules.transcriber.models.TranscriberResponse;
import sentia.aryamba.clinic_mgmt.modules.transcriber.models.TranscriptionPolicy;
import sentia.aryamba.clinic_mgmt.modules.transcriber.models.TranscriptionRequest;
import sentia.aryamba.clinic_mgmt.modules.transcriber.models.TranscriptionResult;
import sentia.aryamba.clinic_mgmt.modules.transcriber.repos.TranscriptionLogRepo;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import jakarta.annotation.Nullable;

/**
 * High-level transcription service that handles validation, logging, and error conversion.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class TranscriptionService {

    private static final String CENTRAL_SYSTEM_PROMPT = """
            You are a medical transcription assistant in a clinical management system.
            Speakers may be doctors, nurses, or patients.

            OUTPUT
            - Return valid JSON only. No markdown, no explanation, no preamble.
            - Follow the schema defined in each request exactly.
            - Omit fields not addressed in the dictation unless the request explicitly requires null or default placeholders.

            AUDIO QUALITY
            - If audio is empty, silent, noise-only, or too unclear to act on reliably,
              set "noVoiceDetected": true.

            CONTENT RELEVANCE
            - If the audio contains clear speech but the content has no relevance
              to the form/schema being filled, set "contentMismatch": true.

            TEXT CORRECTION (apply to all string output values)
            - Fix obvious spelling errors and minor grammar where meaning is unambiguous.
            - Apply standard medical capitalisation where applicable.
            - Convert spoken numbers to digits if the context of the form requires it.
            - Preserve the speaker's original phrasing and intent. Do not rephrase or add information.
            """;

    private final Transcriber transcriber;
    private final TranscriptionConfigHelper configHelper;
    private final TranscriptionConfig transcriptionConfig;
    private final TranscriptionLogRepo transcriptionLogRepo;
    private final UIDService uidService;
    private final AppMessageSource ms;
    private final ObjectMapper objectMapper;
    private final GeminiCostCalculator costCalculator;

    /**
     * Gets the transcription policy for a facility.
     */
    public TranscriptionPolicy getPolicy(Long facilityId) {
        return TranscriptionPolicy.builder()
                .enabled(configHelper.isTranscriptionEnabled(facilityId))
                .maxFileSizeMB(configHelper.getMaxFileSizeMB(facilityId))
                .minDurationSeconds(configHelper.getMinDurationSeconds(facilityId))
                .maxDurationSeconds(configHelper.getMaxDurationSeconds(facilityId))
                .build();
    }

    /**
     * Transcribes an audio file with validation and logging.
     * Uses default API key from configuration.
     *
     * @param actor       The current user (staff or patient), can be null if facilityId is provided
     * @param inputPrompt The prompt for transcription
     * @param audioFile   The audio file to transcribe
     * @return TranscriptionResult with structured data and centralized transcription flags
     * @throws HttpException if validation fails or transcription errors occur
     */
    public TranscriptionResult transcribe(CurrentActor actor, String inputPrompt, MultipartFile audioFile) {
        if (actor == null) {
            throw new IllegalArgumentException("Actor cannot be null for this method overload");
        }
        return transcribe(actor, inputPrompt, audioFile, null);
    }

    /**
     * Transcribes an audio file with validation and logging.
     *
     * @param actor       The current user (staff or patient), can be null if facilityId is provided
     * @param inputPrompt The prompt for transcription
     * @param audioFile   The audio file to transcribe
     * @param apiKey      Optional client-provided API key (null to use default)
     * @return TranscriptionResult with structured data and centralized transcription flags
     * @throws HttpException if validation fails or transcription errors occur
     */
    public TranscriptionResult transcribe(CurrentActor actor, String inputPrompt, MultipartFile audioFile, String apiKey) {
        if (actor == null) {
            throw new IllegalArgumentException("Actor cannot be null for this method overload");
        }
        return transcribe(actor, actor.getFacilityId(), inputPrompt, audioFile, apiKey);
    }

    /**
     * Transcribes an audio file with validation and logging.
     * Main method that accepts explicit facility ID.
     *
     * @param actor       The current user (staff or patient), can be null
     * @param facilityId  The facility ID for configuration lookup
     * @param inputPrompt The prompt for transcription
     * @param audioFile   The audio file to transcribe
     * @param apiKey      Optional client-provided API key (null to use default)
     * @return TranscriptionResult with structured data and centralized transcription flags
     * @throws HttpException if validation fails or transcription errors occur
     */
    public TranscriptionResult transcribe(@Nullable CurrentActor actor, Long facilityId, String inputPrompt, MultipartFile audioFile, String apiKey) {
        long startTime = System.currentTimeMillis();

        // Validate transcription is enabled
        if (!configHelper.isTranscriptionEnabled(facilityId)) {
            throw HttpException.badRequest(
                    ms.get(MTranscriber.transcription_disabled_title),
                    ms.get(MTranscriber.transcription_disabled_detail));
        }

        // Validate file is provided
        if (audioFile == null || audioFile.isEmpty()) {
            throw HttpException.badRequest(
                    ms.get(MTranscriber.audio_file_required_title),
                    ms.get(MTranscriber.audio_file_required_detail));
        }

        if (inputPrompt == null || inputPrompt.isBlank()) {
            throw HttpException.badRequest(
                    ms.get(MTranscriber.prompt_required_title),
                    ms.get(MTranscriber.prompt_required_detail));
        }

        // Validate file size
        long maxSizeMB = configHelper.getMaxFileSizeMB(facilityId);
        long maxSizeBytes = maxSizeMB * 1024 * 1024;
        if (audioFile.getSize() > maxSizeBytes) {
            double fileSizeMB = (double) audioFile.getSize() / (1024 * 1024);
            throw HttpException.badRequest(
                    ms.get(MTranscriber.file_too_large_title),
                    ms.get(MTranscriber.file_too_large_detail, String.format("%.2f", fileSizeMB), maxSizeMB));
        }

        // Validate file extension
        String extension = FilenameUtils.getExtension(audioFile.getOriginalFilename());
        if (extension == null || !transcriptionConfig.getAllowedExtensions().contains(extension.toLowerCase())) {
            String allowed = String.join(", ", transcriptionConfig.getAllowedExtensions());
            throw HttpException.badRequest(
                    ms.get(MTranscriber.unsupported_format_title),
                    ms.get(MTranscriber.unsupported_format_detail, extension != null ? extension : "unknown", allowed));
        }

        // Create log entry
        TranscriptionLogEntity logEntity = createLogEntity(actor, facilityId, inputPrompt, audioFile);

        // Save audio file first
        File savedFile = saveAudioFile(audioFile);
        if (savedFile == null) {
            throw HttpException.badRequest(
                    ms.get(MTranscriber.audio_read_error_title),
                    ms.get(MTranscriber.audio_read_error_detail));
        }
        logEntity.setAudioFilePath(savedFile.getAbsolutePath());
        logEntity.setAudioFileName(savedFile.getName());

        try {
            // Build request using the saved file (with optional client API key)
            TranscriptionRequest request = TranscriptionRequest.builder()
                    .systemPrompt(CENTRAL_SYSTEM_PROMPT)
                    .userPrompt(inputPrompt)
                    .audioFile(savedFile)
                    .apiKey(apiKey)
                    .build();

            // Call transcriber
            TranscriberResponse response = transcriber.transcribe(request);

            // Update log with success
            logEntity.setStatus(TranscriptionStatus.SUCCESS);
            logEntity.setModelResponse(response.getRawApiResponse() != null ? response.getRawApiResponse().toString() : null);
            logEntity.setDurationMs(System.currentTimeMillis() - startTime);

            // Store model name
            logEntity.setModelName(response.getModelName());

            // Extract and store usage metadata
            saveUsageData(logEntity, response.getUsageMetadata());

            transcriptionLogRepo.save(logEntity);

            // Return client-facing result (without raw API response)
            return buildClientResult(response);

        } catch (TranscriptionException e) {
            // Update log with failure
            logEntity.setStatus(TranscriptionStatus.FAILED);
            logEntity.setErrorCode(e.getErrorCode());
            logEntity.setErrorMessage(e.getMessage());
            logEntity.setDurationMs(System.currentTimeMillis() - startTime);
            transcriptionLogRepo.save(logEntity);

            // Convert to user-friendly error
            throw convertToHttpException(e);
        } catch (Exception e) {
            // Update log with failure
            logEntity.setStatus(TranscriptionStatus.FAILED);
            logEntity.setErrorCode(TranscriptionException.UNEXPECTED_ERROR);
            logEntity.setErrorMessage(e.getMessage());
            logEntity.setDurationMs(System.currentTimeMillis() - startTime);
            transcriptionLogRepo.save(logEntity);

            log.error("Unexpected error during transcription", e);
            throw HttpException.badRequest(
                    ms.get(MTranscriber.transcription_failed_title),
                    ms.get(MTranscriber.transcription_failed_detail));
        }
    }

    /**
     * Builds the client-facing transcription result by lifting shared flags out of the parsed JSON payload.
     */
    private TranscriptionResult buildClientResult(TranscriberResponse response) {
        JsonNode parsedData = response.getParsedData();
        boolean noVoiceDetected = parsedData != null && parsedData.path("noVoiceDetected").asBoolean(false);
        boolean contentMismatch = parsedData != null && parsedData.path("contentMismatch").asBoolean(false);

        JsonNode clientData = parsedData != null ? parsedData.deepCopy() : objectMapper.createObjectNode();
        if (clientData.isObject()) {
            ObjectNode objectData = (ObjectNode) clientData;
            objectData.remove("noVoiceDetected");
            objectData.remove("contentMismatch");
        }

        return TranscriptionResult.builder()
                .data(clientData)
                .noVoiceDetected(noVoiceDetected)
                .contentMismatch(contentMismatch)
                .build();
    }

    /**
     * Creates a log entity for the transcription request.
     */
    private TranscriptionLogEntity createLogEntity(@Nullable CurrentActor actor, Long facilityId, String inputPrompt, MultipartFile audioFile) {
        TranscriptionLogEntity entity = new TranscriptionLogEntity();
        entity.setFacilityId(facilityId);
        entity.setUserId(actor != null ? actor.getId() : null);
        entity.setUserType(actor != null ? getUserType(actor) : null);
        entity.setAudioFileName(audioFile.getOriginalFilename());
        entity.setAudioFileSizeBytes(audioFile.getSize());
        entity.setInputPrompt(inputPrompt);
        return entity;
    }

    /**
     * Saves the audio file to the transcriptions directory.
     * @return The saved File, or null if saving failed
     */
    private File saveAudioFile(MultipartFile audioFile) {
        try {
            // Create directory if not exists
            File storageDir = new File(transcriptionConfig.getStorageDir());
            if (!storageDir.exists()) {
                boolean created = storageDir.mkdirs();
                if (!created) {
                    log.warn("Could not create transcriptions directory: {}", storageDir.getAbsolutePath());
                }
            }

            // Generate unique filename
            String extension = FilenameUtils.getExtension(audioFile.getOriginalFilename());
            String uniqueFileName = uidService.generateUID() + (extension != null ? "." + extension : "");
            File destFile = new File(storageDir, uniqueFileName);

            // Save file
            try (InputStream inputStream = audioFile.getInputStream()) {
                Files.copy(inputStream, destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
            return destFile;

        } catch (IOException e) {
            log.error("Failed to save audio file", e);
            return null;
        }
    }

    /**
     * Gets the user type string from the current actor.
     */
    private String getUserType(@Nullable CurrentActor actor) {
        if (actor == null) return null;
        if (actor instanceof CurrentStaff) {
            return "STAFF";
        } else if (actor instanceof CurrentPatient) {
            return "PATIENT";
        }
        return "UNKNOWN";
    }

    /**
     * Extracts and stores usage metadata and simplified token counts on the log entity.
     */
    private void saveUsageData(TranscriptionLogEntity logEntity, JsonNode usageMetadata) {
        if (usageMetadata == null || usageMetadata.isMissingNode()) {
            return;
        }

        try {
            logEntity.setUsageMetadata(objectMapper.writeValueAsString(usageMetadata));

            long promptTokens = usageMetadata.has("promptTokenCount")
                    ? usageMetadata.get("promptTokenCount").asLong() : 0;
            long candidatesTokens = usageMetadata.has("candidatesTokenCount")
                    ? usageMetadata.get("candidatesTokenCount").asLong() : 0;
            long totalTokens = usageMetadata.has("totalTokenCount")
                    ? usageMetadata.get("totalTokenCount").asLong() : 0;

            ObjectNode tokensNode = objectMapper.createObjectNode();
            tokensNode.put("promptTokenCount", promptTokens);
            tokensNode.put("candidatesTokenCount", candidatesTokens);
            tokensNode.put("totalTokenCount", totalTokens);
            logEntity.setUsageTokens(objectMapper.writeValueAsString(tokensNode));

            logEntity.setCostUsd(costCalculator.calculateCost(promptTokens, candidatesTokens));
        } catch (Exception e) {
            log.warn("Failed to serialize usage metadata", e);
        }
    }

    /**
     * Converts a TranscriptionException to a user-friendly HttpException.
     */
    private HttpException convertToHttpException(TranscriptionException e) {
        String errorCode = e.getErrorCode();

        if (TranscriptionException.AUDIO_FILE_REQUIRED.equals(errorCode)) {
            return HttpException.badRequest(
                    ms.get(MTranscriber.audio_file_required_title),
                    ms.get(MTranscriber.audio_file_required_detail));
        } else if (TranscriptionException.USER_PROMPT_REQUIRED.equals(errorCode)) {
            return HttpException.badRequest(
                    ms.get(MTranscriber.prompt_required_title),
                    ms.get(MTranscriber.prompt_required_detail));
        } else if (TranscriptionException.UNSUPPORTED_AUDIO_FORMAT.equals(errorCode)) {
            String allowed = String.join(", ", transcriptionConfig.getAllowedExtensions());
            return HttpException.badRequest(
                    ms.get(MTranscriber.unsupported_format_title),
                    ms.get(MTranscriber.unsupported_format_detail, "unknown", allowed));
        } else if (TranscriptionException.AUDIO_FILE_READ_ERROR.equals(errorCode)) {
            return HttpException.badRequest(
                    ms.get(MTranscriber.audio_read_error_title),
                    ms.get(MTranscriber.audio_read_error_detail));
        } else if (TranscriptionException.API_CALL_FAILED.equals(errorCode)) {
            return HttpException.badRequest(
                    ms.get(MTranscriber.api_call_failed_title),
                    ms.get(MTranscriber.api_call_failed_detail));
        } else if (TranscriptionException.API_KEY_INVALID.equals(errorCode)) {
            return HttpException.badRequest(
                    ms.get(MTranscriber.api_key_invalid_title),
                    ms.get(MTranscriber.api_key_invalid_detail));
        } else if (TranscriptionException.API_BAD_REQUEST.equals(errorCode)) {
            return HttpException.badRequest(
                    ms.get(MTranscriber.api_bad_request_title),
                    ms.get(MTranscriber.api_bad_request_detail));
        } else if (TranscriptionException.API_PERMISSION_DENIED.equals(errorCode)) {
            return HttpException.badRequest(
                    ms.get(MTranscriber.api_permission_denied_title),
                    ms.get(MTranscriber.api_permission_denied_detail));
        } else if (TranscriptionException.API_SERVICE_BUSY.equals(errorCode)) {
            return HttpException.fromError(HttpError.custom(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    ms.get(MTranscriber.api_service_busy_title),
                    ms.get(MTranscriber.api_service_busy_detail)
            ).withErrorCode(errorCode));
        } else if (TranscriptionException.API_SERVER_ERROR.equals(errorCode)) {
            return HttpException.fromError(HttpError.custom(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    ms.get(MTranscriber.api_server_error_title),
                    ms.get(MTranscriber.api_server_error_detail)
            ).withErrorCode(errorCode));
        } else if (TranscriptionException.API_RESPONSE_PARSE_ERROR.equals(errorCode)) {
            return HttpException.badRequest(
                    ms.get(MTranscriber.api_response_error_title),
                    ms.get(MTranscriber.api_response_error_detail));
        } else if (TranscriptionException.API_RATE_LIMIT_EXCEEDED.equals(errorCode)) {
            // Return 429 Too Many Requests for rate limit exceeded
            return HttpException.fromError(HttpError.tooManyRequests(
                    ms.get(MTranscriber.rate_limit_exceeded_title),
                    ms.get(MTranscriber.rate_limit_exceeded_detail)
            ).withErrorCode(errorCode));
        } else if (TranscriptionException.API_RESPONSE_JSON_PARSE_ERROR.equals(errorCode)) {
            return HttpException.badRequest(
                    ms.get(MTranscriber.json_parse_error_title),
                    ms.get(MTranscriber.json_parse_error_detail));
        } else {
            return HttpException.badRequest(
                    ms.get(MTranscriber.transcription_failed_title),
                    ms.get(MTranscriber.transcription_failed_detail));
        }
    }
}
