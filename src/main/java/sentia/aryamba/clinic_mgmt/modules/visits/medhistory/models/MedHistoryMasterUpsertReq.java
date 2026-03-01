package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.core.validations.TrimmedSize;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.constants.MedHistoryMasterConst;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.MedHistoryCategory;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.MedHistoryInputType;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.NoOptionPosition;

import java.util.List;

/**
 * Request DTO for creating or updating a medical history master record.
 * - medHistoryMasterId: null for create, not null for update
 * - category and inputType cannot be changed during edit
 * <p>
 * Code Review: COMPLETED
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class MedHistoryMasterUpsertReq {

    /**
     * Medical history master ID.
     * Null for create, not null for update.
     */
    private Long medHistoryMasterId;

    /**
     * Category of the medical history.
     * Cannot be changed during edit.
     */
    @NotNull
    private MedHistoryCategory category;

    /**
     * Name of the medical history field.
     */
    @TrimmedSize(min = 1, max = MedHistoryMasterConst.NAME_MAX_LEN)
    private String name;

    /**
     * Input type for the medical history field.
     * Cannot be changed during edit.
     */
    @NotNull
    private MedHistoryInputType inputType;

    /**
     * List of options for select-based input types.
     * Null or empty for FREE_TEXT input type.
     */
    private List<@Valid MedHistoryMasterOptionUpsertReq> options;

    /**
     * Whether to display this field by default.
     */
    @NotNull
    private Boolean displayDefault;

    /**
     * Display order for sorting.
     */
    @NotNull
    @PositiveOrZero
    private Integer displayOrder;

    /**
     * Custom label for the "no option" choice rendered in the selector.
     * Only valid for SINGLE_SELECT / MULTI_SELECT input types.
     */
    @TrimmedSize(max = MedHistoryMasterConst.NO_OPTION_LABEL_MAX_LEN)
    private String noOptionLabel;

    /**
     * Where the "no option" entry appears in the rendered list.
     * Only valid for SINGLE_SELECT / MULTI_SELECT input types.
     */
    private NoOptionPosition noOptionPosition;

    /**
     * Whether the medical history master is active.
     * If null on create, defaults to true.
     */
    private Boolean isActive;

    /**
     * Reason for deactivation (only used when isActive is set to false).
     */
    @TrimmedSize(max = EntityConst.INACTIVE_REASON_MAX_LEN)
    private String inactiveReason;
}