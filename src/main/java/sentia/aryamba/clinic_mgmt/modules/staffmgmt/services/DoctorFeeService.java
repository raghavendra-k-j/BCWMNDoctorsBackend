package sentia.aryamba.clinic_mgmt.modules.staffmgmt.services;

import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;
import java.util.Optional;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import lombok.RequiredArgsConstructor;
import sentia.aryamba.clinic_mgmt.config.StaffConfig;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MError;
import sentia.aryamba.clinic_mgmt.i18n.MStaffMgmt;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.DoctorFeeConst;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.DoctorEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.DoctorFeeEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.CreateDoctorFeeReq;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.DoctorFeeDetails;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.DoctorFeeListItem;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.DoctorFeeRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.DoctorRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.QueryDoctorFeesRepo;

@Service
@RequiredArgsConstructor
public class DoctorFeeService {

    private final DoctorFeeRepo doctorFeeRepo;
    private final DoctorRepo doctorRepo;
    private final StaffActorService staffActorService;
    private final StaffAccessService staffAccessService;
    private final AppMessageSource ms;
    private final AuditHelperService auditHelperService;
    private final QueryDoctorFeesRepo queryDoctorFeesRepo;
    private final StaffConfig staffConfig;

    @Transactional
    public DoctorFeeDetails createDoctorFee(CurrentStaff actor, Long doctorIdFromPath, CreateDoctorFeeReq req) {
        staffAccessService.ensureAuthorized(actor);
        Assert.notNull(req, "CreateDoctorFeeReq cannot be null");

        Long doctorId = doctorIdFromPath != null ? doctorIdFromPath : req.getDoctorId();
        if (doctorId == null) {
            throw HttpException.badRequest(ms.get(MError.field_required, "doctorId"));
        }

        if (StringUtils.isBlank(req.getFeeType())) {
            throw HttpException.badRequest(ms.get(MError.field_required, "feeType"));
        }
        if (req.getFeeType().length() > DoctorFeeConst.FEE_TYPE_MAX_LEN) {
            throw HttpException.badRequest(ms.get(MError.field_length_exceeded, "feeType", DoctorFeeConst.FEE_TYPE_MAX_LEN));
        }
        if (req.getAmount() == null) {
            throw HttpException.badRequest(ms.get(MError.field_required, "amount"));
        }
        if (req.getAmount().compareTo(staffConfig.getMinFeeAmount()) < 0 || req.getAmount().compareTo(staffConfig.getMaxFeeAmount()) > 0) {
            throw HttpException.badRequest(ms.get(MError.field_invalid, "amount must be between " + staffConfig.getMinFeeAmount() + " and " + staffConfig.getMaxFeeAmount()));
        }

        boolean isCustom = req.getIsCustom() != null && req.getIsCustom();
        if (isCustom) {
            if (req.getMinAmount() == null || req.getMaxAmount() == null) throw HttpException.badRequest(ms.get(MStaffMgmt.doctor_fee_min_max_required_for_custom_details));
            if (req.getMinAmount().compareTo(req.getMaxAmount()) > 0) throw HttpException.badRequest(ms.get(MStaffMgmt.doctor_fee_min_greater_than_max_details));
            if (req.getAmount().compareTo(req.getMinAmount()) < 0 || req.getAmount().compareTo(req.getMaxAmount()) > 0) {
                throw HttpException.badRequest(ms.get(MStaffMgmt.doctor_fee_amount_out_of_range_custom_details));
            }
        } else {
            if (req.getMinAmount() != null || req.getMaxAmount() != null) {
                throw HttpException.badRequest(ms.get(MStaffMgmt.doctor_fee_min_max_not_allowed_details));
            }
        }

        Optional<DoctorEntity> optDoc = doctorRepo.findById(doctorId);
        if (optDoc.isEmpty()) {
            throw HttpException.notFound(ms.get(MStaffMgmt.staff_not_found_title), ms.get(MStaffMgmt.doctor_not_found_details));
        }

        DoctorFeeEntity entity = new DoctorFeeEntity();
        entity.setDoctorId(doctorId);
        entity.setFeeType(StringUtils.trimToNull(req.getFeeType()));
        entity.setAmount(req.getAmount());
        entity.setDisplayOrder(req.getDisplayOrder() != null ? req.getDisplayOrder() : 0);
        entity.setIsDefault(req.getIsDefault() != null ? req.getIsDefault() : Boolean.FALSE);
        entity.setIsCustom(isCustom);
        entity.setMinAmount(req.getMinAmount());
        entity.setMaxAmount(req.getMaxAmount());
        entity.setIsActive(Boolean.TRUE);
        entity.setCreatedBy(actor.getId());
        entity.setCreatedAt(LocalDateTime.now());
        entity.setUpdatedBy(actor.getId());;
        entity.setUpdatedAt(LocalDateTime.now());

        if (Boolean.TRUE.equals(entity.getIsDefault())) {
            var existingDefault = doctorFeeRepo.findByDoctorIdAndIsDefaultTrueAndIsActiveTrue(doctorId);
            if (existingDefault.isPresent()) {
                throw HttpException.badRequest(ms.get(MStaffMgmt.doctor_fee_default_exists_details, doctorId));
            }
        }
        if (Boolean.TRUE.equals(entity.getIsCustom())) {
            var existingCustom = doctorFeeRepo.findByDoctorIdAndIsCustomTrueAndIsActiveTrue(doctorId);
            if (existingCustom.isPresent()) {
                throw HttpException.badRequest(ms.get(MStaffMgmt.doctor_fee_custom_exists_details, doctorId));
            }
        }

        DoctorFeeEntity saved = doctorFeeRepo.save(entity);

        return buildDoctorFeeDetails(saved);
    }

    @Transactional
    public DoctorFeeDetails deactivateDoctorFee(CurrentStaff actor, Long feeId, String reason) {
        staffAccessService.ensureAuthorized(actor);
        if (feeId == null) throw HttpException.badRequest(ms.get(MError.field_required, "feeId"));
        if (StringUtils.isBlank(reason)) throw HttpException.badRequest(ms.get(MError.field_required, "reason"));

        DoctorFeeEntity fee = doctorFeeRepo.findById(feeId).orElseThrow(() -> HttpException.notFound(
                ms.get(MError.resource_not_found_title), ms.get(MError.resource_not_found_details, "doctor_fee", feeId)
        ));

        if (Boolean.FALSE.equals(fee.getIsActive())) {
            return buildDoctorFeeDetails(fee);
        }

        
        DoctorFeeEntity oldEntity = fee.clone();

        LocalDateTime now = LocalDateTime.now();
        fee.setIsActive(false);
        fee.setInactivatedAt(now);
        fee.setInactivatedReason(StringUtils.trimToNull(reason));
        fee.setUpdatedBy(actor.getId());;
        fee.setUpdatedAt(now);

        DoctorFeeEntity saved = doctorFeeRepo.save(fee);

        
        auditHelperService.auditUpdates(saved, oldEntity, actor);

        return buildDoctorFeeDetails(saved);
    }

    public List<DoctorFeeListItem> listActiveFees(CurrentStaff actor, Long doctorId) {
        staffAccessService.ensureAuthorized(actor);
        if (doctorId == null) throw HttpException.badRequest(ms.get(MError.field_required, "doctorId"));

        
        var doc = doctorRepo.findById(doctorId).orElse(null);
        if (doc == null) throw HttpException.notFound(ms.get(MStaffMgmt.staff_not_found_title), ms.get(MStaffMgmt.doctor_not_found_details));

        return queryDoctorFeesRepo.findActiveFeesByDoctorId(doctorId);
    }

    @Transactional
    public List<DoctorFeeDetails> createDefaultFeesForAllDoctors(CurrentStaff actor) {
        staffAccessService.ensureAuthorized(actor);

        List<DoctorFeeDetails> created = new ArrayList<>();

        
        var doctors = doctorRepo.findAll();
        for (var doc : doctors) {
            var doctorId = doc.getStaffId();
            
            var existingDefault = doctorFeeRepo.findByDoctorIdAndIsDefaultTrueAndIsActiveTrue(doctorId);
            if (existingDefault.isEmpty()) {
                DoctorFeeEntity entity = new DoctorFeeEntity();
                entity.setDoctorId(doctorId);
                entity.setFeeType("Default Consultation");
                entity.setAmount(staffConfig.getMinFeeAmount());
                entity.setDisplayOrder(0);
                entity.setIsDefault(Boolean.TRUE);
                entity.setIsCustom(Boolean.FALSE);
                entity.setIsActive(Boolean.TRUE);
                entity.setCreatedBy(actor.getId());
                entity.setCreatedAt(LocalDateTime.now());
                entity.setUpdatedBy(actor.getId());;
                entity.setUpdatedAt(LocalDateTime.now());

                DoctorFeeEntity saved = doctorFeeRepo.save(entity);
                created.add(buildDoctorFeeDetails(saved));
            }
            
            var existingCustom = doctorFeeRepo.findByDoctorIdAndIsCustomTrueAndIsActiveTrue(doctorId);
            if (existingCustom.isEmpty()) {
                DoctorFeeEntity customEntity = new DoctorFeeEntity();
                customEntity.setDoctorId(doctorId);
                customEntity.setFeeType("Custom Consultation");
                
                customEntity.setAmount(staffConfig.getMinFeeAmount());
                customEntity.setMinAmount(staffConfig.getMinFeeAmount());
                customEntity.setMaxAmount(staffConfig.getMaxFeeAmount());
                customEntity.setDisplayOrder(1);
                customEntity.setIsDefault(Boolean.FALSE);
                customEntity.setIsCustom(Boolean.TRUE);
                customEntity.setIsActive(Boolean.TRUE);
                customEntity.setCreatedBy(actor.getId());
                customEntity.setCreatedAt(LocalDateTime.now());
                customEntity.setUpdatedBy(actor.getId());;
                customEntity.setUpdatedAt(LocalDateTime.now());

                DoctorFeeEntity savedCustom = doctorFeeRepo.save(customEntity);
                created.add(buildDoctorFeeDetails(savedCustom));
            }
        }

        return created;
    }

    private DoctorFeeDetails buildDoctorFeeDetails(DoctorFeeEntity entity) {
        if (entity == null) return null;
        DoctorFeeDetails details = new DoctorFeeDetails();
        details.setFeeId(entity.getFeeId());
        details.setDoctorId(entity.getDoctorId());
        details.setFeeType(entity.getFeeType());
        details.setAmount(entity.getAmount());
        details.setIsCustom(entity.getIsCustom());
        details.setMinAmount(entity.getMinAmount());
        details.setMaxAmount(entity.getMaxAmount());
        details.setDisplayOrder(entity.getDisplayOrder());
        details.setIsDefault(entity.getIsDefault());
        details.setIsActive(entity.getIsActive());
        details.setInactivatedAt(entity.getInactivatedAt());
        details.setInactivatedReason(entity.getInactivatedReason());
        details.setCreatedAt(entity.getCreatedAt());
        details.setCreator(staffActorService.findByIdOrNull(entity.getCreatedBy()));
        details.setUpdatedAt(entity.getUpdatedAt());
        details.setUpdater(staffActorService.findByIdOrNull(entity.getUpdatedBy()));
        return details;
    }

}
