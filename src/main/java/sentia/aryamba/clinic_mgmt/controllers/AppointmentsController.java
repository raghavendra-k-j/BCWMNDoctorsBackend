package sentia.aryamba.clinic_mgmt.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.models.ApptCancellationPreview;
import sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.models.ApptCompleteReq;
import sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.models.CancelApptReq;
import sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.services.ApptCancellationPreviewService;
import sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.services.ApptCompleteService;
import sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.services.CancelApptService;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.*;
import sentia.aryamba.clinic_mgmt.modules.appointments.paymentaccept.AcceptPaymentFromClientService;
import sentia.aryamba.clinic_mgmt.modules.appointments.paymentaccept.AcceptPaymentFromWebhookService;
import sentia.aryamba.clinic_mgmt.modules.appointments.paymentaccept.AcceptPaymentReconcileService;
import sentia.aryamba.clinic_mgmt.modules.appointments.paymentaccept.models.AcceptPaymentFromClientReq;
import sentia.aryamba.clinic_mgmt.modules.appointments.paymentaccept.models.AcceptPaymentReconcileReq;
import sentia.aryamba.clinic_mgmt.modules.appointments.services.*;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedRes;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PgWebhookEvent;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.razorpay.RazorpayWebhookDTOMapper;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.razorpay.RazorpayWebhookEvent;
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
@Validated
@Tag(name = "Appointments")
public class AppointmentsController {

    private final QueryDoctorSlotsService queryDoctorSlotsService;
    private final CurrentActorService currentActorService;
    private final CreateApptService createApptService;
    private final CancelApptService cancelApptService;
    private final ApptCancellationPreviewService apptCancellationPreviewService;
    private final RescheduleApptService rescheduleApptService;
    private final ApptRescheduleHistoryService apptRescheduleHistoryService;
    private final QueryApptService queryApptService;
    private final ApptDetailsService apptDetailsService;
    private final ApptCompleteService apptCompleteService;
    private final ApptMeetingService apptMeetingService;
    private final ApptHelper apptHelper;
    private final AcceptPaymentReconcileService acceptPaymentReconcileService;
    private final AcceptPaymentFromClientService acceptPaymentFromClientService;
    private final AcceptPaymentFromWebhookService acceptPaymentFromWebhookService;
    private final RazorpayWebhookDTOMapper razorpayWebhookDTOMapper;


    //#region Scheduling Policy
    // Code Review: COMPLETED
    @Operation(summary = "Get the shared scheduling policy related to appointments")
    @GetMapping("/scheduling-policy")
    public ResponseEntity<?> getSchedulingPolicy(HttpServletRequest servletRequest) {
        CurrentActor actor = currentActorService.requireActorFromRequest(servletRequest);
        ApptSchedulingPolicy configurations = apptHelper.getApptSchedulingPolicy(actor.getFacilityId(), actor.getType());
        return ResponseEntity.ok(configurations);
    }
    //#endregion


    //#region Availability

    @PostMapping("/availability/search")
    @Operation(summary = "Search available doctor slots")
    public ResponseEntity<PagedRes<DoctorSlotListItem>> searchAvailability(HttpServletRequest request, @RequestBody QueryDoctorSlotsReq req) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        PagedRes<DoctorSlotListItem> result = queryDoctorSlotsService.queryDoctorSlots(actor, req);
        return ResponseEntity.ok(result);
    }
    //#endregion


    //#region Create Appointment
    //Code Review: COMPLETED
    @PostMapping("/create")
    @Operation(summary = "Create a new appointment")
    public ResponseEntity<?> createAppointment(HttpServletRequest request, @Valid @RequestBody CreateApptReq req) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        ApptDetails apptDetails = createApptService.createAppt(actor, req);
        return ResponseEntity.ok(apptDetails);
    }
    //#endregion


    //#region Cancellation
    @GetMapping("/{apptId}/cancellation-preview")
    @Operation(summary = "Get cancellation preview including refund details for UI preview")
    public ResponseEntity<ApptCancellationPreview> getApptCancellationPreview(HttpServletRequest request, @PathVariable Long apptId) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        ApptCancellationPreview apptCancellationPreview = apptCancellationPreviewService.getCancellationPreview(actor, apptId);
        return ResponseEntity.ok(apptCancellationPreview);
    }

    @PostMapping("/{apptId}/cancel")
    @Operation(summary = "Cancel an appointment")
    public ResponseEntity<?> cancelAppointment(HttpServletRequest request, @PathVariable Long apptId, @Valid @RequestBody CancelApptReq req) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        req.setApptId(apptId);
        ApptDetails apptDetails = cancelApptService.cancel(actor, req);
        return ResponseEntity.ok(apptDetails);
    }
    //#endregion


    //#region Reschedule Appointment

    @PostMapping("/{apptId}/reschedule")
    @Operation(summary = "Reschedule an appointment to a new time slot")
    public ResponseEntity<ApptDetails> rescheduleAppointment(HttpServletRequest request, @PathVariable Long apptId, @Valid @RequestBody RescheduleApptReq req) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        ApptDetails apptDetails = rescheduleApptService.rescheduleAppt(actor, apptId, req);
        return ResponseEntity.ok(apptDetails);
    }
    //#endregion


    //#region Query & Details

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
    //#endregion


    //#region Payment Operations

    @GetMapping("/{apptId}/payment-info")
    @Operation(summary = "Get payment information")
    public ResponseEntity<?> getPaymentInfo(HttpServletRequest request, @Parameter(description = "ID of the appointment") @PathVariable Long apptId) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        var paymentInfo = apptDetailsService.getApptPaymentInfo(actor, apptId);
        return ResponseEntity.ok(paymentInfo);
    }
    //#endregion


    //#region Appointment Completion
    // Code Review: COMPLETED
    @PostMapping("/{apptId}/complete")
    @Operation(summary = "Complete appointment - marks appointment as completed")
    public ResponseEntity<?> completeAppt(HttpServletRequest request, @PathVariable Long apptId, @Valid @RequestBody ApptCompleteReq req) {
        CurrentStaff actor = currentActorService.requireStaffFromRequest(request);
        req.setApptId(apptId);
        ApptDetails apptDetails = apptCompleteService.completeAppt(actor, req);
        return ResponseEntity.ok(apptDetails);
    }
    //#endregion


    //#region Meeting Operations

    @GetMapping("/meeting/{meetingUid}/details")
    @Operation(summary = "Get video meeting details by meeting UID, participant ID, and password")
    public ResponseEntity<?> getMeetingDetails(@PathVariable String meetingUid, @RequestParam Long participantId, @RequestParam String password) {
        MeetingDetails meetingDetails = apptMeetingService.getMeetingDetailsByUid(meetingUid, participantId, password);
        return ResponseEntity.ok(meetingDetails);
    }

    @PostMapping("/meeting/{meetingUid}/token")
    @Operation(summary = "Generate meeting token using meeting UID, participant ID, and password")
    public ResponseEntity<?> getMeetingToken(@PathVariable String meetingUid, @RequestParam Long participantId, @RequestParam String password) {
        MeetingToken meetingToken = apptMeetingService.generateMeetingTokenByCredentials(meetingUid, participantId, password);
        return ResponseEntity.ok(meetingToken);
    }

    @PostMapping("/meeting/join")
    @Operation(summary = "Join meeting - generates Zoom token and new session token (deprecated: use /meeting/{meetingUid}/token instead)")
    public ResponseEntity<?> joinMeeting(@Parameter(description = "Session token") @RequestParam String token) {
        MeetingToken meetingToken = apptMeetingService.generateMeetingToken(token);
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
    public ResponseEntity<?> addParticipant(HttpServletRequest request, @PathVariable String meetingId, @RequestParam(required = false) Long staffId, @RequestParam(required = false) String patientId) {
        var participant = apptMeetingService.addParticipant(meetingId, staffId, patientId);
        return ResponseEntity.ok(participant);
    }
    //#endregion


    //#region Active Meeting Management

    @GetMapping("/meeting/active")
    @Operation(summary = "Get the currently active meeting for the authenticated user")
    public ResponseEntity<?> getActiveMeeting(HttpServletRequest request) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);

        Long staffId = null;
        String patientId = null;

        if (actor.getType().isStaff()) {
            staffId = actor.getId();
        } else if (actor.getType().isPatient()) {
            patientId = actor.getId().toString();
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
        String patientId = null;

        if (actor.getType().isStaff()) {
            staffId = actor.getId();
        } else if (actor.getType().isPatient()) {
            patientId = actor.getId().toString();
        }

        boolean ended = apptMeetingService.forceEndMeeting(staffId, patientId);
        if (ended) {
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.noContent().build();
    }
    //#endregion


    //#region Payment Sync


    @PostMapping("/{apptId}/payment/reconcile")
    @Operation(summary = "Reconcile appointment payment status with PG")
    public ResponseEntity<ApptDetails> reconcilePayment(HttpServletRequest request, @RequestBody AcceptPaymentReconcileReq req) {
        CurrentActor actor = currentActorService.actorFromRequest(request);
        ApptDetails result = acceptPaymentReconcileService.acceptReconcile(req);
        return ResponseEntity.ok(result);
    }
    //#endregion


    //#region Capture Payments from Client
    @PostMapping("/{apptId}/capture-payment")
    @Operation(summary = "Capture payment success response from the client")
    public ResponseEntity<?> capturePayment(@PathVariable Long apptId, @Valid @RequestBody AcceptPaymentFromClientReq req) {
        req.setApptId(apptId);
        ApptDetails apptDetails = acceptPaymentFromClientService.acceptFromClient(req);
        return ResponseEntity.ok(apptDetails);
    }
    //#endregion


    //#region Payment Gateway Webhooks
    @PostMapping("/webhooks/razorpay/payments")
    @Operation(summary = "Handle Razorpay Payment Webhook")
    public ResponseEntity<?> handleAuthorizedWebhook(@RequestBody String jsonPayload, @NotBlank @RequestHeader("X-Razorpay-Signature") String signature) {
        RazorpayWebhookEvent webhookEvent = razorpayWebhookDTOMapper.parseWebhookEvent(jsonPayload);
        PgWebhookEvent pgWebhookEvent = razorpayWebhookDTOMapper.toPgWebhookEvent(webhookEvent);
        acceptPaymentFromWebhookService.acceptPayment(jsonPayload, signature, pgWebhookEvent);
        return ResponseEntity.ok(webhookEvent);
    }
    //#endregion
}
