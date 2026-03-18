package sentia.aryamba.clinic_mgmt.modules.patientreports.services;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.config.StorageProperties;
import sentia.aryamba.clinic_mgmt.core.utils.URLPathConverter;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedRes;
import sentia.aryamba.clinic_mgmt.modules.patientreports.models.MedicalRecordListItem;
import sentia.aryamba.clinic_mgmt.modules.patientreports.models.QueryMedicalRecordsListReq;
import sentia.aryamba.clinic_mgmt.modules.patientreports.projs.MedicalRecordListItemProj;
import sentia.aryamba.clinic_mgmt.modules.patientreports.repos.QueryMedicalRecordsListRepo;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;

import java.util.List;

@Service
@RequiredArgsConstructor
@Validated
public class QueryMedicalRecordsListService {

    private final QueryMedicalRecordsListRepo queryMedicalRecordsListRepo;
    private final StaffAccessService staffAccessService;
    private final StorageProperties storageProperties;

    public PagedRes<MedicalRecordListItem> queryMedicalRecordsList(
            @NotNull CurrentActor actor,
            @NotNull @Valid QueryMedicalRecordsListReq req
    ) {
        checkPermissions(actor, req);
        req.normalizePageParams();

        var dbRes = queryMedicalRecordsListRepo.queryMedicalRecordsList(
                actor.getFacilityId(),
                req
        );

        List<MedicalRecordListItem> items = dbRes.getContent().stream()
                .map(this::mapToMedicalRecordListItem)
                .toList();

        return new PagedRes<>(
                items,
                dbRes.getTotalElements(),
                req.getPageNumber(),
                req.getPageSize()
        );
    }

    private void checkPermissions(CurrentActor actor, QueryMedicalRecordsListReq req) {
        if (actor.getType().isStaff()) {
            staffAccessService.checkPermission(actor.asStaff(), Permissions.PATIENT_MEDICAL_RECORDS_VIEW);
        } else if (actor.getType().isPatient()) {
            String actorPatientId = actor.getActorId();
            if (req.getPatientId() == null) {
                req.setPatientId(actorPatientId);
            } else if (!req.getPatientId().equals(actorPatientId)) {
                throw new IllegalArgumentException("Patients can only view their own medical records");
            }
        }
    }

    private MedicalRecordListItem mapToMedicalRecordListItem(MedicalRecordListItemProj proj) {
        MedicalRecordListItem dto = new MedicalRecordListItem();
        dto.setMedicalRecordId(proj.getPatientUploadedReportId());
        dto.setApptId(proj.getAppointmentId());
        dto.setReportDoneAt(proj.getReportDoneAt());
        dto.setReportDoneLocation(proj.getReportDoneLocation());
        dto.setReportDoneFacilityName(proj.getReportDoneFacilityName());
        dto.setReportType(proj.getReportType());
        dto.setReportOriginalName(proj.getReportOriginalName());
        dto.setCreatedAt(proj.getCreatedAt());

        // Convert full path to relative URL with /files/ prefix for direct access
        if (proj.getReportUrl() != null && storageProperties.getUploadPath() != null) {
            String relativePath = URLPathConverter.getRelativeURL(storageProperties.getUploadPath(), proj.getReportUrl());
            dto.setRelativeUrl("/files/" + relativePath);
        }

        return dto;
    }
}