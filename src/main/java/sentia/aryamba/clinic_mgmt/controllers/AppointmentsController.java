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
import sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.models.CancelApptReq;
import sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.models.CancellationReasonInfo;
import sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.models.CancellationReasonPurpose;
import sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.models.CancelMultipleApptReq;
import sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.services.*;
import sentia.aryamba.clinic_mgmt.modules.appointments.meeting.ApptMeetingService;
import sentia.aryamba.clinic_mgmt.modules.appointments.meeting.MeetingHeartbeatService;
import sentia.aryamba.clinic_mgmt.modules.appointments.meeting.MeetingParticipantsService;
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

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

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
    private final ApptDetailsService apptDetailsService;
    private final ApptCompleteService apptCompleteService;
    private final ApptMeetingService apptMeetingService;
    private final MeetingHeartbeatService heartbeatService;
    private final ApptHelper apptHelper;
    private final AcceptPaymentReconcileService acceptPaymentReconcileService;
    private final AcceptPaymentFromClientService acceptPaymentFromClientService;
    private final AcceptPaymentFromWebhookService acceptPaymentFromWebhookService;
    private final RazorpayWebhookDTOMapper razorpayWebhookDTOMapper;
    private final QueryApptListService queryApptListService;
    private final MeetingParticipantsService meetingParticipantsService;
    private final ApptOngoingService apptOngoingService;
    private final SlotAvailabilityService slotAvailabilityService;
    private final MultipleApptCancellationPreviewService multipleApptCancellationPreviewService;
    private final CancelMultipleApptService cancelMultipleApptService;
    private final ExpiredApptCountService expiredApptCountService;
    private final MeetingRealtimeStatusApi meetingRealtimeStatusApi;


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

    @PostMapping("/slot-availability/verify")
    @Operation(summary = "Verify if a slot is still available for booking")
    public ResponseEntity<Map<String, Boolean>> verifySlotAvailability(
            HttpServletRequest request,
            @Valid @RequestBody VerifySlotAvailabilityReq req) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        boolean isAvailable = slotAvailabilityService.verifySlotAvailability(actor, req);
        return ResponseEntity.ok(Collections.singletonMap("isAvailable", isAvailable));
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

    @GetMapping("/cancellation-reasons")
    @Operation(summary = "Get cancellation reasons for the current actor")
    public ResponseEntity<List<CancellationReasonInfo>> getCancellationReasons(
            HttpServletRequest request,
            @RequestParam(required = false) CancellationReasonPurpose purpose) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        List<CancellationReasonInfo> reasons = apptCancellationPreviewService.getCancellationReasons(actor, purpose);
        return ResponseEntity.ok(reasons);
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

    @GetMapping("/{apptId}/reschedule-history")
    @Operation(summary = "Get reschedule history for an appointment")
    public ResponseEntity<List<RescheduleHistoryItem>> getRescheduleHistory(HttpServletRequest request, @Parameter(description = "ID of the appointment") @PathVariable Long apptId) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        var history = apptRescheduleHistoryService.getRescheduleHistory(actor, apptId);
        return ResponseEntity.ok(history);
    }
    //#endregion


    //#region Query & Details

    @PostMapping("/query")
    @Operation(summary = "Search existing appointments")
    public ResponseEntity<QueryApptListRes> queryAppts(HttpServletRequest request, @RequestBody QueryApptListReq req) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        QueryApptListRes result = queryApptListService.queryApptList(actor, req);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/expired-count")
    @Operation(summary = "Get expired appointment count for the current actor")
    public ResponseEntity<ExpiredApptCountRes> getExpiredAppointmentCount(HttpServletRequest request) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        ExpiredApptCountRes result = expiredApptCountService.getExpiredCount(actor);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/expired-reminder-status")
    @Operation(summary = "Get expired appointment reminder status for the current actor")
    public ResponseEntity<ExpiredApptReminderStatusRes> getExpiredAppointmentReminderStatus(HttpServletRequest request) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        ExpiredApptReminderStatusRes result = expiredApptCountService.getExpiredReminderStatus(actor);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/ongoing")
    @Operation(summary = "Get the ongoing appointment for the current user (doctor or patient)")
    public ResponseEntity<ApptDetails> getOngoingAppointment(HttpServletRequest request) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        ApptDetails apptDetails = apptOngoingService.getOngoingAppointment(actor);
        if (apptDetails == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(apptDetails);
    }

    @GetMapping("/{apptId}")
    @Operation(summary = "Get appointment details")
    public ResponseEntity<ApptDetails> getApptDetails(HttpServletRequest request, @Parameter(description = "ID of the appointment") @PathVariable Long apptId) {
        CurrentActor actor = currentActorService.actorFromRequest(request);
        ApptDetails details = apptDetailsService.getApptDetailsById(actor, apptId);
        return ResponseEntity.ok(details);
    }

    @GetMapping("/last-successful")
    @Operation(summary = "Get the last successful (completed) appointment for a patient")
    public ResponseEntity<ApptDetails> getLastSuccessfulAppointment(
            HttpServletRequest request,
            @Parameter(description = "Patient ID to query")
            @RequestParam @NotBlank String patientId) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        ApptDetails apptDetails = apptDetailsService.getLastSuccessfulAppointment(actor, patientId);

        if (apptDetails == null) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(apptDetails);
    }


    //#endregion


    //#region Appointment Completion
    // Code Review: COMPLETED
    @PostMapping("/{apptId}/complete")
    @Operation(summary = "Complete appointment - marks appointment as completed")
    public ResponseEntity<?> completeAppt(HttpServletRequest request, @PathVariable Long apptId) {
        CurrentStaff actor = currentActorService.requireStaffFromRequest(request);
        ApptDetails apptDetails = apptCompleteService.completeAppt(actor, apptId);
        return ResponseEntity.ok(apptDetails);
    }
    //#endregion


    //#region Meeting Operations

    @GetMapping("/meeting/active")
    @Operation(summary = "Checks if the staff member is already in a live meeting elsewhere")
    public ResponseEntity<ActiveMeetingInfo> getActiveMeetingForStaff(
            HttpServletRequest request,
            @RequestParam(required = false, defaultValue = "ACTIVE_MEETING") ActiveMeetingFetchPurpose purpose) {
        CurrentStaff staff = currentActorService.requireStaffFromRequest(request);

        ActiveMeetingInfo info = apptMeetingService.getActiveMeetingForStaff(staff, purpose);

        if (info == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(info);
    }

    @PostMapping("/meeting/leave")
    @Operation(summary = "Marks the participant as left")
    public ResponseEntity<Void> leaveMeeting(@RequestParam String sessionToken) {
        apptMeetingService.leaveMeeting(sessionToken);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/meeting/{meetingId}")
    @Operation(summary = "Fetches details (Doctor, Patient, Start Time) for the lobby/screen")
    public ResponseEntity<MeetingDetails> getMeetingDetails(
            @PathVariable String meetingId,
            @RequestParam Long participantId,
            @RequestParam String password) {
        MeetingDetails details = apptMeetingService.getMeetingDetails(meetingId, participantId, password);
        return ResponseEntity.ok(details);
    }

    @PostMapping("/meeting/{meetingId}/heartbeat")
    @Operation(summary = "Updates participant's presence location and returns meeting status with all participants' presence.")
    public ResponseEntity<MeetingStatusRes> heartbeat(@PathVariable String meetingId, @Valid @RequestBody HeartbeatReq req) {
        MeetingStatusRes status = heartbeatService.heartbeat(meetingId, req);
        return ResponseEntity.ok(status);
    }

    @PostMapping("/meeting/{meetingId}/join")
    @Operation(summary = "Authenticates and joins a session")
    public ResponseEntity<MeetingToken> joinMeeting(
            @PathVariable String meetingId,
            @RequestParam Long meetingParticipantId,
            @RequestParam String password) {
        MeetingToken token = apptMeetingService.joinMeeting(meetingId, meetingParticipantId, password);
        return ResponseEntity.ok(token);
    }

    @PostMapping("/meeting/{meetingId}/guest-participants")
    @Operation(summary = "Add a guest participant to the meeting")
    public ResponseEntity<MeetingParticipantInfo> addGuestParticipant(
            HttpServletRequest request,
            @PathVariable String meetingId,
            @Valid @RequestBody AddMeetingParticipantReq req) {
        CurrentStaff staff = currentActorService.requireStaffFromRequest(request);
        MeetingParticipantInfo response = meetingParticipantsService.addGuestParticipant(staff, meetingId, req);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/meeting/{meetingId}/guest-participants/{participantId}")
    @Operation(summary = "Remove guest participant from the meeting")
    public ResponseEntity<Void> removeGuestParticipant(
            HttpServletRequest request,
            @PathVariable String meetingId,
            @PathVariable Long participantId) {
        CurrentStaff staff = currentActorService.requireStaffFromRequest(request);
        meetingParticipantsService.removeGuestParticipant(staff, meetingId, participantId);
        return ResponseEntity.ok().build();
    }
    //#endregion


    //#region Payment Operations

    @GetMapping("/{apptId}/payment-info")
    @Operation(summary = "Get payment information")
    public ResponseEntity<?> getPaymentInfo(HttpServletRequest request, @PathVariable Long apptId) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        var paymentInfo = apptDetailsService.getApptPaymentInfo(actor, apptId);
        return ResponseEntity.ok(paymentInfo);
    }

    @PostMapping("/{apptId}/payment/reconcile")
    @Operation(summary = "Reconcile appointment payment status with PG")
    public ResponseEntity<ApptDetails> reconcilePayment(HttpServletRequest request, @RequestBody AcceptPaymentReconcileReq req) {
        CurrentActor actor = currentActorService.actorFromRequest(request);
        ApptDetails result = acceptPaymentReconcileService.acceptReconcile(req);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/{apptId}/capture-payment")
    @Operation(summary = "Capture payment success response from the client")
    public ResponseEntity<?> capturePayment(@PathVariable Long apptId, @Valid @RequestBody AcceptPaymentFromClientReq req) {
        req.setApptId(apptId);
        ApptDetails apptDetails = acceptPaymentFromClientService.acceptFromClient(req);
        return ResponseEntity.ok(apptDetails);
    }

    @PostMapping("/webhooks/razorpay/payments")
    @Operation(summary = "Handle Razorpay Payment Webhook")
    public ResponseEntity<?> handleAuthorizedWebhook(@RequestBody String jsonPayload, @NotBlank @RequestHeader("X-Razorpay-Signature") String signature) {
        RazorpayWebhookEvent webhookEvent = razorpayWebhookDTOMapper.parseWebhookEvent(jsonPayload);
        PgWebhookEvent pgWebhookEvent = razorpayWebhookDTOMapper.toPgWebhookEvent(webhookEvent);
        acceptPaymentFromWebhookService.acceptPayment(jsonPayload, signature, pgWebhookEvent);
        return ResponseEntity.ok(webhookEvent);
    }

    //#region Cancellation
    @GetMapping("/{apptId}/multi-cancellation-preview")
    @Operation(summary = "Get multiple cancellation preview including refund details for UI preview")
    public ResponseEntity<List<ApptCancellationPreview>> getApptCancellationPreview(HttpServletRequest request, @PathVariable List<Long> apptId) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        List<ApptCancellationPreview> apptCancellationPreview = multipleApptCancellationPreviewService.getCancellationPreview(actor, apptId);
        return ResponseEntity.ok(apptCancellationPreview);
    }

    @PostMapping("/{apptIdList}/cancel-multiple-appoinments")
    @Operation(summary = "Cancel multiple appointment")
    public ResponseEntity<?> cancelMultipleAppointment(HttpServletRequest request, @PathVariable List<Long> apptIdList, @Valid @RequestBody CancelMultipleApptReq req) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
            req.setApptIdList(apptIdList);
        List<ApptDetails> apptDetailsList = cancelMultipleApptService.cancel(actor, req);
        return ResponseEntity.ok(apptDetailsList);
    }

    //#endregion


    //#region Meeting Realtime Status

    @PostMapping("/meeting-realtime-status")
    @Operation(summary = "Get realtime meeting live status for a list of appointments")
    public ResponseEntity<MeetingRealtimeStatusListRes> getMeetingRealtimeStatus(
            HttpServletRequest request,
            @Valid @RequestBody MeetingRealtimeStatusListReq req) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        MeetingRealtimeStatusListRes res = meetingRealtimeStatusApi.getMeetingRealtimeStatusList(actor.getFacilityId(), req);
        return ResponseEntity.ok(res);
    }

    //#endregion
}
