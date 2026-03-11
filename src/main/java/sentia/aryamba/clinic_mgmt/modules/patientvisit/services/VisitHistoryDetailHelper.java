package sentia.aryamba.clinic_mgmt.modules.patientvisit.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.VisitHistoryEntity;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.models.AppointmentDetailsForVisit;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.models.VisitHistoryDetails;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.repository.VisitHistoryRepository;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffActor;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffActorService;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VisitHistoryDetailHelper {

    private final ApptRepo apptRepo;
    private final StaffAccessService staffAccessService;
    private final VisitHistoryRepository visitHistoryRepository;
    private final StaffActorService staffActorService;



/*
    public CompleteVisitDetailsDTO buildVisitDetailsFromEntity(CompleteVisitDetailsDTO entity) {
        if (entity == null) {
            return null;
        }
        CompleteVisitDetailsDTO details = new CompleteVisitDetailsDTO();

        VisitHistoryEntity visitHistoryEntity = new VisitHistoryEntity();


        // IDs
        details.setPatientId(entity.getPatientId());
        details.setBranchId(entity.getBranchId());
//        details.setVisitHistoryId(entity.getId());
        details.setSymptoms(entity.getSymptoms());
        details.setDiagnosis(entity.getDiagnosis());
        details.setComplaints(entity.getComplaints());
        details.setRisks(entity.getRisks());
        details.setPlanOfManagement(entity.getPlanOfManagement());
        details.setDoctorPrivateNotes(entity.getDoctorPrivateNotes());
        details.setVisitId(entity.getVisitId());
        details.setPaymentStatus(entity.getPaymentStatus());
        details.setAppointmentId(entity.getAppointmentId());
        details.setPaymentAmount(entity.getPaymentAmount());
        details.setFollowUpDate(entity.getFollowupDate());
        details.setPatientStatus(entity.getVisitPatientStatus());
        details.setPregnancyId(entity.getPregnancyId());
        details.setDoctorId(entity.getDoctorId());
        details.setCreatedAt(entity.getCreatedAt());
        details.setUpdatedAt(entity.getUpdatedAt());

        Long createdById = entity.getCreatedBy();
        Long updatedById = entity.getUpdatedBy();

        Set<Long> actorIds = new HashSet<>(2);
        if (createdById != null) actorIds.add(createdById);
        if (updatedById != null) actorIds.add(updatedById);
        var actors = staffActorService.findAllByIds(actorIds);

//        details.setCreator(createdById != null ? actors.get(createdById) : null);
//        details.setUpdater(updatedById != null ? actors.get(updatedById) : null);



       */
/* // Audit Info
        details.setCreatedAt(entity.getCreatedAt());
        details.setUpdatedAt(entity.getUpdatedAt());
        Long createdById = entity.getCreatedBy();
        Long updatedById = entity.getUpdatedBy();

        Set<Long> actorIds = new HashSet<>(2);
        if (createdById != null) actorIds.add(createdById);
        if (updatedById != null) actorIds.add(updatedById);
        var actors = staffActorService.findAllByIds(actorIds);

        details.setCreator(createdById != null ? actors.get(createdById) : null);
        details.setUpdater(updatedById != null ? actors.get(updatedById) : null);*//*


        List<PrescriptionDetailsEntity> prescriptionDetailsEntityList = new ArrayList<>();
        List<InvestigationHistoryEntity> investigationHistoryEntityList = new ArrayList<>();

        for(PrescriptionDetailsEntity prescriptionDetailsEntity : prescriptionDetailsEntityList)
        {
            PrescriptionDetailsEntity PrescriptionDetailsEntityNew = new PrescriptionDetailsEntity();
            PrescriptionDetailsEntityNew.setDose(prescriptionDetailsEntity.getDose());
            PrescriptionDetailsEntityNew.setFrequency(prescriptionDetailsEntity.getFrequency());
            PrescriptionDetailsEntityNew.setInstructions(prescriptionDetailsEntity.getInstructions());
            PrescriptionDetailsEntityNew.setMedName(prescriptionDetailsEntity.getMedName());
            prescriptionDetailsEntityList.add(PrescriptionDetailsEntityNew);
        }

        details.setPrescriptions(prescriptionDetailsEntityList);
        details.setInvestigations(investigationHistoryEntityList);


        return details;
    }
*/

    public AppointmentDetailsForVisit getCurrentAppointmentDetails(CurrentActor actor, String patientId)
    {
        //TODO: Add access control checks if needed
        List<AppointmentDetailsForVisit> appointmentEntityList = apptRepo.findLatestAppointmentWithPayment(patientId);
        if(appointmentEntityList==null || (appointmentEntityList!=null && appointmentEntityList.size()<=0))
            return new AppointmentDetailsForVisit();
          else
            return appointmentEntityList.get(0);

    }


    public VisitHistoryDetails buildScopedVisitHistoryDetails(String patientId, Integer patientPregId) {
        Optional<VisitHistoryEntity> currentVisitOpt = null;

        if ( patientPregId == null || patientId == null) {
            return null;
        }
            currentVisitOpt = visitHistoryRepository.findTopByPatientIdAndVisitId(patientId,patientPregId);

        return currentVisitOpt.map(this::mapToVisitDetails).orElse(null);
    }


    private VisitHistoryDetails mapToVisitDetails(VisitHistoryEntity req) {
        VisitHistoryDetails entity = new VisitHistoryDetails();

        entity.setVisitHistoryId(req.getVisitHistoryId());
        entity.setBranchId(req.getBranchId());
        entity.setPatientId(req.getPatientId());
        entity.setVisitId(req.getVisitId());
        entity.setVisitDate(req.getVisitDate());
        entity.setSymptoms(req.getSymptoms());
        entity.setComplaints(req.getComplaints());
        entity.setPlanOfManagement(req.getPlanOfManagement());
        entity.setRisks(req.getRisks());

        entity.setPregnancyId(req.getPregnancyId());
        entity.setDoctorPrivateNotes(req.getDoctorPrivateNotes());
        entity.setAppointmentId(req.getAppointmentId());
        entity.setPatientStatus(req.getVisitPatientStatus());
        entity.setPaymentAmount(req.getPaymentAmount());
        entity.setPaymentStatus(req.getPaymentStatus());
        entity.setFollowUpDate(req.getFollowupDate());
        entity.setFollowUpMode(req.getFollowupMode());
        entity.setFollowUpInstructions(req.getFollowupInstruction());
        entity.setFollowUpUnit(req.getFollowupUnit());
        entity.setFollowUpValue(req.getFollowupValue());
        entity.setDiagnosis(req.getDiagnosis());
        entity.setDoctorId(req.getDoctorId());

        entity.setVisitCategory(req.getVisitCategory());
        entity.setVisitType(req.getVisitType());
        entity.setVisitDate(req.getVisitDate());
        entity.setVisitTime(req.getVisitTime());


        entity.setCreatedAt(req.getCreatedAt());
        entity.setUpdatedAt(req.getUpdatedAt());
        entity.setParentVisitId(req.getParentVisitId());

        Long createdById = req.getCreatedBy();
        Long updatedById = req.getUpdatedBy();

        Set<Long> actorIds = new HashSet<>(2);
        if (createdById != null) actorIds.add(createdById);
        if (updatedById != null) actorIds.add(updatedById);

        Map<Long, StaffActor> actors = actorIds.isEmpty()
                ? Map.of()
                : staffActorService.findAllByIds(actorIds);

        entity.setCreator(createdById != null ? actors.get(createdById) : null);
        entity.setUpdater(updatedById != null ? actors.get(updatedById) : null);
        return entity;
    }


    public List<VisitHistoryDetails> buildScopedVisitHistoryDetails(String patientId) {
        if (  patientId == null) {
            return null;
        }
        List<VisitHistoryEntity> currentVisitHistoryOpt =
                visitHistoryRepository.findByPatientId(patientId);
        return currentVisitHistoryOpt.stream()
                .map(this::mapToVisitDetails)
                .collect(Collectors.toList());

    }

}
