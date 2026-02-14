package sentia.aryamba.clinic_mgmt.modules.doctormgnt.service;

import java.math.BigDecimal;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import sentia.aryamba.clinic_mgmt.modules.doctormgnt.models.ConsultationFeeInfo;
import sentia.aryamba.clinic_mgmt.modules.doctormgnt.repository.DoctorConsultationFeeRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptTypeRepo;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.AppointmentTypeMasterEntity;

@Service
@RequiredArgsConstructor
@Validated
public class QueryDoctorConsultationFeeService {

    private final DoctorConsultationFeeRepo doctorConsultationFeeRepo;
    private final FeeConfigHelper feeConfigHelper;
    private final ApptTypeRepo apptTypeRepo;

    /**
     * Retrieves the doctor consultation fee by doctor id and appointment type id.
     * If no fee is found, returns a default fee info with fee amount as 0 and min
     * amount as 10000.
     */
    public ConsultationFeeInfo getDoctorConsultationFeeByDoctorAndApptType(@NotNull Long doctorId, @NotNull Long apptTypeId, @NotNull Long facilityId) {
        ConsultationFeeInfo feeInfo = doctorConsultationFeeRepo.getDoctorConsultationFeeByDoctorIdAndApptTypeId(doctorId, apptTypeId);
        if (feeInfo == null) {
            AppointmentTypeMasterEntity apptType = apptTypeRepo.findById(apptTypeId).orElse(null);
            if (apptType != null) {
                return getConsultationFeeByApptTypeName(apptType.getName(), facilityId);
            }
            return getFallbackConsultationFee(facilityId);
        }
        return feeInfo;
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

    /**
     * Retrieves the consultation fee by appointment type name using string-based comparison.
     * Fees:
     * - "Reports review" → 400
     * - "Follow-up" → 750
     * - "First-time" → 1000
     * If none match, returns the fallback fee.
     */
    public ConsultationFeeInfo getConsultationFeeByApptTypeName(@NotNull String apptTypeName, @NotNull Long facilityId) {
        ConsultationFeeInfo feeInfo = new ConsultationFeeInfo();

        if (apptTypeName == null || apptTypeName.isBlank()) {
            return getFallbackConsultationFee(facilityId);
        }

        String normalizedTypeName = apptTypeName.trim().toLowerCase();

        switch (normalizedTypeName) {
            case "reports review":
                feeInfo.setFeeAmount(BigDecimal.valueOf(400));
                feeInfo.setMinAmount(feeConfigHelper.getConsultationMinFeeAmount(facilityId));
                feeInfo.setMaxAmount(feeConfigHelper.getConsultationMaxFeeAmount(facilityId));
                break;
            case "follow-up":
                feeInfo.setFeeAmount(BigDecimal.valueOf(750));
                feeInfo.setMinAmount(feeConfigHelper.getConsultationMinFeeAmount(facilityId));
                feeInfo.setMaxAmount(feeConfigHelper.getConsultationMaxFeeAmount(facilityId));
                break;
            case "first-time":
                feeInfo.setFeeAmount(BigDecimal.valueOf(1000));
                feeInfo.setMinAmount(feeConfigHelper.getConsultationMinFeeAmount(facilityId));
                feeInfo.setMaxAmount(feeConfigHelper.getConsultationMaxFeeAmount(facilityId));
                break;
            default:
                return getFallbackConsultationFee(facilityId);
        }

        return feeInfo;
    }

}