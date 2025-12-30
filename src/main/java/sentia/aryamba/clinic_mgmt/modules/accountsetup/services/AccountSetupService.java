package sentia.aryamba.clinic_mgmt.modules.accountsetup.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.AccountSetupStatus;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;

@Service
@RequiredArgsConstructor
@Validated
public class AccountSetupService {

    private final AppMessageSource ms;
    private final AccountSetupHelper accountSetupHelper;

    //#region Get Account Setup Status

    /// Retires the account setup status for the actor
    public AccountSetupStatus getAccountSetupStatus(@NotNull CurrentActor actor) {
        if (actor.getType().isStaff()) {
            return accountSetupHelper.getAccountSetupStatusForStaff(actor.getId());
        } else if (actor.getType().isPatient()) {
            return accountSetupHelper.getAccountSetupStatusForPatient(actor.getId());
        } else {
            throw new UnsupportedOperationException("Unsupported user type: " + actor.getType());
        }
    }
    //#endregion


    @Transactional
    public AccountSetupStatus refreshAccountSetupStatus(@NotNull CurrentActor actor) {
        if (actor.getType().isStaff()) {
            accountSetupHelper.recomputeAccountSetupStatusForStaff(actor.getId());
        } else if (actor.getType().isPatient()) {
            accountSetupHelper.recomputeAccountSetupStatusForPatient(actor.getId());
        } else {
            throw new UnsupportedOperationException("Unsupported user type: " + actor.getType());
        }
        return getAccountSetupStatus(actor);
    }


    //#region Get Doctor Profile Setup Status

    //#endregion
}