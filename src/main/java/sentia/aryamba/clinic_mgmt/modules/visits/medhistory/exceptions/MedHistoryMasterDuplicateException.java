package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.exceptions;

import lombok.Getter;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.MedHistoryCategory;

/**
 * Exception thrown when a duplicate medical history master record exists
 * with the same name in the same category where both records are active.
 * <p>
 * Code Review: COMPLETED
 */
@Getter
public class MedHistoryMasterDuplicateException extends MedHistoryMasterUpsertException {

    private final MedHistoryCategory category;
    private final String duplicateName;

    public MedHistoryMasterDuplicateException(MedHistoryCategory category, String duplicateName) {
        super(String.format(
                "Duplicate medical history field '%s' already exists in active records for category '%s'",
                duplicateName, category
        ));
        this.category = category;
        this.duplicateName = duplicateName;
    }
}
