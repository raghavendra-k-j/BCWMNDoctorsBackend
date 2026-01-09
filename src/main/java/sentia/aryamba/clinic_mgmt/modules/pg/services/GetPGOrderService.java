package sentia.aryamba.clinic_mgmt.modules.pg.services;

import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.Severity;
import sentia.aryamba.clinic_mgmt.modules.pg.exceptions.PaymentGatewayException;
import sentia.aryamba.clinic_mgmt.modules.pg.models.PGOrderDetails;
import sentia.aryamba.clinic_mgmt.modules.pg.models.RazorpayOrder;

/**
 * Service responsible for fetching payment order details via Razorpay.
 * <p>
 * This service wraps the Razorpay SDK to retrieve order information,
 * which is useful for tracking payment status and order lifecycle.
 * </p>
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Validated
public class GetPGOrderService {

    private final RazorpayClientFactory razorpayClientFactory;
    private final RazorPayDataMapper razorPayDataMapper;


    public PGOrderDetails fetchOrderDetails(@NotNull Long facilityId, @NotBlank String orderId) {
        // Create Razorpay client for the facility
        RazorpayClient rzpClient = razorpayClientFactory.createClientOrThrow(facilityId);

        // Fetch order using Razorpay SDK
        Order order = null;
        try {
            order = rzpClient.orders.fetch(orderId);
        } catch (RazorpayException rpe) {
            log.error("Error fetching order from Razorpay for orderId {}: {}", orderId, rpe.getMessage());
            var error = new PaymentGatewayException("Failed to fetch order from Razorpay");
            error.setSeverity(Severity.CRITICAL);
            error.addDataItem("facilityId", facilityId);
            error.addDataItem("orderId", orderId);
            error.setCause(rpe);
            throw error;
        }

        RazorpayOrder rzpOrder = razorPayDataMapper.toRazorpayOrder(order);
        return razorPayDataMapper.toPgOrderDetails(rzpOrder);
    }

}
