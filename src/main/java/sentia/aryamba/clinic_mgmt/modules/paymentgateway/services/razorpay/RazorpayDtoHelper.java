package sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.razorpay;

import com.razorpay.Entity;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AppAmtUtils;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.*;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

/**
 * Helper service for converting between Razorpay SDK Entities and internal DTOs/models.
 * <p>
 * Code Review: COMPLETED
 */
@Service
@Validated
@RequiredArgsConstructor
public class RazorpayDtoHelper {

    private final RazorpayEntityHelper rzpEntityHelper;
    private final AppAmtUtils appAmtUtils;


    //#region Razorpay Order DTO Conversions

    /**
     * Converts Razorpay SDK Entity to RazorpayOrder DTO.
     * Code Review: COMPLETED
     */
    public RazorpayOrder razorpayOrderFromEntity(@NotNull Entity rzpEntity) {
        RazorpayOrder rzpOrder = new RazorpayOrder();
        rzpOrder.setId(rzpEntityHelper.getStringNonBlank(rzpEntity, "id"));
        rzpOrder.setAmount(rzpEntityHelper.getInteger(rzpEntity, "amount"));
        rzpOrder.setAmountPaid(rzpEntityHelper.getInteger(rzpEntity, "amount_paid"));
        rzpOrder.setReceipt(rzpEntityHelper.getStringNullable(rzpEntity, "receipt"));
        rzpOrder.setStatus(RazorpayOrderStatus.requireFromValue(rzpEntityHelper.getString(rzpEntity, "status")));
        rzpOrder.setNotes(rzpEntityHelper.getStringMapNullable(rzpEntity, "notes"));
        return rzpOrder;
    }

    /**
     * Converts RazorpayOrder DTO to PgOrder model.
     * Code Review: COMPLETED
     */
    public PgOrder pgOrderFromRazorpayOrder(@NotNull RazorpayOrder rzpOrder) {
        PgOrder pgOrder = new PgOrder();
        pgOrder.setPgOrderId(rzpOrder.getId());
        pgOrder.setReceiptId(rzpOrder.getReceipt());
        pgOrder.setStatus(pgOrderStatusFromRazorpayOrderStatus(rzpOrder.getStatus()));
        pgOrder.setAmount(appAmtUtils.amountMinorToMajor(rzpOrder.getAmount()));
        pgOrder.setAmountPaid(appAmtUtils.amountMinorToMajor(rzpOrder.getAmountPaid()));
        return pgOrder;
    }

    /**
     * Maps RazorpayOrderStatus to PgOrderStatus.
     * Code Review: COMPLETED
     */
    public PgOrderStatus pgOrderStatusFromRazorpayOrderStatus(@NotNull RazorpayOrderStatus rzpStatus) {
        return switch (rzpStatus) {
            case CREATED, ATTEMPTED -> PgOrderStatus.PENDING;
            case PAID -> PgOrderStatus.PAID;
        };
    }
    //#endregion


    //#region Razorpay Payment DTO Conversions

    /**
     * Converts Razorpay SDK Entity to RazorpayPayment DTO.
     * Code Review: COMPLETED
     */
    public RazorpayPayment razorpayPaymentFromEntity(@NotNull Entity rzpEntity) {
        RazorpayPayment rzpPayment = new RazorpayPayment();
        rzpPayment.setId(rzpEntityHelper.getStringNonBlank(rzpEntity, "id"));
        rzpPayment.setOrderId(rzpEntityHelper.getStringNonBlank(rzpEntity, "order_id"));
        rzpPayment.setAmount(rzpEntityHelper.getInteger(rzpEntity, "amount"));
        rzpPayment.setCaptured(rzpEntityHelper.getBoolean(rzpEntity, "captured"));
        rzpPayment.setStatus(RazorpayPaymentStatus.requireFromValue(rzpEntityHelper.getString(rzpEntity, "status")));
        rzpPayment.setMethod(rzpEntityHelper.getStringNullable(rzpEntity, "method"));
        rzpPayment.setAmountRefunded(rzpEntityHelper.getInteger(rzpEntity, "amount_refunded"));
        rzpPayment.setRefundStatus(RazorpayPaymentRefundStatus.fromValue(rzpEntityHelper.getStringNullable(rzpEntity, "refund_status")));
        rzpPayment.setFee(rzpEntityHelper.getIntegerNullable(rzpEntity, "fee"));
        rzpPayment.setCreatedAt(rzpEntityHelper.getLongNullable(rzpEntity, "created_at"));
        return rzpPayment;
    }

    /**
     * Maps RazorpayPaymentRefundStatus to PgPaymentRefundStatus.
     * Code Review: COMPLETED
     */
    public PgPaymentRefundStatus pgPaymentRefundStatusFromRazorpayPaymentRefundStatus(RazorpayPaymentRefundStatus rzpRefundStatus) {
        if (rzpRefundStatus == null) {
            return PgPaymentRefundStatus.NONE;
        }
        return switch (rzpRefundStatus) {
            case PARTIAL -> PgPaymentRefundStatus.PARTIAL;
            case FULL -> PgPaymentRefundStatus.FULL;
        };
    }

    /**
     * Maps RazorpayPaymentStatus to PgPaymentStatus.
     * Code Review: COMPLETED
     */
    public PgPaymentStatus pgPaymentStatusFromRazorpayPaymentStatus(@NotNull RazorpayPaymentStatus rzpStatus) {
        return switch (rzpStatus) {
            case CREATED -> PgPaymentStatus.PENDING;
            case AUTHORIZED -> PgPaymentStatus.AUTHORIZED;
            case CAPTURED -> PgPaymentStatus.CAPTURED;
            case REFUNDED -> PgPaymentStatus.REFUNDED;
            case FAILED -> PgPaymentStatus.FAILED;
        };
    }

    /**
     * Converts RazorpayPayment DTO to PgPayment model.
     * Code Review: COMPLETED
     */
    public PgPayment pgPaymentFromRazorpayPayment(@NotNull RazorpayPayment rzpPayment) {
        PgPayment pgPayment = new PgPayment();
        pgPayment.setPgPaymentId(rzpPayment.getId());
        pgPayment.setPgOrderId(rzpPayment.getOrderId());
        pgPayment.setAmount(appAmtUtils.amountMinorToMajor(rzpPayment.getAmount()));
        pgPayment.setStatus(pgPaymentStatusFromRazorpayPaymentStatus(rzpPayment.getStatus()));
        pgPayment.setMethod(rzpPayment.getMethod());
        pgPayment.setAmountRefunded(appAmtUtils.amountMinorToMajor(rzpPayment.getAmountRefunded()));
        pgPayment.setRefundStatus(pgPaymentRefundStatusFromRazorpayPaymentRefundStatus(rzpPayment.getRefundStatus()));
        pgPayment.setCaptured(rzpPayment.isCaptured());
        pgPayment.setFee(appAmtUtils.amountMinorToMajorNullable(rzpPayment.getFee()));
        // Convert Unix timestamp to LocalDateTime (IST timezone)
        if (rzpPayment.getCreatedAt() != null) {
            pgPayment.setPaidAt(LocalDateTime.ofEpochSecond(rzpPayment.getCreatedAt(), 0, ZoneOffset.of("+05:30")));
        }
        return pgPayment;
    }
    //#endregion


    //#region Razorpay Refund DTO Conversions

    /**
     * Converts Razorpay SDK Entity to RazorpayRefund DTO.
     * Code Review: COMPLETED
     */
    public RazorpayRefund razorpayRefundFromEntity(@NotNull Entity rzpEntity) {
        RazorpayRefund rzpRefund = new RazorpayRefund();
        rzpRefund.setId(rzpEntityHelper.getStringNonBlank(rzpEntity, "id"));
        rzpRefund.setPaymentId(rzpEntityHelper.getStringNonBlank(rzpEntity, "payment_id"));
        rzpRefund.setAmount(rzpEntityHelper.getInteger(rzpEntity, "amount"));
        rzpRefund.setStatus(RazorpayRefundStatus.requireFromValue(rzpEntityHelper.getString(rzpEntity, "status")));
        return rzpRefund;
    }

    /**
     * Maps RazorpayRefundStatus to PgRefundStatus.
     * Code Review: COMPLETED
     */
    public PgRefundStatus pgRefundStatusFromRazorpayRefundStatus(@NotNull RazorpayRefundStatus rzpStatus) {
        return switch (rzpStatus) {
            case PENDING -> PgRefundStatus.PENDING;
            case PROCESSED -> PgRefundStatus.PROCESSED;
            case FAILED -> PgRefundStatus.FAILED;
        };
    }


    /**
     * Converts RazorpayRefund DTO to PgRefund model.
     * Code Review: COMPLETED
     */
    public PgRefund pgRefundFromRazorpayRefund(@NotNull RazorpayRefund rzpRefund) {
        PgRefund pgRefund = new PgRefund();
        pgRefund.setPgRefundId(rzpRefund.getId());
        pgRefund.setPgPaymentId(rzpRefund.getPaymentId());
        pgRefund.setAmount(appAmtUtils.amountMinorToMajor(rzpRefund.getAmount()));
        pgRefund.setStatus(pgRefundStatusFromRazorpayRefundStatus(rzpRefund.getStatus()));
        return pgRefund;
    }

    /**
     * Maps a list of Razorpay SDK Refund Entity objects to domain PgRefund models.
     * Code Review: COMPLETED
     */
    public List<PgRefund> pgRefundListFromRazorpayEntityList(List<? extends Entity> refunds) {
        List<PgRefund> pgRefunds = new ArrayList<>();
        if (refunds == null || refunds.isEmpty()) {
            return pgRefunds;
        }
        for (Entity refund : refunds) {
            pgRefunds.add(pgRefundFromRazorpayRefund(razorpayRefundFromEntity(refund)));
        }
        return pgRefunds;
    }
    //#endregion
}