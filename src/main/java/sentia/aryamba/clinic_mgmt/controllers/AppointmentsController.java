package sentia.aryamba.clinic_mgmt.controllers;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptDetails;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptListItem;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.CancelApptReq;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.CancellationContext;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.CreateApptReq;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.QueryApptsReq;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.RescheduleApptReq;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.RescheduleHistoryItem;
import sentia.aryamba.clinic_mgmt.modules.appointments.services.ApptCapturePaymentService;
import sentia.aryamba.clinic_mgmt.modules.appointments.services.ApptConfigHelper;
import sentia.aryamba.clinic_mgmt.modules.appointments.services.ApptDetailsService;
import sentia.aryamba.clinic_mgmt.modules.appointments.services.ApptMeetingService;
import sentia.aryamba.clinic_mgmt.modules.appointments.services.ApptRescheduleHistoryService;
import sentia.aryamba.clinic_mgmt.modules.appointments.services.CancelApptService;
import sentia.aryamba.clinic_mgmt.modules.appointments.services.ConfirmApptService;
import sentia.aryamba.clinic_mgmt.modules.appointments.services.CreateApptService;
import sentia.aryamba.clinic_mgmt.modules.appointments.services.QueryApptService;
import sentia.aryamba.clinic_mgmt.modules.appointments.services.RescheduleApptService;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedRes;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentActorService;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.models.DoctorSlotListItem;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.models.QueryDoctorSlotsReq;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.services.QueryDoctorSlotsService;

@RestController
@RequestMapping("/appointments")
@RequiredArgsConstructor
@Tag(name = "Appointments", description = "Management of appointment booking, cancellations, and video consultations")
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
    private final ApptMeetingService apptMeetingService;
    private final ApptConfigHelper apptConfigHelper;
    private final ApptCapturePaymentService apptCapturePaymentService;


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
        CurrentStaff actor = currentActorService.requireStaffFromRequest(request);
        var res = createApptService.createAppt(actor, req);
        return ResponseEntity.ok(res);
    }

    @GetMapping("/{apptId}/cancellation-context")
    @Operation(summary = "Get cancellation context including refund details for UI preview")
    public ResponseEntity<CancellationContext> getCancellationContext(
            HttpServletRequest request,
            @Parameter(description = "ID of the appointment") @PathVariable Long apptId
    ) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        CancellationContext ctx = cancelApptService.getCancellationContext(actor, apptId);
        return ResponseEntity.ok(ctx);
    }

    @PostMapping("/{apptId}/cancel")
    @Operation(summary = "Cancel an appointment")
    public ResponseEntity<?> cancelAppointment(
            HttpServletRequest request,
            @Parameter(description = "ID of the appointment") @PathVariable Long apptId,
            @Valid @RequestBody CancelApptReq req
    ) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        var res = cancelApptService.cancelAppt(actor, apptId, req);
        return ResponseEntity.ok(res);
    }

    @PostMapping("/{apptId}/reschedule")
    @Operation(summary = "Reschedule an appointment to a new time slot")
    public ResponseEntity<ApptDetails> rescheduleAppointment(
            HttpServletRequest request,
            @Parameter(description = "ID of the appointment") @PathVariable Long apptId,
            @Valid @RequestBody RescheduleApptReq req
    ) {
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
    public ResponseEntity<ApptDetails> getApptDetails(
            HttpServletRequest request,
            @Parameter(description = "ID of the appointment") @PathVariable Long apptId
    ) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        ApptDetails details = apptDetailsService.getApptDetailsById(actor, apptId);
        return ResponseEntity.ok(details);
    }

    @GetMapping("/{apptId}/reschedule-history")
    @Operation(summary = "Get reschedule history for an appointment")
    public ResponseEntity<List<RescheduleHistoryItem>> getRescheduleHistory(
            HttpServletRequest request,
            @Parameter(description = "ID of the appointment") @PathVariable Long apptId
    ) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        var history = apptRescheduleHistoryService.getRescheduleHistory(actor, apptId);
        return ResponseEntity.ok(history);
    }

    @GetMapping("/{apptId}/payment-info")
    @Operation(summary = "Get payment information")
    public ResponseEntity<?> getPaymentInfo(
            HttpServletRequest request,
            @Parameter(description = "ID of the appointment") @PathVariable Long apptId
    ) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        var paymentInfo = apptDetailsService.getApptPaymentInfo(actor, apptId);
        return ResponseEntity.ok(paymentInfo);
    }

    @PostMapping("/{apptId}/capture-payment")
    @Operation(summary = "Capture payment status from payment gateway and confirm appointment if paid")
    public ResponseEntity<ApptDetails> capturePayment(
            HttpServletRequest request,
            @Parameter(description = "ID of the appointment") @PathVariable Long apptId
    ) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        var res = apptCapturePaymentService.capturePayment(actor, apptId);
        return ResponseEntity.ok(res);
    }


    @PostMapping("/{apptId}/confirm")
    @Operation(summary = "Confirm appointment")
    public ResponseEntity<?> confirmAppt(
            HttpServletRequest request,
            @Parameter(description = "ID of the appointment") @PathVariable Long apptId
    ) {
        CurrentStaff actor = currentActorService.requireFromRequest(request);
        var res = confirmApptService.confirmAppt(actor, apptId);
        return ResponseEntity.ok(res);
    }

    @GetMapping("/meeting/{link}/details")
    @Operation(summary = "Get video meeting details")
    public ResponseEntity<?> getMeetingDetails(
            HttpServletRequest request,
            @Parameter(description = "Unique meeting link string") @PathVariable String link
    ) {
        var meetingDetails = apptMeetingService.getMeetingDetailsByLink(link);
        return ResponseEntity.ok(meetingDetails);
    }

    @PostMapping("/meeting/{link}/token")
    @Operation(summary = "Generate meeting token")
    public ResponseEntity<?> generateMeetingToken(
            HttpServletRequest request,
            @Parameter(description = "Unique meeting link string") @PathVariable String link,
            @RequestBody(required = false) Map<String, String> payload
    ) {
        String guestUserId = payload != null ? payload.get("guestUserId") : null;
        var token = apptMeetingService.generateMeetingToken(link, guestUserId);
        return ResponseEntity.ok(token);
    }
}