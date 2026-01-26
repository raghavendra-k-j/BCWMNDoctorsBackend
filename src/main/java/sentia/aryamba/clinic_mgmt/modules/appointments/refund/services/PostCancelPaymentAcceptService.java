package sentia.aryamba.clinic_mgmt.modules.appointments.refund.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptRefundEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRefundRepo;

/**
 * Handles refund creation when payment was received after cancellation
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Validated
public class PostCancelPaymentAcceptService {

    private final ApptRefundRepo refundRepo;

    /**
     * Caller must have an active transaction
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public void createRefund(Long apptId) {
        ApptRefundEntity refundEntity = new ApptRefundEntity();

    }

    /**
     * Updates the payment approved status in database for showing user-friendly message
     * Caller must have an active transaction
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public void updateApprovedStatus(Long apptId) {

    }

}
