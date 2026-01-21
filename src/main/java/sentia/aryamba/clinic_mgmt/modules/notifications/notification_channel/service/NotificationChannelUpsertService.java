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
import sentia.aryamba.clinic_mgmt.i18n.MNotificationChannel;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.context.NotificationChannelUpsertContext;
import sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.entity.NotificationChannel;
import sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.models.NotificationChannelDetails;
import sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.models.NotificationChannelUpsertReq;
import sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.repository.NotificationChannelRepository;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Validated
public class NotificationChannelUpsertService {

    private final StaffAccessService staffAccessService;
    private final AuditHelperService auditHelperService;
    private final AppMessageSource ms;
    private final NotificationChannelHelperService notificationChannelHelperService;
    private final NotificationChannelDetailHelper notificationChannelDetailHelper;
    private final NotificationChannelRepository notificationChannelRepository;

    //#region Upsert notification channel
    @SneakyThrows
    public NotificationChannelDetails upsertNotificationChannel(@NotNull CurrentStaff actor, @Valid NotificationChannelUpsertReq req) {
        // Trim All String Fields
        StringTrimmer.trimAllStringsToNull(req);

        // Prepare Context
        NotificationChannelUpsertContext ctx = new NotificationChannelUpsertContext();
        ctx.setActor(actor);
        ctx.setUpdate(req.getId() != null && (req.getId()!=null && req.getId() != 0));

        // Permission Check
        if (ctx.isUpdate()) {
            staffAccessService.checkPermission(actor, Permissions.NOTIFICATION_CHANNEL_EDIT);
        } else {
            staffAccessService.checkPermission(actor, Permissions.NOTIFICATION_CHANNEL_CREATE);//TODO
        }

        // Fetch Active Notification for Update
        if (ctx.isUpdate()) {
            NotificationChannel existingNotificationChannel = notificationChannelHelperService.findActiveByIdInScopeOrThrow(actor, req.getNotifCode());
            ctx.setExistingNotificationChannel(existingNotificationChannel);
        }

        // Do Update
        ResEither<HttpError, NotificationChannel> upsertEither = doUpdateNotificationChannel(actor, req, ctx);
        if (upsertEither.isError()) {
            String title = ctx.isUpdate() ? ms.get(MNotificationChannel.update_NotificationChannel_failed_title) : ms.get(MNotificationChannel.create_NotificationChannel_failed_title);
            throw HttpException.fromError(title, upsertEither.getError());
        }

        // Build and Return notification channel Detail
        NotificationChannel savedEntity = upsertEither.getValue();
        return notificationChannelDetailHelper.buildNotificationChannelDetailsFromEntity(savedEntity);
    }

    @Transactional
    private ResEither<HttpError, NotificationChannel> doUpdateNotificationChannel(CurrentStaff actor, NotificationChannelUpsertReq req, NotificationChannelUpsertContext ctx) {
        // Perform Db Uniqueness Validation
        var validationError = performUniquenessValidation(req, ctx);
        if (validationError != null) {
            return ResEither.error(validationError);
        }

        // Build the notification channel Entity
        NotificationChannel oldNotificationChannel = ctx.isUpdate() ? ctx.getExistingNotificationChannel().clone() : null;

        NotificationChannel notificationChannel = buildNotificationChannel(req, ctx);

        // Persist notification channel Entity
        notificationChannel = notificationChannelRepository.save(notificationChannel);

        // Audit Changes
        if (ctx.isUpdate()) {
            auditHelperService.auditUpdates(notificationChannel, oldNotificationChannel, actor);
        }

        return ResEither.value(notificationChannel);
    }

    // Build notification channel Entity from Request and Context
    private NotificationChannel buildNotificationChannel(NotificationChannelUpsertReq req, NotificationChannelUpsertContext ctx) {
        NotificationChannel entity = ctx.isUpdate() ? ctx.getExistingNotificationChannel() : new NotificationChannel();

        CurrentStaff actor = ctx.getActor();
        if (!ctx.isUpdate()) {
//            entity.setNotificationChannelId(req.getId());
            entity.setBranchId(actor.getBranchId());
            // TODO: Branch Id logic is not clear, so not setting it now
            entity.setCreatedBy(actor.getId());
            entity.setNotifCode(generateCode(req.getNotifName()));
        }
        entity.setUpdatedBy(actor.getId());;

        // Basic Fields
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
        boolean existsByHospitalNo = false;
        Long branchId;

        if (StringUtils.isBlank(req.getNotifName())) {
            return HttpError.conflict(ms.get(MNotificationChannel.NotificationChannel_name_required));

        }

        if (!ctx.isUpdate()) {
//            branchId = ctx.getExistingNotificationChannel().getBranchId();
            branchId = ctx.getActor().getBranchId();
            existsByHospitalNo = notificationChannelRepository.existsByBranchIdAndNotifName(
                    branchId,
                    req.getNotifCode()
            );
        }else


        /*else {
            branchId = ctx.getActor().getBranchId();
            existsByHospitalNo = patientRepo.existsByBranchIdAndNotifCode( branchId,
                    req.getNotifCode());
        }*/
        if (existsByHospitalNo) {
            return HttpError.conflict(ms.get(MNotificationChannel.upsert_NotificationChannel_hospital_no_conflict_details));
        }

        return null;
    }


    /**
     * Deactivate the notification channel by code
     */
    @Transactional
    public NotificationChannelDetails deactivateNotificationChannel(@NotNull CurrentStaff actor, @NotNull String notiCode) {
        // Permission Check
        staffAccessService.checkPermission(actor, Permissions.FACILITY_SETTINGS_EDIT);

        // Sanitize reason
//        reason = StringUtils.trimToNull(reason);

        performValidationforDeactivation(notiCode);

        // Fetch notification channel
        var notificationChannelEntity = notificationChannelHelperService.findByIdInScopeOrThrow(actor, notiCode);

        // If already inactive, silently return notification channel details
        if (Boolean.FALSE.equals(notificationChannelEntity.getIsActive())) {
            return notificationChannelDetailHelper.buildNotificationChannelDetailsFromId(notificationChannelEntity.getNotifCode());
        }

        // Clone old entity for audit
        NotificationChannel oldEntity = notificationChannelEntity.clone();

        // Deactivate
        LocalDateTime now = LocalDateTime.now();
        notificationChannelEntity.setIsActive(false);
        notificationChannelEntity.setInactivatedAt(now);
//        notificationChannelEntity.setInActivatedReason(reason);
        notificationChannelEntity.setUpdatedBy(actor.getId());;

        // Persist notification channel
        notificationChannelEntity = notificationChannelRepository.save(notificationChannelEntity);

        // TODO: Cascade deactivation to related entities if needed

        // Audit Changes
        auditHelperService.auditUpdates(notificationChannelEntity, oldEntity, actor);

        // Build and Return notification channel Details
        return notificationChannelDetailHelper.buildNotificationChannelDetailsFromId(notificationChannelEntity.getNotifCode());
    }


      String generateCode(String text) {
            if (text == null || text.isBlank()) {
                return "";
            }

            StringBuilder code = new StringBuilder();

            // Split the sentence into words
            String[] words = text.trim().split("\\s+");

            for (int i = 0; i < words.length; i++) {
                String w = words[i].toUpperCase();

                // take first 3 characters or full word if shorter
                String part = w.length() <= 3 ? w : w.substring(0, 3);

                if (i > 0) code.append("_");
                code.append(part);
            }

            return code.toString();
        }

    private HttpError performValidationforDeactivation(String notifCode) {


        if (notifCode == null || StringUtils.isBlank(notifCode)) {
            return HttpError.conflict(ms.get(MNotificationChannel.NotificationChannel_code_required));
        }

        if(!notificationChannelRepository.existsByNotifCodeAndIsActiveTrue(notifCode))
            return HttpError.conflict(ms.get(MNotificationChannel.deactivate_NotificationChannel_failed_details));


        return null;
    }
}
