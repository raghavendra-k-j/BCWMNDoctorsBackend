package sentia.aryamba.clinic_mgmt.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MError;
import sentia.aryamba.clinic_mgmt.modules.doctormgnt.models.ConsultationFeeInfo;
import sentia.aryamba.clinic_mgmt.modules.doctormgnt.service.QueryDoctorConsultationFeeService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentActorService;

@RestController
@RequestMapping("/doctor-consultation-fee")
@RequiredArgsConstructor
@Tag(name = "Doctor Consultation Fee Management", description = "Operations related to doctor consultation fee management")
public class DoctorFeeMgmtController {

    private final QueryDoctorConsultationFeeService queryDoctorConsultationFeeService;
    private final CurrentActorService currentActorService;
    private final AppMessageSource ms;

    @GetMapping("/{doctorId}/appt-type/{apptTypeId}")
    @Operation(summary = "Get Doctor Consultation Fee by Doctor ID and Appointment Type ID")
    public ResponseEntity<ConsultationFeeInfo> getDoctorFeeByApptType(HttpServletRequest servletRequest, @PathVariable Long doctorId, @PathVariable Long apptTypeId) {
        currentActorService.requireActorFromRequest(servletRequest);
        var feeInfo = queryDoctorConsultationFeeService.getDoctorConsultationFeeByDoctorAndApptType(doctorId,apptTypeId);
        if (feeInfo == null) {
            HttpError httpError = HttpError.notFound(ms.get(MError.resource_not_found_title), ms.get(MError.resource_not_found_details, "Doctor Consultation Fee", "Doctor ID: " + doctorId + " and Appointment Type ID: " + apptTypeId));
            throw HttpException.fromError(httpError);
        }
        return ResponseEntity.ok(feeInfo);
    }

    @GetMapping("/fallback-fee")
    @Operation(summary = "Get Fallback Consultation Fee")
    public ResponseEntity<ConsultationFeeInfo> getFallbackFee(HttpServletRequest servletRequest) {
        CurrentActor currentActor = currentActorService.requireActorFromRequest(servletRequest);
        var feeInfo = queryDoctorConsultationFeeService.getFallbackConsultationFee(currentActor.getFacilityId());
        return ResponseEntity.ok(feeInfo);
    }

}
