package sentia.aryamba.clinic_mgmt.modules.patientmedicalhistory.service;

import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.ResEither;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MError;
import sentia.aryamba.clinic_mgmt.i18n.MRoleMgmt;
import sentia.aryamba.clinic_mgmt.modules.patientmedicalhistory.constants.MedHistoryConstants;
import sentia.aryamba.clinic_mgmt.modules.patientmedicalhistory.entity.MedHistEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmedicalhistory.models.MedicalHistoryDetails;
import sentia.aryamba.clinic_mgmt.modules.patientmedicalhistory.models.UpsertMedHistReq;
import sentia.aryamba.clinic_mgmt.modules.patientmedicalhistory.repository.MedHistRepo;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;

@Service
@RequiredArgsConstructor
public class MedHistUpsertService {

    private final StaffAccessService staffAccessService;
    private final AppMessageSource ms;
    private final MedHistHelperService roleHelperService;
    private final MedHistRepo medHistRepo;


    public MedicalHistoryDetails createMedHist(CurrentStaff actor, UpsertMedHistReq req) {
        // Basic Validation
        staffAccessService.ensureAuthorized(actor);
        if (req == null) throw HttpException.requestBodyRequired();

        // Do Create
        ResEither<HttpError, MedHistEntity> createEither = doCreateRole(actor, req);
        if (createEither.isError()) {
            throw HttpException.fromError(ms.get(MRoleMgmt.create_role_failed_title), createEither.getError());
        }

        // Build and Return Role Detail
        MedHistEntity createdRole = createEither.getValue();
        return roleHelperService.buildMedHistDetail(createdRole);
    }



    private ResEither<HttpError, MedHistEntity> doCreateRole(CurrentStaff staff, UpsertMedHistReq req) {
        // Validate Type
        if (req.getMedPasthistory() == null) {
            return ResEither.error(HttpError.badRequest(ms.get(MError.field_required, "type")));
        }

      /*  // Validate Name
        String nameError = normalizeAndValidateName(req, req.getName());
        if (nameError != null) {
            return ResEither.error(HttpError.badRequest(nameError));
        }*/

        // Validate present medication
        String presentMedicationError = normalizeAndValidateDescription(req, req.getMedPresentmedication());
        if (presentMedicationError != null) {
            return ResEither.error(HttpError.badRequest(presentMedicationError));
        }

       /* // Uniqueness Check (facility + branch + name)
        boolean nameExists = ancRepo.existsByFacilityIdAndBranchIdAndName(
                staff.getFacilityId(), staff.getBranchId(), req.getName()
        );
        if (nameExists) {
            return ResEither.error(HttpError.conflict(ms.get(MRoleMgmt.upsert_role_name_already_exists_detail)));
        }*/

        // Setup Role Entity
        MedHistEntity medHistEntity = new MedHistEntity();
        medHistEntity.setFacilityId(staff.getFacilityId());
        medHistEntity.setBranchId(staff.getBranchId());
        medHistEntity.setMedWomanid(req.getMedWomanid());
        medHistEntity.setMedPasthistory(req.getMedPasthistory());
        medHistEntity.setMedPersonalhistory(req.getMedPersonalhistory());
        medHistEntity.setMedFamilyhistory(req.getMedFamilyhistory());
        medHistEntity.setMedPresentmedication(req.getMedPresentmedication());

        // Save And Return
        MedHistEntity saved = medHistRepo.save(medHistEntity);

       /* // Save Permissions
        if (req.getPermissionIds() != null && !req.getPermissionIds().isEmpty()) {
            for (String permissionId : req.getPermissionIds()) {
                RolePermissionEntity rp = new RolePermissionEntity();
                rp.setRoleId(saved.getId());
                rp.setPermissionId(permissionId);
                rolePermissionRepo.save(rp);
            }
        }*/

        return ResEither.value(saved);
    }

    private String normalizeAndValidateDescription(UpsertMedHistReq req, String description) {
        req.setMedPresentmedication(StringUtils.trimToNull(description));
        if (req.getMedPresentmedication() != null && req.getMedPresentmedication().length() > MedHistoryConstants.MAX_LEN) {
            return ms.get(MError.field_length_exceeded, "med_presentmedication", MedHistoryConstants.MAX_LEN);
        }
        return null;
    }

}
