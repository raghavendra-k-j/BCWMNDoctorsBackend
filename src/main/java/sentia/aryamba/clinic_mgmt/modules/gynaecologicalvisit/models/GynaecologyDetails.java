package sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.models;

import jakarta.persistence.Column;
import lombok.*;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.constants.GynaecologyConstants;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.entity.GynaecologyEntity;

import java.time.LocalDate;
import java.time.Year;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GynaecologyDetails {

    private Long gyneVisitId;
    private String patientId;
    private Integer visitId;
    private String presentComplaints;
    private String menstrualStatus;
    private String menstrualComments;
    private String cervicalScreeningDone;
    private String cervicalScreeningType;
    private Year cervicalScreeningDate;
    private String cervicalScreeningResult;
    private String cervicalScreeningComments;
    private LocalDate lmp;
    private Year menopauseAttainedYear;
    private Integer para;
    private String contraception;
    private String menstrualPattern;
    private Integer menarche;
    private String flow;
    private String cycleLength;
    private Integer bleedingDuration;
    private String painWithPeriods;
    private String painDuration;
    private Boolean interMenstrualSpotting;
    private Boolean postcoitalBleeding;
    private String micturition;
    private String bowels;
    private String weightChanges;
    private String micturitionComments;
    private String bowelsComments;
    private String weightChangeComments;

    public static GynaecologyDetails toDetails(GynaecologyEntity entity) {
        if (entity == null) return null;

        return GynaecologyDetails.builder()
                .gyneVisitId(entity.getGyneVisitId())
                .patientId(entity.getPatientId())
                .visitId(entity.getVisitId())
                .presentComplaints(entity.getPresentComplaints())

                .cervicalScreeningDone(entity.getCervicalScreeningDone())
                .cervicalScreeningType(entity.getCervicalScreeningType())
                .cervicalScreeningDate(
                        entity.getCervicalScreeningDate())
                .cervicalScreeningResult(entity.getCervicalScreeningResult())
                .cervicalScreeningComments(entity.getCervicalScreeningComments())

                .menstrualStatus(entity.getMenstrualStatus())
                .menopauseAttainedYear(entity.getMenopauseAttainedYear())
                .menstrualComments(entity.getMenstrualComments())

                .lmp(entity.getLmp())
                .para(entity.getPara())
                .contraception(entity.getContraception())

                .menstrualPattern(entity.getMenstrualPattern())
                .menarche(entity.getMenarche())
                .flow(entity.getFlow())
                .cycleLength(entity.getCycleLength())
                .bleedingDuration(entity.getBleedingDuration())

                .painWithPeriods(entity.getPainWithPeriods())
                .painDuration(entity.getPainDuration())

                .interMenstrualSpotting(entity.getInterMenstrualSpotting())
                .postcoitalBleeding(entity.getPostcoitalBleeding())

                .micturition(entity.getMicturition())
                .bowels(entity.getBowels())
                .weightChanges(entity.getWeightChanges())

                .micturitionComments(entity.getMicturitionComments())
                .bowelsComments(entity.getBowelsComments())
                .weightChangeComments(entity.getWeightChangeComments())
                .build();
    }
}
