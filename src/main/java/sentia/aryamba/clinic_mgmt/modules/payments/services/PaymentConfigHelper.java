package sentia.aryamba.clinic_mgmt.modules.payments.services;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import sentia.aryamba.clinic_mgmt.modules.configmgmt.services.ConfigService;
import sentia.aryamba.clinic_mgmt.modules.payments.constants.PaymentCommonConst;

@Service
@RequiredArgsConstructor
public class PaymentConfigHelper {

    private final ConfigService configService;

    public BigDecimal getMinSupportedAmount(Long facilityId) {
        var value = configService.getIntegerValue(facilityId, PaymentCommonConst.KEY_PAYMENT_MIN_SUPPORTED_AMOUNT);
        return value.map(BigDecimal::new).orElse(new BigDecimal(1));
    }

    public BigDecimal getMaxSupportedAmount(Long facilityId) {
        var value = configService.getIntegerValue(facilityId, PaymentCommonConst.KEY_PAYMENT_MAX_SUPPORTED_AMOUNT);
        return value.map(BigDecimal::new).orElse(new BigDecimal(100000));
    }

}
