package sentia.aryamba.clinic_mgmt.modules.patientanc.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.ResEither;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MError;
import sentia.aryamba.clinic_mgmt.i18n.MRoleMgmt;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.patientanc.entity.ANC;
import sentia.aryamba.clinic_mgmt.modules.patientanc.models.ANCDetails;
import sentia.aryamba.clinic_mgmt.modules.patientanc.models.UpsertANCReq;
import sentia.aryamba.clinic_mgmt.modules.patientanc.repository.ANCRepository;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RolePermissionEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UpsertRoleReq;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.RoleRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.RoleHelperService;

@Service
@RequiredArgsConstructor
public class ANCUpsertServices {

    private final ANCRepository roleRepo;
    private final StaffAccessService staffAccessService;
    private final AuditHelperService auditHelperService;
    private final AppMessageSource ms;
    private final ANCHelperService roleHelperService;


    @Transactional
    public ANCDetails createANC(CurrentStaff actor, UpsertANCReq req) {
        // Basic Validation
        staffAccessService.ensureAuthorized(actor);
        if (req == null) throw HttpException.requestBodyRequired();

        // Do Create
        ResEither<HttpError, ANC> createEither = doCreateRole(actor, req);
        if (createEither.isError()) {
            throw HttpException.fromError(ms.get(MRoleMgmt.create_role_failed_title), createEither.getError());
        }

        // Build and Return Role Detail
        ANC createdRole = createEither.getValue();
        return roleHelperService.buildANCDetail(createdRole);
    }


    private ResEither<HttpError, ANC> doCreateRole(CurrentStaff staff, UpsertANCReq req) {
        // Validate Type
        if (req.getAncWomanid() == null) {
            return ResEither.error(HttpError.badRequest(ms.get(MError.field_required, "type")));
        }

      /*  // Validate Name
        String nameError = normalizeAndValidateName(req, req.getName());
        if (nameError != null) {
            return ResEither.error(HttpError.badRequest(nameError));
        }*/

       /* // Validate Description
        String descriptionError = normalizeAndValidateDescription(req, req.getDescription());
        if (descriptionError != null) {
            return ResEither.error(HttpError.badRequest(descriptionError));
        }*/

        // Uniqueness Check (facility + branch + name)
        boolean nameExists = roleRepo.existsByAncWomanidAndAncVisitid(
                req.getAncWomanid(), req.getAncVisitid());
        if (nameExists) {
            return ResEither.error(HttpError.conflict(ms.get(MRoleMgmt.upsert_role_name_already_exists_detail)));
        }

        // Setup Role Entity
        ANC roleEntity = new ANC();
        roleEntity.setId(req.getId());
        roleEntity.setAncVisitid(req.getAncVisitid());
        roleEntity.setAncWomanid(req.getAncWomanid());
        roleEntity.setAncDate(req.getAncDate());
        roleEntity.setAncType(req.getAncType());
        roleEntity.setAncSeenby(req.getAncSeenby());

        roleEntity.setAncWeight(req.getAncWeight());
        roleEntity.setAncBpsys(req.getAncBpsys());
        roleEntity.setAncBpdia(req.getAncBpdia());
        roleEntity.setAncPulse(req.getAncPulse());
        roleEntity.setAncGestdays(req.getAncGestdays());
        roleEntity.setAncGestweeks(req.getAncGestweeks());

        roleEntity.setAncSfh(req.getAncSfh());
        roleEntity.setAncPrescriptions(req.getAncPrescriptions());
        roleEntity.setAncPresentation(req.getAncPresentation());
        roleEntity.setAncFetalheart(req.getAncFetalheart());
        roleEntity.setAncComplaints(req.getAncComplaints());
        roleEntity.setAncRisks(req.getAncRisks());

        roleEntity.setAncPlanofmanagement(req.getAncPlanofmanagement());
        roleEntity.setAncDoctornotes(req.getAncDoctornotes());
        roleEntity.setAncTests(req.getAncTests());
        roleEntity.setAncScans(req.getAncScans());
        roleEntity.setAncNextvisitdate(req.getAncNextvisitdate());
        roleEntity.setAncAmounttocollect(req.getAncAmounttocollect());

//        roleEntity.setCreatorAndUpdater(staff.getId(), staff.getUsername());
        roleEntity.setCreatorAndUpdater(staff.getId());


        // Save And Return
        ANC saved = roleRepo.save(roleEntity);



        return ResEither.value(saved);
    }



}
