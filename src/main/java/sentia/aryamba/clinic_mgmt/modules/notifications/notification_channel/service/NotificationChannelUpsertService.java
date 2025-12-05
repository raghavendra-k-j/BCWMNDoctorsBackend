package sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.service;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.ResEither;
import sentia.aryamba.clinic_mgmt.core.utils.StringTrimmer;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MPatientMgmt;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.context.NotificationChannelUpsertContext;
import sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.entity.NotificationChannel;
import sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.models.NotificationChannelDetails;
import sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.models.NotificationChannelUpsertReq;
import sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.repository.NotificationChannelRepository;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.PatientDetails;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;

@Service
@RequiredArgsConstructor
@Validated
public class NotificationChannelUpsertService {

    private final StaffAccessService staffAccessService;
    private final AuditHelperService auditHelperService;
    private final AppMessageSource ms;
    private final NotificationChannelHelperService patientHelperService;
    private final NotificationChannelDetailHelper patientDetailHelper;
    private final NotificationChannelRepository patientRepo;

    //#region Upsert Patient
    @SneakyThrows
    public NotificationChannelDetails upsertPatient(@NotNull CurrentStaff actor, @Valid NotificationChannelUpsertReq req) {
        // Trim All String Fields
        StringTrimmer.trimAllStringsToNull(req);

        // Prepare Context
        NotificationChannelUpsertContext ctx = new NotificationChannelUpsertContext();
        ctx.setActor(actor);
        ctx.setUpdate(req.getId() != null );

        // Permission Check
        if (ctx.isUpdate()) {
            staffAccessService.checkPermission(actor, Permissions.PATIENT_EDIT);
        } else {
            staffAccessService.checkPermission(actor, Permissions.PATIENT_CREATE);
        }

        // Fetch Active Patient for Update
        if (ctx.isUpdate()) {
            NotificationChannel existingPatient = patientHelperService.findActiveByIdInScopeOrThrow(actor, req.getId());
            ctx.setExistingNotificationChannel(existingPatient);
        }

        // Do Update
        ResEither<HttpError, NotificationChannel> upsertEither = doUpdatePatient(actor, req, ctx);
        if (upsertEither.isError()) {
            String title = ctx.isUpdate() ? ms.get(MPatientMgmt.update_patient_failed_title) : ms.get(MPatientMgmt.create_patient_failed_title);
            throw HttpException.fromError(title, upsertEither.getError());
        }

        // Build and Return patient Detail
        NotificationChannel savedEntity = upsertEither.getValue();
        return patientDetailHelper.buildPatientDetailsFromEntity(savedEntity);
    }

    @Transactional
    private ResEither<HttpError, NotificationChannel> doUpdatePatient(CurrentStaff actor, NotificationChannelUpsertReq req, NotificationChannelUpsertContext ctx) {
        // Perform Db Uniqueness Validation
        var validationError = performUniquenessValidation(req, ctx);
        if (validationError != null) {
            return ResEither.error(validationError);
        }

        // Build the Patient Entity
        NotificationChannel oldNotificationChannel = ctx.isUpdate() ? ctx.getExistingNotificationChannel().clone() : null;

        NotificationChannel notificationChannel = buildNotificationChannel(req, ctx);

        // Persist Patient Entity
        notificationChannel = patientRepo.save(notificationChannel);

        // Audit Changes
        if (ctx.isUpdate()) {
            auditHelperService.auditUpdates(notificationChannel, oldNotificationChannel, actor);
        }

        return ResEither.value(notificationChannel);
    }

    // Build Patient Entity from Request and Context
    private NotificationChannel buildNotificationChannel(NotificationChannelUpsertReq req, NotificationChannelUpsertContext ctx) {
        NotificationChannel entity = ctx.isUpdate() ? ctx.getExistingNotificationChannel() : new NotificationChannel();

        CurrentStaff actor = ctx.getActor();
        if (!ctx.isUpdate()) {
            entity.setId(req.getId());
            entity.setBranchId(actor.getBranchId());
            // TODO: Branch Id logic is not clear, so not setting it now
            entity.setCreatedBy(actor.getId());
        }
        entity.setUpdatedBy(actor.getId());

        // Basic Fields
        entity.setNotifCode(req.getNotifCode());
        entity.setNotifName(req.getNotifName());
        entity.setNotifDescription(req.getNotifDescription());
        entity.setNotifSmsEnabled(req.getNotifSmsEnabled());
        // Contact Details
        entity.setNotifEmailEnabled(req.getNotifEmailEnabled());
        entity.setNotifInappEnabled(req.getNotifInappEnabled());
        entity.setNotifWhatsappEnabled(req.getNotifWhatsappEnabled());


        return entity;
    }

    private HttpError performUniquenessValidation(NotificationChannelUpsertReq req, NotificationChannelUpsertContext ctx) {
        // Check Hospital No Uniqueness
        boolean existsByHospitalNo = true;
        Long branchId;

        if (StringUtils.isBlank(req.getNotifCode())) {
            return HttpError.conflict(ms.get(MPatientMgmt.upsert_patient_email_conflict_details));

        }

        if (ctx.isUpdate()) {
            branchId = ctx.getExistingNotificationChannel().getBranchId();
            existsByHospitalNo = patientRepo.existsByBranchIdAndNotifCode(
                    branchId,
                    req.getNotifCode()
            );
        } else {
            branchId = ctx.getActor().getBranchId();
            existsByHospitalNo = patientRepo.existsByBranchIdAndNotifCode( branchId,
                    req.getNotifCode());
        }
        if (existsByHospitalNo) {
            return HttpError.conflict(ms.get(MPatientMgmt.upsert_patient_hospital_no_conflict_details));
        }

        if (StringUtils.isBlank(req.getNotifName())) {
            return HttpError.conflict(ms.get(MPatientMgmt.upsert_patient_email_conflict_details));

        }

        return null;
    }


}
