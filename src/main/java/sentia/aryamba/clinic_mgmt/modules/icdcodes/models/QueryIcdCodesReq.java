package sentia.aryamba.clinic_mgmt.modules.icdcodes.models;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedReq;

/**
 * Request model for querying ICD codes with pagination and optional filters.
 * Code Review: COMPLETED
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class QueryIcdCodesReq extends PagedReq {
    private String searchQuery;

    @NotNull
    private String icdVersion;
}
