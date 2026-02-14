package sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.models;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.entity.MedicalHistoryData;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.models.PrescriptionDetailsDTO;

import java.time.LocalDateTime;
import java.util.List;


@Getter
@Setter
@Builder
public class CategorySummary {

    /**
     * Number badge on card (eg: 4, 2)
     */
    private int count;

    /**
     * Used to show RISK badge
     * (true if any record has meddIsRisk = true)
     */
    private Boolean isRisk;

    /**
     * "Last updated" text on card
     * null → frontend shows "Never updated"
     */
    private LocalDateTime lastUpdated;

    /**
     * Bullet items shown in card
     * - Medical history → condition names
     * - Medications → medicine names
     */
    private List<CategoryItem> items;

    private List<String> item;

    private List<PrescriptionDetailsDTO> currentMedication;

}
