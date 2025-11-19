package sentia.aryamba.clinic_mgmt.modules.patient.service;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedDbRes;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedRes;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.patient.entity.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patient.models.PatientDetails;
import sentia.aryamba.clinic_mgmt.modules.patient.models.PatientListItem;
import sentia.aryamba.clinic_mgmt.modules.patient.models.QueryPatientsReq;
import sentia.aryamba.clinic_mgmt.modules.patient.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.patient.specs.QueryPatientsSpecs;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;

/**
 * Responsible for
 * - Querying Patients with pagination and filters.
 * - Fetching detailed information about a specific patient by patientId.
 */
@Service
@RequiredArgsConstructor
public class QueryPatientsService {

    private final StaffAccessService staffAccessService;
    private final PatientHelperService patientHelperService;
    private final PatientDetailHelper patientDetailHelper;
    private final PatientRepo patientRepo;

    //#region Query Patients
    public PagedRes<PatientListItem> queryPatients(CurrentStaff staff, QueryPatientsReq req) {
        staffAccessService.ensureAuthorized(staff);
        if (req == null) {
            req = new QueryPatientsReq();
        }

        req.normalizePageParams();

        QueryPatientsSpecs specs = new QueryPatientsSpecs(
                req.getSort(),
                req.getPageNumber(),
                req.getPageSize(),
                StringUtils.trimToNull(req.getSearchQuery()),
                req.getIsActive(),
                staff.getFacilityId(),
                staff.getBranchId()
        );

        PagedDbRes<PatientListItem> dbRes = patientRepo.queryPatients(specs);

        return new PagedRes<>(
                dbRes.getContent(),
                dbRes.getTotalElements(),
                req.getPageNumber(),
                req.getPageSize()
        );
    }
    //#endregion

    //#region Get Patient Details

    /**
     * Get the patient details by patient ID.
     */
    @Transactional(readOnly = true)
    public PatientDetails getPatientDetailsById(@NotNull CurrentStaff actor, @NotNull Long patientId) {
        // Permission Check
        staffAccessService.checkPermission(actor, Permissions.PATIENT_VIEW);

        // Fetch Patient Entity
        PatientEntity patientEntity = patientHelperService.findByIdInScopeOrThrow(actor, patientId);

        // Build and Return Patient Details
        return patientDetailHelper.buildPatientDetailsFromEntity(patientEntity);
    }
    //#endregion


}