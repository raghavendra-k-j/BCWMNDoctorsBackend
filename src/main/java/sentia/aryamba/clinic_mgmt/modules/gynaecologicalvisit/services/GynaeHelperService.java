package sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.context.GynaecologyVisitUpsertContext;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.entity.*;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.models.*;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.repository.DiagnosisRepository;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.InvestigationHistoryEntity;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.PrescriptionDetailsEntity;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.models.InvestigationReq;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.models.PrescriptionDetailsDTO;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.models.PrescriptionReq;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.repository.PrescriptionDetailsRepository;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class GynaeHelperService {

    private final DiagnosisRepository diagnosisRepository;
    private final PrescriptionDetailsRepository prescriptionDetailsRepository;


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
        entity.setMicturition(req.getMicturition() != null ? String.join(",", req.getMicturition()) : "");
        entity.setMicturitionComments(req.getMicturitionComments());
        entity.setMenstrualStatus(req.getMenstrualStatus());
        entity.setMenopauseAttainedYear(req.getMenopauseAttainedYear());
        entity.setMensturalComments(req.getMensturalComments());
        entity.setMensturalComments(req.getMensturalComments());
        entity.setInterMenstrualSpotting(req.getInterMenstrualSpotting());
        entity.setMenstrualPattern(req.getMenstrualPattern());
        entity.setCervicalScreeningDone(req.getCervicalScreeningDone());

        entity.setCervicalScreeningDate(req.getCervicalScreeningDate());
        entity.setCervicalScreeningResult(req.getCervicalScreeningResult());
        entity.setCervicalScreeningComments(req.getCervicalScreeningComments());
        entity.setCervicalScreeningType(req.getCervicalScreeningType());
        entity.setLmp(req.getLmp());
        entity.setContraception(req.getContraception());
        entity.setFlow(req.getFlow());
        entity.setCycleLength(req.getCycleLength());

        entity.setBleedingDuration(req.getBleedingDuration());
        entity.setPainDuration(req.getPainDuration()!= null ? String.join(",",req.getPainDuration()) : "");
        entity.setPainWithPeriods(req.getPainWithPeriods());
        entity.setLmp(req.getLmp());
        entity.setInterMenstrualSpotting(req.getInterMenstrualSpotting());
        entity.setPostcoitalBleeding(req.getPostcoitalBleeding());
        entity.setBowels(req.getBowels());

        entity.setBowelsComments(req.getBowelsComments());
        entity.setWeightChangeComments(req.getWeightChangeComments());
        entity.setWeightChanges(req.getWeightChanges());
        entity.setPara(req.getPara());
        entity.setCoitalHistory(req.getCoitalHistory());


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
            p.setRouteOfAdministration(req.getRouteOfAdministration());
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



                diagnosisEntity.setDiagCode(req.getDiagCode());
                diagnosisEntity.setDiagnosisName(req.getDiagnosisName());
//                diagnosisEntity.setIdentifiedDate(req.getIdentifiedDate());
                diagnosisEntity.setIcdCode(req.getIcdCode());
                diagnosisEntity.setDiagnosisInitialStatus(req.getDiagnosisInitialStatus());
                diagnosisEntity.setDiagnosisTreatment(req.getDiagnosisTreatment());
                diagnosisEntity.setNotes(req.getNotes());


            diagnosisEntity.setUpdatedBy(actor.getId());


            return diagnosisEntity;
        }).toList();
    }


    public DiagnosisDetails buildDiagnosisFromId(String patientId, Long visitDiagnosisId) {
        if (patientId  == null || visitDiagnosisId == null) {
            return null;
        }
        DiagnosisEntity diagnosisEntity = diagnosisRepository.findByPatientIdAndVisitDiagnosisIdAndIsActiveTrue(patientId,visitDiagnosisId);
        return buildDiagnosisDetailsFromEntity(diagnosisEntity);
    }


    public DiagnosisDetails buildDiagnosisDetailsFromEntity(DiagnosisEntity entity) {
        if (entity == null) {
            return null;
        }
        DiagnosisDetails details = new DiagnosisDetails();

        // IDs
        details.setVisitDiagnosisId(entity.getVisitDiagnosisId());
        details.setPatientId(entity.getPatientId());
        details.setVisitType(entity.getVisitType());

        // Basic Info
        details.setVisitId(entity.getVisitId());
        details.setDiagCode(entity.getDiagCode());
        details.setDiagnosisName(entity.getDiagnosisName());
//        details.setIdentifiedDate(entity.getIdentifiedDate());
        details.setDiagnosisTreatment(entity.getDiagnosisTreatment());
        details.setDiagnosisInitialStatus(entity.getDiagnosisInitialStatus());
        details.setNotes(entity.getNotes());

        // Contact Details
        details.setDiagnosisFinalStatus(entity.getDiagnosisFinalStatus());
        details.setDiagnosisFinalVisitId(entity.getDiagnosisFinalVisitId());
        details.setDiagnosisResolvedDate(entity.getDiagnosisResolvedDate());
        details.setIcdCode(entity.getIcdCode());

        // Status
      /*  details.setIsActive(entity.getIsActive());
        details.setInactivatedAt(entity.getInactivatedAt());
        details.setInactivatedReason(entity.getInactivatedReason());*/

        // Audit Info
        details.setCreatedAt(entity.getCreatedAt());
        details.setUpdatedAt(entity.getUpdatedAt());

        Long createdById = entity.getCreatedBy();
        Long updatedById = entity.getUpdatedBy();

        Set<Long> actorIds = new HashSet<>(2);
        if (createdById != null) actorIds.add(createdById);
        if (updatedById != null) actorIds.add(updatedById);
       /* var actors = staffActorService.findAllByIds(actorIds);

        details.setCreator(createdById != null ? actors.get(createdById) : null);
        details.setUpdater(updatedById != null ? actors.get(updatedById) : null);
*/
        return details;
    }


    public PrescriptionDetailsDTO buildPrescriptionFromId(String patientId, Integer visitDiagnosisId) {
        if (patientId  == null || visitDiagnosisId == null) {
            return null;
        }
        PrescriptionDetailsEntity diagnosisEntity = prescriptionDetailsRepository.findByPatientIdAndPresscriptionIdAndIsActiveTrue(patientId,visitDiagnosisId);
        return buildPrescriptionDetailsFromEntity(diagnosisEntity);
    }


    public PrescriptionDetailsDTO buildPrescriptionDetailsFromEntity(PrescriptionDetailsEntity entity) {
        if (entity == null) {
            return null;
        }
        PrescriptionDetailsDTO details = new PrescriptionDetailsDTO();

        // IDs
        details.setPresscriptionId(entity.getPresscriptionId());
        details.setPatientId(entity.getPatientId());
        details.setVisitType(entity.getVisitType());

        // Basic Info
        details.setVisitId(entity.getVisitId());
        details.setNoteId(entity.getNoteId());
        details.setUrl(entity.getUrl());
        details.setMedName(entity.getMedName());
        details.setMeanTime(entity.getMeanTime());
        details.setRouteOfAdministration(entity.getRouteOfAdministration());
        details.setIsCurrentMedication(entity.getIsCurrentMedication());

        // Contact Details
        details.setFrequency(entity.getFrequency());
        details.setDose(entity.getDose());
        details.setDuration(entity.getDuration());
        details.setInstructions(entity.getInstructions());


        // Status
      /*  details.setIsActive(entity.getIsActive());
        details.setInactivatedAt(entity.getInactivatedAt());
        details.setInactivatedReason(entity.getInactivatedReason());*/

        // Audit Info

        Long createdById = entity.getCreatedBy();
        Long updatedById = entity.getUpdatedBy();

        Set<Long> actorIds = new HashSet<>(2);
        if (createdById != null) actorIds.add(createdById);
        if (updatedById != null) actorIds.add(updatedById);
       /* var actors = staffActorService.findAllByIds(actorIds);

        details.setCreator(createdById != null ? actors.get(createdById) : null);
        details.setUpdater(updatedById != null ? actors.get(updatedById) : null);
*/
        return details;
    }

}
