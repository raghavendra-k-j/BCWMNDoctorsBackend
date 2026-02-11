package sentia.aryamba.clinic_mgmt.modules.doctormgnt.service;

import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import sentia.aryamba.clinic_mgmt.modules.doctormgnt.models.ConsultationFeeInfo;
import sentia.aryamba.clinic_mgmt.modules.doctormgnt.repository.DoctorConsultationFeeRepo;

@Service
@RequiredArgsConstructor
@Validated
public class QueryDoctorConsultationFeeService {

    private final DoctorConsultationFeeRepo doctorConsultationFeeRepo;
    private final FeeConfigHelper feeConfigHelper;

    /**
     * Retrieves the doctor consultation fee by doctor id and appointment type id.
     * If no fee is found, returns a default fee info with fee amount as 0 and min
     * amount as 10000.
     */
    public ConsultationFeeInfo getDoctorConsultationFeeByDoctorAndApptType(@NotNull Long doctorId, @NotNull Long apptTypeId) {
        return doctorConsultationFeeRepo.getDoctorConsultationFeeByDoctorIdAndApptTypeId(doctorId, apptTypeId);
    }

    /**
     * Retrieves the fallback consultation fee.
     */
    public ConsultationFeeInfo getFallbackConsultationFee(@NotNull Long facilityId) {
        ConsultationFeeInfo defaultFeeInfo = new ConsultationFeeInfo();
        defaultFeeInfo.setFeeAmount(feeConfigHelper.getConsultationDefaultFeeAmount(facilityId));
        defaultFeeInfo.setMinAmount(feeConfigHelper.getConsultationMinFeeAmount(facilityId));
        defaultFeeInfo.setMaxAmount(feeConfigHelper.getConsultationMaxFeeAmount(facilityId));
        return defaultFeeInfo;
    }

}