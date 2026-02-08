package sentia.aryamba.clinic_mgmt.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentActorService;
import sentia.aryamba.clinic_mgmt.modules.transcriber.models.TranscriptionPolicy;
import sentia.aryamba.clinic_mgmt.modules.transcriber.models.TranscriptionResult;
import sentia.aryamba.clinic_mgmt.modules.transcriber.services.TranscriptionService;

/**
 * REST controller for audio transcription operations.
 */
@RestController
@RequestMapping("/transcription")
@RequiredArgsConstructor
@Tag(name = "Transcription", description = "Audio transcription operations")
public class TranscriptionController {

    private final TranscriptionService transcriptionService;
    private final CurrentActorService currentActorService;

    @Operation(summary = "Get Transcription Policy", description = "Get transcription configuration for the facility")
    @GetMapping("/policy")
    public ResponseEntity<TranscriptionPolicy> getPolicy(
            HttpServletRequest request,
            @RequestHeader(value = "X-Facility-Id", required = false) Long facilityIdFromHeader) {

        CurrentActor actor = currentActorService.actorFromRequest(request);

        Long facilityId;
        if (actor != null) {
            facilityId = actor.getFacilityId();
        } else if (facilityIdFromHeader != null) {
            facilityId = facilityIdFromHeader;
        } else {
            throw HttpException.badRequest(
                    "Facility ID required",
                    "Either provide authentication or X-Facility-Id header");
        }

        TranscriptionPolicy policy = transcriptionService.getPolicy(facilityId);
        return ResponseEntity.ok(policy);
    }

    @Operation(summary = "Transcribe Audio", description = "Transcribe an audio file. Optionally provide your own API key.")
    @PostMapping("/transcribe")
    public ResponseEntity<TranscriptionResult> transcribe(
            HttpServletRequest request,
            @RequestParam("prompt") String prompt,
            @RequestParam("audioFile") MultipartFile audioFile,
            @RequestParam(value = "apiKey", required = false) String apiKey,
            @RequestHeader(value = "X-Facility-Id", required = false) Long facilityIdFromHeader) {

        CurrentActor actor = currentActorService.actorFromRequest(request);

        // Determine facility ID: use actor's facility if authenticated, otherwise use header
        Long facilityId;
        if (actor != null) {
            facilityId = actor.getFacilityId();
        } else if (facilityIdFromHeader != null) {
            facilityId = facilityIdFromHeader;
        } else {
            // No facility ID available - return error
            throw HttpException.badRequest(
                    "Facility ID required",
                    "Either provide authentication or X-Facility-Id header");
        }

        TranscriptionResult result = transcriptionService.transcribe(actor, facilityId, prompt, audioFile, apiKey);
        return ResponseEntity.ok(result);
    }
}
