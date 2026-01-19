package sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.razorpay;

import com.razorpay.Entity;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AppAmtUtils;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.*;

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
     * Converts RazorpayOrder DTO to PGOrder model.
     * Code Review: COMPLETED
     */
    public PGOrder pgOrderFromRazorpayOrder(@NotNull RazorpayOrder rzpOrder) {
        PGOrder pgOrder = new PGOrder();
        pgOrder.setPgOrderId(rzpOrder.getId());
        pgOrder.setReceiptId(rzpOrder.getReceipt());
        pgOrder.setStatus(pgOrderStatusFromRazorpayOrderStatus(rzpOrder.getStatus()));
        pgOrder.setAmount(appAmtUtils.amountMinorToMajor(rzpOrder.getAmount()));
        pgOrder.setAmountPaid(appAmtUtils.amountMinorToMajor(rzpOrder.getAmountPaid()));
        return pgOrder;
    }

    /**
     * Maps RazorpayOrderStatus to PGOrderStatus.
     * Code Review: COMPLETED
     */
    public PGOrderStatus pgOrderStatusFromRazorpayOrderStatus(@NotNull RazorpayOrderStatus rzpStatus) {
        return switch (rzpStatus) {
            case CREATED, ATTEMPTED -> PGOrderStatus.PENDING;
            case PAID -> PGOrderStatus.PAID;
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
        rzpPayment.setStatus(RazorpayPaymentStatus.requireFromValue(rzpEntityHelper.getString(rzpEntity, "status")));
        rzpPayment.setMethod(rzpEntityHelper.getStringNullable(rzpEntity, "method"));
        rzpPayment.setAmountRefunded(rzpEntityHelper.getInteger(rzpEntity, "amount_refunded"));
        rzpPayment.setRefundStatus(RazorpayPaymentRefundStatus.fromValue(rzpEntityHelper.getStringNullable(rzpEntity, "refund_status")));
        rzpPayment.setFee(rzpEntityHelper.getIntegerNullable(rzpEntity, "fee"));
        return rzpPayment;
    }

    /**
     * Maps RazorpayPaymentRefundStatus to PGPaymentRefundStatus.
     * Code Review: COMPLETED
     */
    public PGPaymentRefundStatus pgPaymentRefundStatusFromRazorpayPaymentRefundStatus(RazorpayPaymentRefundStatus rzpRefundStatus) {
        if (rzpRefundStatus == null) {
            return PGPaymentRefundStatus.NONE;
        }
        return switch (rzpRefundStatus) {
            case PARTIAL -> PGPaymentRefundStatus.PARTIAL;
            case FULL -> PGPaymentRefundStatus.FULL;
        };
    }

    /**
     * Maps RazorpayPaymentStatus to PGPaymentStatus.
     * Code Review: COMPLETED
     */
    public PGPaymentStatus pgPaymentStatusFromRazorpayPaymentStatus(@NotNull RazorpayPaymentStatus rzpStatus) {
        return switch (rzpStatus) {
            case CREATED -> PGPaymentStatus.PENDING;
            case AUTHORIZED -> PGPaymentStatus.AUTHORIZED;
            case CAPTURED -> PGPaymentStatus.CAPTURED;
            case REFUNDED -> PGPaymentStatus.REFUNDED;
            case FAILED -> PGPaymentStatus.FAILED;
        };
    }

    /**
     * Converts RazorpayPayment DTO to PGPayment model.
     * Code Review: COMPLETED
     */
    public PGPayment pgPaymentFromRazorpayPayment(@NotNull RazorpayPayment rzpPayment) {
        PGPayment pgPayment = new PGPayment();
        pgPayment.setPgPaymentId(rzpPayment.getId());
        pgPayment.setPgOrderId(rzpPayment.getOrderId());
        pgPayment.setAmount(appAmtUtils.amountMinorToMajor(rzpPayment.getAmount()));
        pgPayment.setStatus(pgPaymentStatusFromRazorpayPaymentStatus(rzpPayment.getStatus()));
        pgPayment.setMethod(rzpPayment.getMethod());
        pgPayment.setAmountRefunded(appAmtUtils.amountMinorToMajor(rzpPayment.getAmountRefunded()));
        pgPayment.setRefundStatus(pgPaymentRefundStatusFromRazorpayPaymentRefundStatus(rzpPayment.getRefundStatus()));
        pgPayment.setFee(appAmtUtils.amountMinorToMajorNullable(rzpPayment.getFee()));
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
     * Maps RazorpayRefundStatus to PGRefundStatus.
     * Code Review: COMPLETED
     */
    public PGRefundStatus pgRefundStatusFromRazorpayRefundStatus(@NotNull RazorpayRefundStatus rzpStatus) {
        return switch (rzpStatus) {
            case PENDING -> PGRefundStatus.PENDING;
            case PROCESSED -> PGRefundStatus.PROCESSED;
            case FAILED -> PGRefundStatus.FAILED;
        };
    }


    /**
     * Converts RazorpayRefund DTO to PGRefund model.
     * Code Review: COMPLETED
     */
    public PGRefund pgRefundFromRazorpayRefund(@NotNull RazorpayRefund rzpRefund) {
        PGRefund pgRefund = new PGRefund();
        pgRefund.setPgRefundId(rzpRefund.getId());
        pgRefund.setPgPaymentId(rzpRefund.getPaymentId());
        pgRefund.setAmount(appAmtUtils.amountMinorToMajor(rzpRefund.getAmount()));
        pgRefund.setStatus(pgRefundStatusFromRazorpayRefundStatus(rzpRefund.getStatus()));
        return pgRefund;
    }

    /**
     * Maps a list of Razorpay SDK Refund Entity objects to domain PGRefund models.
     * Code Review: COMPLETED
     */
    public List<PGRefund> pgRefundListFromRazorpayEntityList(List<? extends Entity> refunds) {
        List<PGRefund> pgRefunds = new ArrayList<>();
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