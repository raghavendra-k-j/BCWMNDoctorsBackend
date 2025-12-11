package sentia.aryamba.clinic_mgmt.modules.doctormgnt.service;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.doctormgnt.models.DoctorConsultationFeeInfo;
import sentia.aryamba.clinic_mgmt.modules.doctormgnt.repository.DoctorConsultationFeeRepo;

import java.math.BigDecimal;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Validated
public class QueryDoctorConsultationFeeService {

    private final DoctorConsultationFeeRepo doctorConsultationFeeRepo;

    /**
     * Retrieves the doctor consultation fee by doctor id and appointment type id.
     * If no fee is found, returns a default fee info with fee amount as 0 and min amount as 10000.
     */
    public Optional<DoctorConsultationFeeInfo> getDoctorConsultationFeeByDoctorAndApptType(@NotNull Long doctorId, @NotNull Long apptTypeId) {
        var result = doctorConsultationFeeRepo.getDoctorConsultationFeeByDoctorIdAndApptTypeId(doctorId, apptTypeId);
        if (result == null) {
            //TODO: Return default fee info based on the facility policy
            DoctorConsultationFeeInfo defaultFeeInfo = new DoctorConsultationFeeInfo();
            defaultFeeInfo.setDoctorConsultationFeeId(0L);
            defaultFeeInfo.setDoctorId(doctorId);
            defaultFeeInfo.setApptTypeId(apptTypeId);
            defaultFeeInfo.setFeeAmount(new BigDecimal("500"));
            defaultFeeInfo.setMinAmount(new BigDecimal("0"));
            defaultFeeInfo.setMaxAmount(new BigDecimal("10000"));
            return Optional.of(defaultFeeInfo);
        }
        return Optional.of(result);
    }

}