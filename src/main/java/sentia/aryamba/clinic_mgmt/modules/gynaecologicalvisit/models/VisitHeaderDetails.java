package sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.models;

import jakarta.persistence.Transient;
import lombok.*;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.entity.GynaecologyEntity;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.entity.VisitHeaderEntity;

import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VisitHeaderDetails {

    private Long visitHeaderId;
    private String patientId;
    private Integer visitId;
    private Integer parentVisitId;
    private String visitType;
    private String visitCategory;
    private LocalDate visitDate;
    private LocalTime visitTime;
    private String advice;
    private LocalDate followUpDate;
    private String doctorPrivateNotes;
    private String followUpMode;
    private String followUpInstructions;
    private String doctorName;
    private String branchName;
    private String doctorSignature;
    private Long appointmentId;

    public static VisitHeaderDetails toDetails(VisitHeaderEntity entity) {
        if (entity == null) return null;

        return VisitHeaderDetails.builder()
                .visitHeaderId(entity.getVisitHeaderId())
                .patientId(entity.getPatientId())
                .visitId(entity.getVisitId())
                .parentVisitId(entity.getParentVisitId())

                .visitType(entity.getVisitType())
                .visitDate(entity.getVisitDate())
                .visitTime(
                        entity.getVisitTime())
                .advice(entity.getAdvice())
                .followUpDate(entity.getFollowUpDate())

                .doctorPrivateNotes(entity.getDoctorPrivateNotes())
                .followUpMode(entity.getFollowUpMode())
                .followUpInstructions(entity.getFollowUpInstruction())
                .doctorName(entity.getDoctorName())
                .doctorSignature(entity.getDoctorSignature())
                .appointmentId(entity.getAppointmentId())
                .branchName(entity.getBranchName())


                .build();
    }
}
