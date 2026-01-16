package sentia.aryamba.clinic_mgmt.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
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
    public ResponseEntity<TranscriptionPolicy> getPolicy(HttpServletRequest request) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        TranscriptionPolicy policy = transcriptionService.getPolicy(actor.getFacilityId());
        return ResponseEntity.ok(policy);
    }

    @Operation(summary = "Transcribe Audio", description = "Transcribe an audio file. Optionally provide your own API key.")
    @PostMapping("/transcribe")
    public ResponseEntity<TranscriptionResult> transcribe(
            HttpServletRequest request,
            @RequestParam("prompt") String prompt,
            @RequestParam("audioFile") MultipartFile audioFile,
            @RequestParam(value = "apiKey", required = false) String apiKey) {
        
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        TranscriptionResult result = transcriptionService.transcribe(actor, prompt, audioFile, apiKey);
        return ResponseEntity.ok(result);
    }
}
