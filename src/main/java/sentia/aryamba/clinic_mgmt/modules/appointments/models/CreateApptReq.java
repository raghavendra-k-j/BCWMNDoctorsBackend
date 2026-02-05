package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.appointments.constants.ApptConst;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ConsultationMode;

import java.math.BigDecimal;

/**
 * Code Review: COMPLETED
 * TODO: Avoid editing of the amount from the patient side
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class CreateApptReq {

    /**
     * Patient ID for the appointment.
     * Required for staff actors, optional for patient actors.
     */
    private String patientId;

    /**
     * ID of the branch where the appointment will take place.
     * Required if consultation mode is not {@link ConsultationMode#ONLINE}.
     */
    private Long branchId;

    @NotNull
    private Long slotId;

    @NotNull
    private Long clinicalCategoryId;

    @NotNull
    private ConsultationMode consultationMode;

    @NotNull
    private Long apptTypeId;

    @NotBlank
    @Size(max = ApptConst.REASON_MAX_LENGTH)
    private String reason;


    @Size(max = ApptConst.SYMPTOMS_MAX_LENGTH)
    private String symptoms;


    private Boolean hasMedicalRecordsToUpload;

    /**
     * Amount Edited by the Staff (if any)
     */
    @NotNull
    @PositiveOrZero
    private BigDecimal totalAmount;
}
