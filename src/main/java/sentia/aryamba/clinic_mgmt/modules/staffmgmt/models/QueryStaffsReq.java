package sentia.aryamba.clinic_mgmt.modules.staffmgmt.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.commons.models.SearchablePagedReq;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Schema(description = "Staff query parameters")
public class QueryStaffsReq extends SearchablePagedReq {

    @Schema(description = "Filter by active status", example = "true")
    private Boolean isActive;

    @Schema(description = "Filter by Role IDs", example = "[1, 2]")
    private List<Long> roleIds;

    // This field is set internally based on the authenticated user's context
    @JsonIgnore
    @Schema(hidden = true)
    private Long facilityId;

}