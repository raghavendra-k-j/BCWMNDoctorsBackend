package sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.context.GynaecologyVisitUpsertContext;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.entity.*;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.models.*;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.entity.MedicalHistoryData;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.models.MedicalHistoryDataCreateReq;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.CurrentPregnancyRepo;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.InvestigationHistoryEntity;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.PrescriptionDetailsEntity;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.models.InvestigationReq;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.models.PrescriptionReq;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class GynaeHelperService {

    private final CurrentPregnancyRepo currentPregnancyRepo;


    VisitHeaderEntity buildVisitHeaderEntity(VisitHeaderReq req, GynaecologyVisitUpsertContext ctx) {

        VisitHeaderEntity entity = ctx.isUpdate()
                ? ctx.getExistingVisitHeader()
                : new VisitHeaderEntity();

        CurrentStaff actor = ctx.getActor();

        if (!ctx.isUpdate()) {
            entity.setBranchId(actor.getBranchId());
            entity.setFacilityId(actor.getFacilityId());
            entity.setCreatedBy(actor.getId());
            entity.setVisitId(req.getVisitId());
            entity.setParentVisitId(req.getParentVisitId());
            entity.setAppointmentId(req.getApptId());
            entity.setVisitDate(LocalDate.now());
            entity.setVisitTime(req.getVisitTime());
            entity.setPatientId(req.getPatientId());

            entity.setSeenBy(req.getSeenBy());
        }

        entity.setConsultationMode(req.getConsultationMode());
        entity.setVisitCategory(req.getVisitCategory());
        entity.setVisitType(req.getVisitType());

        entity.setFollowUpDate(req.getFollowUpDate());
        entity.setDoctorPrivateNotes(req.getDoctorPrivateNotes());
        entity.setFollowUpMode(req.getFollowUpMode());
        entity.setFollowUpInstruction(req.getFollowUpInstructions());
        entity.setAdvice(req.getAdvice());
        entity.setDoctorPrivateNotes(req.getDoctorPrivateNotes());
        entity.setFollowUpUnit(req.getFollowUpUnit());
        entity.setFollowUpValue(req.getFollowUpValue());

        entity.setUpdatedBy(actor.getId());



        return entity;
    }

    ExaminationEntity buildExaminationEntity(ExaminationReq req, GynaecologyVisitUpsertContext ctx, String visitType) {

        ExaminationEntity entity = ctx.isUpdate()
                ? ctx.getExaminationEntity()
                : new ExaminationEntity();

        if (entity == null)
            entity = new ExaminationEntity();

        CurrentStaff actor = ctx.getActor();

        if (ctx.getExaminationEntity() == null) {
            entity.setCreatedBy(actor.getId());
            entity.setVisitId(req.getVisitId());
            entity.setPatientId(req.getPatientId());
            entity.setVisitType(visitType);
        }
        entity.setPallor(req.getPallor());
        entity.setExamWeight(req.getWeight());
        entity.setExamHeight(req.getHeight());
        entity.setBreats(req.getBreasts());
        entity.setExamBmi(req.getBmi());
        entity.setExamBpDiastolic(req.getBpDiastolic());
        entity.setExamBpSystolic(req.getBpSystolic());
        entity.setExamPulse(req.getPulse());
        entity.setThyroid(req.getTyroid());
        entity.setCvs(req.getCvs());
        entity.setRespiratorySystem(req.getRespiratorySystem());
        entity.setPerAbdomen(req.getPerAbdomen());

        entity.setVaginaVulva(req.getVaginaVulva());
        entity.setCervix(req.getCervix());
        entity.setUterus(req.getUterus());
        entity.setAdnexa(req.getAdnexa());

        entity.setUpdatedBy(actor.getId());

        return entity;
    }

    GynaecologyEntity buildGynaecologyEntity(GynaecologyReq req, GynaecologyVisitUpsertContext ctx) {

        GynaecologyEntity entity = ctx.isUpdate()
                ? ctx.getGynaecologyEntity()
                : new GynaecologyEntity();

        if (entity == null)
            entity = new GynaecologyEntity();

        CurrentStaff actor = ctx.getActor();

        if (ctx.getGynaecologyEntity() == null) {
            entity.setCreatedBy(actor.getId());
            entity.setVisitId(req.getVisitId());
            entity.setPatientId(req.getPatientId());

        }

        entity.setPresentComplaints(req.getPresentComplaints());
        entity.setMenarche(req.getMenarche());
        entity.setMicturition(req.getMicturition());
        entity.setMicturitionComments(req.getMicturitionComments());
        entity.setMenstrualStatus(req.getMenstrualStatus());
        entity.setMenopauseAttainedYear(req.getMenopauseAttainedYear());
        entity.setInterMenstrualSpotting(req.getInterMenstrualSpotting());
        entity.setMenstrualPattern(req.getMenstrualPattern());
        entity.setCervicalScreeningDone(req.getCervicalScreeningDone());

        entity.setCervicalScreeningDate(req.getCervicalScreeningDate());
        entity.setCervicalScreeningResult(req.getCervicalScreeningResult());
        entity.setCervicalScreeningType(req.getCervicalScreeningType());
        entity.setLmp(req.getLmp());
        entity.setContraception(req.getContraception());
        entity.setFlow(req.getFlow());
        entity.setCycleLength(req.getCycleLength());

        entity.setBleedingDuration(req.getBleedingDuration());
        entity.setPainDuration(req.getPainDuration());
        entity.setPainWithPeriods(req.getPainWithPeriods());
        entity.setLmp(req.getLmp());
        entity.setInterMenstrualSpotting(req.getInterMenstrualSpotting());
        entity.setPostcoitalBleeding(req.getPostcoitalBleeding());
        entity.setBowels(req.getBowels());

        entity.setBowelsComments(req.getBowelsComments());
        entity.setWeightChangeComments(req.getWeightChangeComments());
        entity.setWeightChanges(req.getWeightChanges());
        entity.setPara(req.getPara());

        entity.setUpdatedBy(actor.getId());


        return entity;
    }


    List<DiagnosisFollowupEntity> buildDiagnosisFollowUpEntities(
            List<DiagnosisFollowUpReq> list,
            VisitHeaderEntity visit, GynaecologyVisitUpsertContext ctx) {

        if (list == null) return List.of();

        CurrentStaff actor = ctx.getActor();
        Map<Long, DiagnosisFollowupEntity> existingMap =
                ctx.getExistingDiagnosisFollwoUpList();

        return list.stream().map(req -> {

            DiagnosisFollowupEntity diagnosisFollowupEntity;
            if (ctx.isUpdate() && existingMap != null) {
                diagnosisFollowupEntity = existingMap.get(req.getDiagnosisFollowupId());
            } else {
                diagnosisFollowupEntity = null;
            }

            if (diagnosisFollowupEntity == null) {

                diagnosisFollowupEntity = new DiagnosisFollowupEntity();
                diagnosisFollowupEntity.setVisitDiagnosisId(req.getVisitDiagnosisId());
                diagnosisFollowupEntity.setVisitId(visit.getVisitId());
                diagnosisFollowupEntity.setPatientId(req.getPatientId());
                diagnosisFollowupEntity.setCreatedBy(actor.getId());

            }
            diagnosisFollowupEntity.setDiagnosisStatus(req.getDiagnosisStatus());
            diagnosisFollowupEntity.setInitialOrigin(req.getInitialOrigin());
            diagnosisFollowupEntity.setDiagnosisStatus(req.getDiagnosisStatus());
            diagnosisFollowupEntity.setTreatment(req.getTreatment());
            diagnosisFollowupEntity.setNotes(req.getNotes());
            diagnosisFollowupEntity.setUpdatedBy(actor.getId());
            ;

            return diagnosisFollowupEntity;
        }).toList();
    }


    List<PrescriptionDetailsEntity> buildPrescriptionEntities(
            List<PrescriptionReq> list,
            VisitHeaderEntity visit, GynaecologyVisitUpsertContext ctx) {
        if (list == null) return List.of();

        CurrentStaff actor = ctx.getActor();
        Map<Integer, PrescriptionDetailsEntity> existingMap =
                ctx.getExistingPrescriptionList();

        return list.stream().map(req -> {


            PrescriptionDetailsEntity p;

            if (ctx.isUpdate() && existingMap != null) {
                p = existingMap.get(req.getId());
            } else {
                p = null;
            }

            if (p == null) {
                p = new PrescriptionDetailsEntity();
                p.setVisitId(visit.getVisitId());
                p.setVisitType(visit.getVisitType());
                p.setPatientId(visit.getPatientId());
                p.setBranchId(visit.getBranchId());
                p.setCreatedBy(actor.getId());
            }

            p.setDoctorId(visit.getSeenBy());
            p.setMedName(req.getMedName());
            p.setIsCurrentMedication(req.getIsCurrentMedication());
            p.setDose(req.getDose());
            p.setFrequency(req.getFrequency());
            p.setDuration(req.getDuration());
            p.setInstructions(req.getInstructions());
            p.setMeanTime(req.getMealTime());
            p.setUrl(req.getUrl());
            p.setUpdatedBy(actor.getId());
            ;
            /// To update the Existing Records, I should be saved to the Entity from the Request.
            /// If ID is not found its considered as new Record
           /* if (req.getId()!=null) {
                p.setPresscriptionId(req.getId());
            }*/
            return p;
        }).toList();
    }

    List<InvestigationHistoryEntity> buildInvestigationEntities(
            List<InvestigationReq> list,
            VisitHeaderEntity visit, GynaecologyVisitUpsertContext ctx) {

        if (list == null) return List.of();

        CurrentStaff actor = ctx.getActor();
        Map<Integer, InvestigationHistoryEntity> existingMap =
                ctx.getExistingInvestigationList();

        return list.stream().map(req -> {

//            InvestigationHistoryEntity inv = new InvestigationHistoryEntity();

            InvestigationHistoryEntity inv;

            if (ctx.isUpdate() && existingMap != null) {
                inv = existingMap.get(req.getId());
            } else {
                inv = null;
            }

            if (inv == null) {
                inv = new InvestigationHistoryEntity();
                inv.setVisitId(visit.getVisitId());
                inv.setPatientId(visit.getPatientId());
                inv.setBranchId(visit.getBranchId());
                inv.setCreatedBy(actor.getId());
                inv.setVisitType(visit.getVisitType());
            }

            inv.setDoctorId(visit.getSeenBy());
            inv.setTest(req.getTest());
            inv.setScans(req.getScans());
            inv.setPrescribedAt(req.getPrescribedAt());
            inv.setDoctorPresUrl(req.getDoctorPresUrl());
            inv.setUpdatedBy(actor.getId());

            ///  To update the Existing Records, I should be saved to the Entity from the Request.
            /// If ID is not found its considered as new Record

            return inv;
        }).toList();
    }

    List<DiagnosisEntity> buildDiagnosisEntities(
            List<DiagnosisReq> list,
            VisitHeaderEntity visit, GynaecologyVisitUpsertContext ctx) {

        if (list == null) return List.of();

        CurrentStaff actor = ctx.getActor();
        Map<Long, DiagnosisEntity> existingMap =
                ctx.getExistingDiagnosisMap();

        return list.stream().map(req -> {

            DiagnosisEntity diagnosisEntity;

            if (ctx.isUpdate() && existingMap != null) {
                diagnosisEntity = existingMap.get(req.getVisitDiagnosisId());
            } else {
                diagnosisEntity = null;
            }


            if (diagnosisEntity == null) {

                diagnosisEntity = new DiagnosisEntity();
                diagnosisEntity.setVisitId(visit.getVisitId());
                diagnosisEntity.setVisitType(visit.getVisitType());
                diagnosisEntity.setPatientId(req.getPatientId());
                diagnosisEntity.setCreatedBy(actor.getId());

            }


                diagnosisEntity.setDiagId(req.getDiagId());
                diagnosisEntity.setDiagnosisName(req.getDiagnosisName());
                diagnosisEntity.setIcdCode(req.getIcdCode());
                diagnosisEntity.setDiagnosisInitialStatus(req.getDiagnosisInitialStatus());
                diagnosisEntity.setDiagnosisTreatment(req.getDiagnosisTreatment());
                diagnosisEntity.setNotes(req.getNotes());


            diagnosisEntity.setUpdatedBy(actor.getId());


            return diagnosisEntity;
        }).toList();
    }


    List<MedicalHistoryData> buildMedicalHistoryEntities(
            List<MedicalHistoryDataCreateReq> list,
            VisitHeaderEntity visit,
            GynaecologyVisitUpsertContext ctx) {

        if (list == null || list.isEmpty()) {
            return List.of();
        }

        CurrentStaff actor = ctx.getActor();
        Map<Integer, MedicalHistoryData> existingMap =
                ctx.getExistingMedicalHistoryMap();

        return list.stream().map(req -> {

            MedicalHistoryData p;

            if (ctx.isUpdate() && existingMap != null) {
                p = existingMap.get(req.getMedicalHistoryMasterId());
            } else {
                p = null;
            }

            if (p == null) {
                // NEW ROW
                p = new MedicalHistoryData();

                p.setFacilityId(actor.getFacilityId());
                p.setBranchId(actor.getBranchId());
                p.setPatientId(visit.getPatientId());
                p.setVisitId(visit.getVisitId());
                p.setVisitType(visit.getVisitType());
                p.setFacilityId(visit.getFacilityId());
                p.setPregnancyNo(getPregnacyNumber(visit.getPatientId()));
                p.setMedicalHistoryMasterId(req.getMedicalHistoryMasterId());
                p.setName(req.getName());
                p.setCategory(req.getCategory());
                p.setCreatedBy(actor.getId());
            }

            // UPDATE (common fields)
            p.setMeddSelectedOption(req.getMeddSelectedOption());
            p.setMeddSince(req.getMeddSince());
            p.setMeddNotes(req.getMeddNotes());
            p.setMeddIsRisk(req.getMeddIsRisk());
            p.setMeddPlanOfManagement(req.getMeddPlanOfManagement());
            p.setMeddComments(req.getMeddComments());
            p.setUpdatedBy(actor.getId());
            ;

            return p;
        }).toList();
    }

    private Integer getPregnacyNumber(@NotNull String patientId) {
        Integer pregnancyNo = currentPregnancyRepo.findPatientCurrentPregId(patientId);

        return pregnancyNo;

    }


}
