package sentia.aryamba.clinic_mgmt.controllers;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptDetails;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptListItem;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.AppointmentType;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ClinicalCategory;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.CreateApptReq;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.QueryApptsReq;
import sentia.aryamba.clinic_mgmt.modules.appointments.services.*;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedRes;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentStaffService;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.models.DoctorSlotListItem;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.models.QueryDoctorSlotsReq;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.services.QueryDoctorSlotsService;

@RestController("appointmentsControllerV2")
@RequestMapping("/v2/appointments")
@RequiredArgsConstructor
@Tag(name = "Appointments")
public class AppointmentsController {

    private final QueryDoctorSlotsService queryDoctorSlotsService;
    private final CurrentStaffService currentStaffService;
    private final CreateApptService createApptService;
    private final QueryApptService queryApptService;
    private final ApptDetailsService apptDetailsService;
    private final ConfirmApptService confirmApptService;
    private final ApptMeetingService apptMeetingService;
    private final ClinicalCategoriesService clinicalCategoriesService;
    private final AppointmentTypeService appointmentTypeService;

    @GetMapping("/clinical-categories")
    public ResponseEntity<List<ClinicalCategory>> getClinicalCategories() {
        List<ClinicalCategory> categories = clinicalCategoriesService.getClinicalCategories();
        return ResponseEntity.ok(categories);
    }

    @GetMapping("/appointment-types")
    public ResponseEntity<List<AppointmentType>> getAppointmentTypes() {
        List<AppointmentType> types = appointmentTypeService.getAppointmentTypes();
        return ResponseEntity.ok(types);
    }

    @PostMapping("/doctor-slots/query")
    public ResponseEntity<PagedRes<DoctorSlotListItem>> queryDoctorSlots(
            HttpServletRequest request,
            @RequestBody QueryDoctorSlotsReq req) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        PagedRes<DoctorSlotListItem> result = queryDoctorSlotsService.queryDoctorSlots(actor, req);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/create")
    public ResponseEntity<?> createAppointment(
            HttpServletRequest request,
            @Valid @RequestBody CreateApptReq req) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        var res = createApptService.createAppt(actor, req);
        return ResponseEntity.ok(res);
    }

    @PostMapping("/query")
    public ResponseEntity<PagedRes<ApptListItem>> queryAppts(
            HttpServletRequest request,
            @RequestBody QueryApptsReq req) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        PagedRes<ApptListItem> result = queryApptService.queryAppts(actor, req);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{apptId}")
    public ResponseEntity<ApptDetails> getApptDetails(HttpServletRequest request, @PathVariable Long apptId) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        ApptDetails details = apptDetailsService.getApptDetailsById(actor, apptId);
        return ResponseEntity.ok(details);
    }

    @GetMapping("/{apptId}/payment-info")
    public ResponseEntity<?> getPaymentInfo(HttpServletRequest request, @PathVariable Long apptId) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        var paymentInfo = apptDetailsService.getApptPaymentInfo(apptId);
        return ResponseEntity.ok(paymentInfo);
    }

    @PostMapping("/{apptId}/confirm")
    public ResponseEntity<?> confirmAppt(HttpServletRequest request, @PathVariable Long apptId) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        var res = confirmApptService.confirmAppt(actor, apptId);
        return ResponseEntity.ok(res);
    }


    @GetMapping("/meeting/{link}/details")
    public ResponseEntity<?> getMeetingDetails(
            HttpServletRequest request,
            @PathVariable String link) {
        var meetingDetails = apptMeetingService.getMeetingDetailsByLink(link);
        return ResponseEntity.ok(meetingDetails);
    }


    @PostMapping("/meeting/{link}/token")
    public ResponseEntity<?> generateMeetingToken(
            HttpServletRequest request,
            @PathVariable String link,
            @RequestBody(required = false) Map<String, String> payload) {
        String guestUserId = payload != null ? payload.get("guestUserId") : null;
        var token = apptMeetingService.generateMeetingToken(link, guestUserId);
        return ResponseEntity.ok(token);
    }

}

