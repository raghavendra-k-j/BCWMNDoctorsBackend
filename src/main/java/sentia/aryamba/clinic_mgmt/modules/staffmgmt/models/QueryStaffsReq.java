package sentia.aryamba.clinic_mgmt.modules.staffmgmt.models;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.commons.models.SearchablePagedReq;
import sentia.aryamba.clinic_mgmt.modules.commons.models.SortCriteria;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Schema(description = "Staff query parameters")
public class QueryStaffsReq extends SearchablePagedReq {

    @Schema(description = "Filter by active status")
    private Boolean isActive;

    @Schema(description = "Filter by Role IDs")
    private List<Long> roleIds;

    @Schema(description = "Optional staff sorting criteria")
    private List<SortCriteria> sortCriteria;

}
