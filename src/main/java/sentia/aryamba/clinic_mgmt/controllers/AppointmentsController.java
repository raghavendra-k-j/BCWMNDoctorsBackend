package sentia.aryamba.clinic_mgmt.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.*;
import sentia.aryamba.clinic_mgmt.modules.appointments.services.*;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedRes;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentActorService;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.models.DoctorSlotListItem;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.models.QueryDoctorSlotsReq;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.services.QueryDoctorSlotsService;

import java.util.List;

@RestController
@RequestMapping("/appointments")
@RequiredArgsConstructor
@Tag(name = "Appointments")
public class AppointmentsController {

    private final QueryDoctorSlotsService queryDoctorSlotsService;
    private final CurrentActorService currentActorService;
    private final CreateApptService createApptService;
    private final CancelApptService cancelApptService;
    private final RescheduleApptService rescheduleApptService;
    private final ApptRescheduleHistoryService apptRescheduleHistoryService;
    private final QueryApptService queryApptService;
    private final ApptDetailsService apptDetailsService;
    private final ConfirmApptService confirmApptService;
    private final CompleteApptService completeApptService;
    private final ApptMeetingService apptMeetingService;
    private final ApptConfigHelper apptConfigHelper;
    private final ApptPaymentCaptureService apptPaymentCaptureService;
    private final CaptureApptPaymentWebhookService captureApptPaymentWebhookService;
    private final SyncApptPaymentService syncApptPaymentService;


    @Operation(summary = "Get the shared configurations related to appointments")
    @GetMapping("/configurations")
    public ResponseEntity<?> getApptConfigurations(HttpServletRequest servletRequest) {
        CurrentActor actor = currentActorService.requireActorFromRequest(servletRequest);
        var configurations = apptConfigHelper.getApptConfigurations(actor.getFacilityId());
        return ResponseEntity.ok(configurations);
    }


    @PostMapping("/availability/search")
    @Operation(summary = "Search available doctor slots")
    public ResponseEntity<PagedRes<DoctorSlotListItem>> searchAvailability(HttpServletRequest request, @RequestBody QueryDoctorSlotsReq req) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        PagedRes<DoctorSlotListItem> result = queryDoctorSlotsService.queryDoctorSlots(actor, req);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/create")
    @Operation(summary = "Create a new appointment")
    public ResponseEntity<?> createAppointment(HttpServletRequest request, @Valid @RequestBody CreateApptReq req) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        var res = createApptService.createAppt(actor, req);
        return ResponseEntity.ok(res);
    }

    @GetMapping("/{apptId}/cancellation-context")
    @Operation(summary = "Get cancellation context including refund details for UI preview")
    public ResponseEntity<CancellationContext> getCancellationContext(HttpServletRequest request, @Parameter(description = "ID of the appointment") @PathVariable Long apptId) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        CancellationContext ctx = cancelApptService.getCancellationContext(actor, apptId);
        return ResponseEntity.ok(ctx);
    }

    @PostMapping("/{apptId}/cancel")
    @Operation(summary = "Cancel an appointment")
    public ResponseEntity<?> cancelAppointment(HttpServletRequest request, @Parameter(description = "ID of the appointment") @PathVariable Long apptId, @Valid @RequestBody CancelApptReq req) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        var res = cancelApptService.cancelAppt(actor, apptId, req);
        return ResponseEntity.ok(res);
    }

    @PostMapping("/{apptId}/reschedule")
    @Operation(summary = "Reschedule an appointment to a new time slot")
    public ResponseEntity<ApptDetails> rescheduleAppointment(HttpServletRequest request, @Parameter(description = "ID of the appointment") @PathVariable Long apptId, @Valid @RequestBody RescheduleApptReq req) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        var res = rescheduleApptService.rescheduleAppt(actor, apptId, req);
        return ResponseEntity.ok(res);
    }

    @PostMapping("/query")
    @Operation(summary = "Search existing appointments")
    public ResponseEntity<PagedRes<ApptListItem>> queryAppts(HttpServletRequest request, @RequestBody QueryApptsReq req) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        PagedRes<ApptListItem> result = queryApptService.queryAppts(actor, req);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{apptId}")
    @Operation(summary = "Get appointment details")
    public ResponseEntity<ApptDetails> getApptDetails(HttpServletRequest request, @Parameter(description = "ID of the appointment") @PathVariable Long apptId) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        ApptDetails details = apptDetailsService.getApptDetailsById(actor, apptId);
        return ResponseEntity.ok(details);
    }

    @GetMapping("/{apptId}/reschedule-history")
    @Operation(summary = "Get reschedule history for an appointment")
    public ResponseEntity<List<RescheduleHistoryItem>> getRescheduleHistory(HttpServletRequest request, @Parameter(description = "ID of the appointment") @PathVariable Long apptId) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        var history = apptRescheduleHistoryService.getRescheduleHistory(actor, apptId);
        return ResponseEntity.ok(history);
    }

    @GetMapping("/{apptId}/payment-info")
    @Operation(summary = "Get payment information")
    public ResponseEntity<?> getPaymentInfo(HttpServletRequest request, @Parameter(description = "ID of the appointment") @PathVariable Long apptId) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        var paymentInfo = apptDetailsService.getApptPaymentInfo(actor, apptId);
        return ResponseEntity.ok(paymentInfo);
    }

    @PostMapping("/{apptId}/capture-payment")
    @Operation(summary = "Capture payment success response from the client")
    public ResponseEntity<Void> capturePayment(@PathVariable Long apptId, @Valid @RequestBody CaptureApptPaymentReq req) {
        apptPaymentCaptureService.capturePayment(req);
        return ResponseEntity.ok().build();
    }


    @PostMapping("/{apptId}/confirm")
    @Operation(summary = "Confirm appointment")
    public ResponseEntity<?> confirmAppt(HttpServletRequest request, @Parameter(description = "ID of the appointment") @PathVariable Long apptId) {
        CurrentStaff actor = currentActorService.requireFromRequest(request);
        var res = confirmApptService.confirmAppt(actor, apptId);
        return ResponseEntity.ok(res);
    }

    @PostMapping("/{apptId}/complete")
    @Operation(summary = "Complete appointment - marks appointment as completed and records meeting end time")
    public ResponseEntity<?> completeAppt(HttpServletRequest request, @Parameter(description = "ID of the appointment") @PathVariable Long apptId) {
        CurrentStaff actor = currentActorService.requireFromRequest(request);
        var res = completeApptService.completeAppt(actor, apptId);
        return ResponseEntity.ok(res);
    }

    @GetMapping("/meeting/{meetingUid}/detail")
    @Operation(summary = "Get video meeting details by meeting UID, participant ID, and password")
    public ResponseEntity<?> getMeetingDetails(@Parameter(description = "Meeting UID") @PathVariable String meetingUid, @Parameter(description = "Participant ID for security validation") @RequestParam Long participantId, @Parameter(description = "Participant password for security validation") @RequestParam String password) {
        var meetingDetails = apptMeetingService.getMeetingDetailsByUid(meetingUid, participantId, password);
        return ResponseEntity.ok(meetingDetails);
    }

    @PostMapping("/meeting/join")
    @Operation(summary = "Join meeting - generates Zoom token and new session token")
    public ResponseEntity<?> joinMeeting(@Parameter(description = "Session token") @RequestParam String token) {
        var meetingToken = apptMeetingService.generateMeetingToken(token);
        return ResponseEntity.ok(meetingToken);
    }

    @PostMapping("/meeting/validate")
    @Operation(summary = "Validate session token - for client polling")
    public ResponseEntity<?> validateSession(@Parameter(description = "Session token") @RequestParam String token) {
        var result = apptMeetingService.validateSession(token);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/meeting/leave")
    @Operation(summary = "Leave meeting - marks session as ended")
    public ResponseEntity<?> leaveMeeting(@Parameter(description = "Session token") @RequestParam String token) {
        apptMeetingService.leaveSession(token);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/meeting/{meetingId}/participants")
    @Operation(summary = "Add participant to meeting")
    public ResponseEntity<?> addParticipant(HttpServletRequest request, @Parameter(description = "Meeting ID") @PathVariable Long meetingId, @RequestParam(required = false) Long staffId, @RequestParam(required = false) Long patientId) {
        var participant = apptMeetingService.addParticipant(meetingId, staffId, patientId);
        return ResponseEntity.ok(participant);
    }


    //#region Active Meeting Management

    @GetMapping("/meeting/active")
    @Operation(summary = "Get the currently active meeting for the authenticated user")
    public ResponseEntity<?> getActiveMeeting(HttpServletRequest request) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);

        Long staffId = null;
        Long patientId = null;

        if (actor.getType().isStaff()) {
            staffId = actor.getId();
        } else if (actor.getType().isPatient()) {
            patientId = actor.getId();
        }

        var activeMeeting = apptMeetingService.getActiveMeeting(staffId, patientId);
        if (activeMeeting == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(activeMeeting);
    }

    @PostMapping("/meeting/force-end")
    @Operation(summary = "Force end the current active meeting session for the authenticated user")
    public ResponseEntity<?> forceEndMeeting(HttpServletRequest request) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);

        Long staffId = null;
        Long patientId = null;

        if (actor.getType().isStaff()) {
            staffId = actor.getId();
        } else if (actor.getType().isPatient()) {
            patientId = actor.getId();
        }

        boolean ended = apptMeetingService.forceEndMeeting(staffId, patientId);
        if (ended) {
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.noContent().build();
    }
    //#endregion


    //#region Payment Sync

    @PostMapping("/{apptId}/payments/sync")
    @Operation(summary = "Manually sync payment status from payment gateway and capture if authorized")
    public ResponseEntity<SyncApptPaymentRes> syncPayment(HttpServletRequest request, @Parameter(description = "ID of the appointment") @PathVariable Long apptId) {
        currentActorService.requireStaffFromRequest(request);
        var result = syncApptPaymentService.syncPayment(apptId);
        return ResponseEntity.ok(result);
    }
    //#endregion


    //#region Payment Gateway Webhooks

    @PostMapping("/pg-webhook/authorized")
    @Operation(summary = "Handle Razorpay payment.authorized webhook")
    public ResponseEntity<Void> handleAuthorizedWebhook(@RequestBody String payload, @RequestHeader("X-Razorpay-Signature") String signature) {
        captureApptPaymentWebhookService.processWebhook(payload, signature);
        return ResponseEntity.ok().build();
    }
    //#endregion
}
