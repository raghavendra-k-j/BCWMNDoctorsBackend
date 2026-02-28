package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.core.validations.TrimmedSize;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.constants.MedHistoryMasterOptionConst;

/**
 * Request DTO for creating or updating a medical history master option.
 * <ul>
 *   <li>medHistoryMasterOptionId: null for create, not null for update</li>
 *   <li>medHistoryMasterId: required only when creating a new medical history master, null otherwise</li>
 *   <li>isActive: null defaults to true on create; explicitly set for activate/deactivate</li>
 * </ul>
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class MedHistoryMasterOptionUpsertReq {

    /**
     * Medical history master option ID.
     * Null for create, not null for update.
     */
    private Long medHistoryMasterOptionId;

    /**
     * Medical history master ID.
     * Required only when creating a new medical history master, null otherwise.
     */
    private Long medHistoryMasterId;

    /**
     * Name of the option.
     */
    @TrimmedSize(min = 1, max = MedHistoryMasterOptionConst.NAME_MAX_LEN)
    private String name;

    /**
     * Display order for sorting.
     */
    @NotNull
    @PositiveOrZero
    private Integer displayOrder;

    /**
     * Whether the option is active.
     * Null defaults to true on create.
     * Explicitly set to false to deactivate, true to reactivate.
     */
    private Boolean isActive;

    /**
     * Reason for deactivation (only used when isActive is set to false).
     */
    @TrimmedSize(max = EntityConst.INACTIVE_REASON_MAX_LEN)
    private String inactiveReason;
}
