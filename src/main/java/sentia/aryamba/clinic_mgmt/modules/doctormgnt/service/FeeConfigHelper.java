package sentia.aryamba.clinic_mgmt.modules.doctormgnt.service;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import sentia.aryamba.clinic_mgmt.modules.configmgmt.services.ConfigService;
import sentia.aryamba.clinic_mgmt.modules.doctormgnt.constants.FeeCommonConst;

@Service
@RequiredArgsConstructor
public class FeeConfigHelper {

    private final ConfigService configService;

    public BigDecimal getConsultationDefaultFeeAmount(Long facilityId) {
        var value = configService.getIntegerValue(facilityId,FeeCommonConst.KEY_CONSULTATION_FALLBACK_DEFAULT_FEE_AMOUNT);
        return value.map(BigDecimal::new).orElse(new BigDecimal(500));
    }

    public BigDecimal getConsultationMinFeeAmount(Long facilityId) {
        var value = configService.getIntegerValue(facilityId, FeeCommonConst.KEY_CONSULTATION_FALLBACK_MIN_FEE_AMOUNT);
        return value.map(BigDecimal::new).orElse(new BigDecimal(0));
    }

    public BigDecimal getConsultationMaxFeeAmount(Long facilityId) {
        var value = configService.getIntegerValue(facilityId, FeeCommonConst.KEY_CONSULTATION_FALLBACK_MAX_FEE_AMOUNT);
        return value.map(BigDecimal::new).orElse(new BigDecimal(1000));
    }

}
