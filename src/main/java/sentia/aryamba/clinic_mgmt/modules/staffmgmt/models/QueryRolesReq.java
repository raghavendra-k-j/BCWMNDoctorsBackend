package sentia.aryamba.clinic_mgmt.modules.staffmgmt.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.commons.models.SearchablePagedReq;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleType;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Schema(description = "Query request for filtering roles with pagination and search")
public class QueryRolesReq extends SearchablePagedReq {

    @ArraySchema(schema = @Schema(implementation = RoleType.class, description = "Filter by role types"))
    private List<RoleType> roleTypes;

    @Schema(description = "Filter by active status", example = "true")
    private Boolean isActive;

    // This field is set internally based on the authenticated user's context
    @JsonIgnore
    @Schema(hidden = true)
    private Long facilityId;
}
