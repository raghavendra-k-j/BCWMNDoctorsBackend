package sentia.aryamba.clinic_mgmt.modules.staffmgmt.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleType;

import java.util.Set;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Schema(description = "Lookup request for searching and filtering roles")
public class LookupRolesReq {

    @Schema(description = "Search query to filter role names or descriptions", example = "admin")
    private String searchQuery;

    @Schema(description = "Filter by active status", example = "true")
    private Boolean isActive;

    @ArraySchema(schema = @Schema(implementation = RoleType.class, description = "Filter by specific role types"))
    private Set<RoleType> roleTypes;

    @JsonIgnore
    @Schema(hidden = true)
    private Long facilityId;
}
