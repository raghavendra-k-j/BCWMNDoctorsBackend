package sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.razorpay;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@RequiredArgsConstructor
@Validated
public class WebhookDtoMapper {


    public RazorpayWebhookPayload buildCommonPayload() {
        RazorpayWebhookPayload payload = new RazorpayWebhookPayload();
    }

}
