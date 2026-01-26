package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MApptMgmt;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptDetails;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptPaymentRepo;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.PgOrderService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;


@Service
@Slf4j
@RequiredArgsConstructor
@Validated
public class ApptPaymentReconcileService {

    private final ApptHelper apptHelper;
    private final PgOrderService pgOrderService;
    private final ApptConfigHelper configHelper;
    private final ApptPaymentRepo paymentRepo;
    private final AuditHelperService auditService;
    private final AppMessageSource ms;

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ApptDetails reconcilePaymentByApptId(CurrentActor actor, @NotNull Long facilityId, @NotNull Long apptId) {
        // Lock the appointment lifecycle to prevent concurrent modifications
        apptHelper.lockApptLifecycle(apptId);

        // Fetch and assert the appointment and its payment
        ApptEntity apptEntity = apptHelper.fetchAndAssertPaidApptByFacilityIdAndApptId(
                facilityId, apptId, ms.get(MApptMgmt.appt_payment_accept_reconcile_title));
        ApptPaymentEntity apptPaymentEntity = apptHelper.fetchAndAssertApptPaymentByApptId(
                apptId, ms.get(MApptMgmt.appt_payment_accept_reconcile_title));

        return null;
    }


}
