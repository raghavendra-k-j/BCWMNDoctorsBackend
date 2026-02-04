package sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.services;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.ResEither;
import sentia.aryamba.clinic_mgmt.core.utils.StringTrimmer;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.BranchEntity;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.repos.BranchRepo;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.context.MedicalHistoryDataUpsertContext;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.entity.MedicalHistoryData;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.models.CompleteMedicalHistoryDataDetails;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.models.MedicalHistoryDataCreateReq;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.models.MedicalHistoryDataDetails;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.repository.MedicalHistoryDataRepository;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.PrescriptionDetailsEntity;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.VisitHistoryEntity;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.models.*;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.repository.PrescriptionDetailsRepository;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Validated
public class MedicalHistoryDataUpsertService {

    private final StaffAccessService staffAccessService;
    private final MedicalHistoryDataHelperService patientUploadedReportHelperService;
    private final MedicalHistoryDataDetailService patientUploadedReportDetailService;
    private final BranchRepo branchRepo;
    private final AuditHelperService auditHelperService;
    private final MedicalHistoryDataRepository patientUploadedReportRepository;
    private final PrescriptionDetailsRepository prescriptionDetailsRepository;


    public CompleteMedicalHistoryDataDetails upsertMedicalHistoryData(
            CurrentStaff actor,
            @Valid List<MedicalHistoryDataCreateReq> reqList) {

        // Trim Strings
        reqList.forEach(StringTrimmer::trimAllStringsToNull);

        // Prepare Context
        MedicalHistoryDataUpsertContext ctx = new MedicalHistoryDataUpsertContext();
        ctx.setActor(actor);

        boolean isUpdate = reqList.stream().anyMatch(r -> r.getMedicalHistoryDataId() != null && r.getMedicalHistoryDataId() != 0);
        ctx.setUpdate(isUpdate);

        // Permission Check
        //TODO: Add access control
//        staffAccessService.checkPermission(
//                actor,
//                isUpdate ? Permissions.REPORT_EDIT : Permissions.REPORT_CREATE
//        );

        // Fetch old records if updating
        Map<Long, MedicalHistoryData> oldEntities = new HashMap<>();
        if (isUpdate) {
            for (MedicalHistoryDataCreateReq req : reqList) {
                if (req.getMedicalHistoryDataId() != null) {
                    MedicalHistoryData old = patientUploadedReportHelperService
                            .findActiveByIdInScopeOrThrow(actor,req.getMedicalHistoryDataId());
                    oldEntities.put(req.getMedicalHistoryDataId(), old);
                }
            }
            ctx.setExistingMedicalHistoryDataList(oldEntities);
        }

        // Upsert
        ResEither<HttpError, CompleteMedicalHistoryDataDetails> result =
                doUpdatePatientUploadedReports(actor, reqList, ctx);

        if (result.isError()) {
            throw HttpException.fromError("Failed to save reports", result.getError());
        }

        CompleteMedicalHistoryDataDetails saved = result.getValue();

        // Build response list
        return saved;
    }



    @Transactional
    private ResEither<HttpError, CompleteMedicalHistoryDataDetails> doUpdatePatientUploadedReports(
            CurrentStaff actor,
            List<MedicalHistoryDataCreateReq> reqList,
            MedicalHistoryDataUpsertContext ctx) {

        List<PrescriptionDetailsDTO> prescriptionDetailsDTOS = new ArrayList<>();
        List<MedicalHistoryDataDetails> medicalHistoryDataDetails = new ArrayList<>();

        // Snapshot old entities for audit
        Map<Long, MedicalHistoryData> oldEntities = ctx.isUpdate()
                ? ctx.getExistingMedicalHistoryDataList()
                : Collections.emptyMap();

        // Build new entities
        List<MedicalHistoryData> newEntities = buildPatientUploadedReports(reqList, ctx);

        // Persist all
        List<MedicalHistoryData> savedEntities = patientUploadedReportRepository.saveAll(newEntities);


        List<PrescriptionDetailsEntity> presList = buildPrescriptionEntities(reqList,actor);


        // Audit each updated record
        if (ctx.isUpdate()) {
            for (MedicalHistoryData saved : savedEntities) {
                MedicalHistoryData old = oldEntities.get(saved.getMedicalHistoryDataId());
                if (old != null) {
                    auditHelperService.auditUpdates(saved, old, actor);
                }
            }

            for(PrescriptionDetailsEntity prescriptionDetailsEntity : presList) {
                PrescriptionDetailsEntity oldPrescriptionDetailsEntity = prescriptionDetailsRepository.findByPresscriptionId(prescriptionDetailsEntity.getPresscriptionId());
//                PrescriptionDetailsEntity oldPrescriptionDetailsEntity = ctx.isUpdate() ? ctx.getPrescriptionDetailsEntity().clone() : null;
                if(oldPrescriptionDetailsEntity != null)
                    auditHelperService.auditUpdates(prescriptionDetailsEntity, oldPrescriptionDetailsEntity, actor);
            }
        }

        prescriptionDetailsRepository.saveAll(presList);

        prescriptionDetailsDTOS =
                presList.stream()
                        .map(PrescriptionDetailsDTO::toDTO)
                        .collect(Collectors.toList());

        medicalHistoryDataDetails = savedEntities.stream().map(MedicalHistoryDataDetails :: toDTO).collect(Collectors.toList());

        CompleteMedicalHistoryDataDetails completeVisitDetailsDTO = new CompleteMedicalHistoryDataDetails();
        completeVisitDetailsDTO.setPrescriptionDetailsDTOList(prescriptionDetailsDTOS);
        completeVisitDetailsDTO.setMedicalHistoryDataDetailsList(medicalHistoryDataDetails);

        return ResEither.value(completeVisitDetailsDTO);
    }


    private List<MedicalHistoryData> buildPatientUploadedReports(
            List<MedicalHistoryDataCreateReq> reqList,
            MedicalHistoryDataUpsertContext ctx) {

        CurrentActor actor = ctx.getActor();

        //TODO: Use proper branch fetching logic
//        MedicalHistoryData branchEntity = medicalhistoryDataRepository.findFirstByFacilityId(reqList.);

        BranchEntity branchEntity = branchRepo.findFirstByFacilityId(actor.getFacilityId());


        List<MedicalHistoryData> entities = new ArrayList<>();

        for (MedicalHistoryDataCreateReq req : reqList) {

            MedicalHistoryData entity;

            // Update
            if (ctx.isUpdate() && req.getMedicalHistoryDataId() != null) {
                entity = ctx.getExistingMedicalHistoryDataList().get(req.getMedicalHistoryDataId());
            } else {
                entity = new MedicalHistoryData();
                //TODO: Branch Id logic is not clear, so not setting it now
//                if(branchEntity != null)
                entity.setBranchId(req.getBranchId());
                entity.setCreatedBy(actor.getId());
                entity.setPatientId(req.getPatientId());
                entity.setVisitId(req.getVisitId());
                entity.setVisitType(req.getVisitType());
                entity.setPregnancyNo(req.getPregnancyNumber());
                entity.setFacilityId(req.getFacilityId());
                entity.setMedicalHistoryMasterId(req.getMedicalHistoryMasterId());
                entity.setFacilityId(req.getFacilityId());
                entity.setName(req.getName());
                entity.setCategory(req.getCategory());
            }
            entity.setUpdatedBy(actor.getId());;
            entity.setMeddSelectedOption(req.getMeddSelectedOption());
            entity.setMeddSince(req.getMeddSince());
            entity.setMeddNotes(req.getMeddNotes());
            entity.setMeddIsRisk(req.getMeddIsRisk());
            entity.setMeddPlanOfManagement(req.getMeddPlanOfManagement());
            entity.setMeddComments(req.getMeddComments());


            entities.add(entity);
        }

        return entities;
    }


    private List<PrescriptionDetailsEntity> buildPrescriptionEntities(
            List<MedicalHistoryDataCreateReq> list, CurrentActor actor) {
        if (list == null) return List.of();

//        return list.stream().map(req -> {

        /*return list.stream()
                .filter(req -> req.getPrescriptionReqList() != null)
                .flatMap(req ->
                        req.getPrescriptionReqList().stream()
                                .map(presReq -> {*/
        return list.stream()
                .filter(req -> req.getPrescriptionReqList() != null)
                .flatMap(req ->
                        req.getPrescriptionReqList().stream()
                                .map(presReq -> {
            PrescriptionDetailsEntity p = new PrescriptionDetailsEntity();
            p.setVisitId(0);
            p.setPatientId(presReq.getPatientId());
            p.setDoctorId(presReq.getDoctorId());
            p.setBranchId(presReq.getBranchId());

            p.setMedName(presReq.getMedName());
            p.setIsCurrentMedication(presReq.getIsCurrentMedication());
            p.setDose(presReq.getDose());
            p.setFrequency(presReq.getFrequency());
            p.setDuration(presReq.getDuration());
            p.setInstructions(presReq.getInstructions());
            p.setMeanTime(presReq.getMealTime());
            p.setUrl(presReq.getUrl());

            p.setCreatedBy(actor.getId());
            p.setUpdatedBy(actor.getId());
            /// To update the Existing Records, I should be saved to the Entity from the Request.
            /// If ID is not found its considered as new Record
           /* if (req.getId()!=null) {
                p.setPresscriptionId(req.getId());
            }*/
            return p;
                                })
                )
                .collect(Collectors.toList());
//        }).toList();
    }

}
