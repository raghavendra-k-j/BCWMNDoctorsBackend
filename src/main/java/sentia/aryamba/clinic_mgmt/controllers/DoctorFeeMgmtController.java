package sentia.aryamba.clinic_mgmt.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import sentia.aryamba.clinic_mgmt.modules.doctormgnt.models.DoctorConsultationFeeInfo;
import sentia.aryamba.clinic_mgmt.modules.doctormgnt.service.QueryDoctorConsultationFeeService;

@RestController
@RequestMapping("/doctor-consultation-fees")
@RequiredArgsConstructor
@Tag(name = "Doctor Consultation Fee Management", description = "Operations related to doctor consultation fee management")
public class DoctorFeeMgmtController {

    private final QueryDoctorConsultationFeeService queryDoctorConsultationFeeService;

    @GetMapping("/{doctorId}/appt-type/{apptTypeId}")
    @Operation(summary = "Get Doctor Consultation Fee by Doctor ID and Appointment Type ID")
    public ResponseEntity<DoctorConsultationFeeInfo> getDoctorFeeByApptType(@PathVariable Long doctorId, @PathVariable Long apptTypeId) {
        var feeInfo = queryDoctorConsultationFeeService.getDoctorConsultationFeeByDoctorAndApptType(doctorId, apptTypeId);
        return feeInfo.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }
}
